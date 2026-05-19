// Keycloak SSO — Google IdP.
// Uses the official keycloak-js adapter, which handles PKCE, state validation,
// the token exchange, URL cleanup, and silent token refresh.
//
// Required Keycloak client config (realm: starters, client: flashcards-web):
//   - Client type:         public (no client secret)
//   - Standard Flow:       ON
//   - Valid Redirect URIs: this page's full URL (prod + any dev origin)
//   - Web Origins:         same origin as the page (so the token POST passes CORS)
import Keycloak from 'https://cdn.jsdelivr.net/npm/keycloak-js@26/+esm';

const KC = {
  url:      'https://auth.starters.app',
  realm:    'starters',
  clientId: 'flashcards-web',
  idpHint:  'google',
  // One-click install: opens Claude's connector add modal pre-filled.
  connectorInstallUrl: 'https://claude.ai/customize/connectors?modal=add-custom-connector&connectorName=Flashcards&connectorUrl=https%3A%2F%2Fflashcards.starters.app%2Fmcp',
  // Bare MCP server URL shown in the manual-install row as a fallback path.
  mcpServerUrl: 'https://flashcards.starters.app/mcp'
};

// Waitlist backend. Anonymous form posts {type,email}; signed-in users post
// {type} with a bearer access token and the backend reads email from the token.
const WAITLIST = {
  anonymousUrl: 'https://flashcards.starters.app/api/waitlist',
  meUrl:        'https://flashcards.starters.app/api/waitlist/me',
  type:         'flashcards_reserve',
};

const escapeHtml = s => String(s).replace(/[&<>"']/g,
  c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));

const track = (event, props) => {
  console.log('[posthog] capture', event, props);
  try { window.posthog && window.posthog.capture && window.posthog.capture(event, props); } catch {}
};

function showDiagnostic(msg, kind) {
    const bar = document.createElement('div');
    bar.style.cssText = `
      position: fixed; top: 0; left: 0; right: 0; z-index: 100;
      background: ${kind === 'error' ? '#2A1612' : '#1C2A16'};
      color: ${kind === 'error' ? '#FFE8D8' : '#E8FFD8'};
      padding: 12px 22px;
      font-family: 'JetBrains Mono', monospace;
      font-size: 11.5px;
      letter-spacing: 0.02em;
      text-align: center;
      border-bottom: 2px solid var(--terracotta);
      box-shadow: 0 2px 12px rgba(0,0,0,0.15);
    `;
    bar.innerHTML = `${kind === 'error' ? '⚠' : '✓'} ${escapeHtml(msg)}
      <button style="margin-left:14px;background:transparent;border:1px solid currentColor;color:inherit;padding:3px 10px;font:inherit;cursor:pointer;border-radius:2px;">dismiss</button>`;
    bar.querySelector('button').addEventListener('click', () => bar.remove());
    document.body.appendChild(bar);
  }

  /* ---- anonymous waitlist form ----
     Submits {type, email} to the public endpoint. Runs whether the user is
     signed in or not (signed-in users don't see the landing form anyway, but
     wiring it once at boot keeps the path simple). */
  function wireWaitlistForm() {
    const form = document.querySelector('[data-waitlist-form]');
    if (!form) return;
    const input = form.querySelector('input[type="email"]');
    const btn = form.querySelector('button[type="submit"]');
    if (!input || !btn) return;
    const defaultLabel = btn.textContent;
    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      const email = input.value.trim();
      if (!email) return;
      track('waitlist_submitted', { surface: 'anonymous_form' });
      btn.disabled = true;
      btn.textContent = 'Reserving…';
      try {
        const res = await fetch(WAITLIST.anonymousUrl, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ type: WAITLIST.type, email }),
        });
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        btn.textContent = 'Reserved ✓';
        input.disabled = true;
      } catch (err) {
        btn.disabled = false;
        btn.textContent = defaultLabel;
        showDiagnostic(`Reservation failed: ${err.message || err}`, 'error');
      }
    });
  }

  /* ---- render the logged-in state ----
     Post-SSO the landing is gone entirely; only the install ticket
     and the signed-in nav pill remain. This function just flips the
     body class and populates the ticket. */
  function renderLoggedIn(sess) {
    const installUrl = KC.connectorInstallUrl;
    const manualUrl  = KC.mcpServerUrl;
    const label = sess.email || sess.name || 'signed in';

    document.body.classList.add('is-authenticated');

    track('install_link_shown');

    /* 1. Populate the install ticket. */
    const card = document.querySelector('.post-sso-card');
    if (card) {
      card.querySelectorAll('[data-user-email]').forEach(el => {
        el.textContent = label;
      });
      const cta = card.querySelector('[data-install-cta]');
      if (cta) {
        cta.setAttribute('href', installUrl);
        cta.addEventListener('click', () => {
          track('install_link_clicked');
        });
      }

      const urlText = card.querySelector('[data-install-url-text]');
      if (urlText) {
        urlText.textContent = manualUrl;
        urlText.setAttribute('title', manualUrl);
      }

      const copyBtn = card.querySelector('[data-install-url-copy]');
      if (copyBtn && urlText) {
        copyBtn.addEventListener('click', async () => {
          track('manual_install_url_copied');
          try {
            await navigator.clipboard.writeText(manualUrl);
            copyBtn.classList.add('copied');
            copyBtn.textContent = 'Copied';
            setTimeout(() => {
              copyBtn.classList.remove('copied');
              copyBtn.textContent = 'Copy';
            }, 1600);
          } catch {
            copyBtn.textContent = 'Select & copy';
            const range = document.createRange();
            range.selectNodeContents(urlText);
            const sel = window.getSelection();
            sel.removeAllRanges();
            sel.addRange(range);
          }
        });
      }

      const docsLink = card.querySelector('[data-manual-docs]');
      if (docsLink) {
        docsLink.addEventListener('click', () => track('manual_install_docs_clicked'));
      }

      const signoutBtn = card.querySelector('[data-signout]');
      if (signoutBtn) {
        signoutBtn.addEventListener('click', e => {
          e.preventDefault();
          console.log('[posthog] reset');
          try { window.posthog && window.posthog.reset && window.posthog.reset(); } catch {}
          kc.logout({ redirectUri: window.location.origin + window.location.pathname });
        });
      }

      const reserveBtn = card.querySelector('[data-reserve]');
      if (reserveBtn) {
        const defaultLabel = reserveBtn.textContent.trim();
        reserveBtn.addEventListener('click', async () => {
          track('waitlist_submitted', { surface: 'post_sso' });
          reserveBtn.disabled = true;
          reserveBtn.textContent = 'Reserving…';
          try {
            // Refresh the access token if it's close to expiring so the
            // backend doesn't reject the bearer for clock-skew reasons.
            if (kc.updateToken) {
              await kc.updateToken(30).catch(() => {});
            }
            const res = await fetch(WAITLIST.meUrl, {
              method: 'POST',
              headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${kc.token}`,
              },
              body: JSON.stringify({ type: WAITLIST.type }),
            });
            if (!res.ok) throw new Error(`HTTP ${res.status}`);
            reserveBtn.classList.add('reserved');
            reserveBtn.textContent = 'Reserved ✓';
          } catch (err) {
            reserveBtn.disabled = false;
            reserveBtn.textContent = defaultLabel;
            showDiagnostic(`Reservation failed: ${err.message || err}`, 'error');
          }
        });
      }
    }

    /* 2. Top nav: swap "Sign in" pill for signed-in pill (hover reveals "Sign out"). */
    const topSignin = document.querySelector('nav.top .signin');
    if (topSignin) {
      topSignin.classList.add('signed-in');
      topSignin.removeAttribute('href');
      topSignin.removeAttribute('data-action');
      topSignin.setAttribute('role', 'button');
      topSignin.setAttribute('aria-label', `Sign out (${label})`);
      topSignin.innerHTML = `
        <span class="kc-email">
          ${escapeHtml(label)}
          <svg class="chev" viewBox="0 0 24 24" aria-hidden="true">
            <path d="M6 9l6 6 6-6" fill="none" stroke="currentColor"
              stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </span>
        <span class="kc-logout">
          Sign out
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <path d="M14 6h4a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-4M9 8l-4 4 4 4M5 12h11"
              fill="none" stroke="currentColor" stroke-width="1.9"
              stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </span>`;
      topSignin.addEventListener('click', e => {
        e.preventDefault();
        console.log('[posthog] reset');
        try { window.posthog && window.posthog.reset && window.posthog.reset(); } catch {}
        kc.logout({ redirectUri: window.location.origin + window.location.pathname });
      });
    }
  }

  /* ---- boot: keycloak-js handles the entire OAuth dance ---- */
  wireWaitlistForm();
  const kc = new Keycloak({ url: KC.url, realm: KC.realm, clientId: KC.clientId });
  const doLogin = () => kc.login({ idpHint: KC.idpHint });

  function wireSigninClicks() {
    document.querySelectorAll('[data-action="signin"]').forEach(el =>
      el.addEventListener('click', e => {
        e.preventDefault();
        track('sso_clicked', { location: el.dataset.cta || el.id || null });
        doLogin();
      }));
  }

  // Skip the page-load SSO check on localhost so dev iteration doesn't bounce
  // through Keycloak. Clicking "Sign in" still runs the real flow.
  const isLocalDev =
    ['localhost', '127.0.0.1', '0.0.0.0', '[::1]'].includes(window.location.hostname) ||
    window.location.protocol === 'file:';
  if (isLocalDev) {
    console.info('[flashcards] local dev detected — skipping SSO check-sso. Click Sign in to test the real flow.');
    wireSigninClicks();
    // Preview the post-SSO install ticket without a real Keycloak round-trip:
    //   open this page with ?preview=signed-in
    if (new URLSearchParams(window.location.search).get('preview') === 'signed-in') {
      renderLoggedIn({ email: 'preview@flashcards.dev', name: 'Preview' });
    }
  } else {
  try {
    // check-sso without a silentCheckSsoRedirectUri triggers a top-level
    // redirect to Keycloak with prompt=none on every page load — visible
    // (~200-500ms flicker) but doesn't need iframe-friendly CSP on Keycloak.
    const authenticated = await kc.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false,
      redirectUri: window.location.origin + window.location.pathname
    });

    if (authenticated) {
      const claims = kc.idTokenParsed || {};
      console.log('Keycloak SSO success:', claims.email || claims.preferred_username);
      const userId = claims.sub;
      if (userId) {
        const identifyProps = {
          email: claims.email,
          name:  claims.name || claims.given_name || claims.preferred_username,
        };
        console.log('[posthog] identify', userId, identifyProps);
        try {
          window.posthog && window.posthog.identify && window.posthog.identify(userId, identifyProps);
        } catch {}
      }
      renderLoggedIn({
        email: claims.email || '',
        name:  claims.name || claims.given_name || claims.preferred_username || ''
      });
      // Refresh access token a minute before it expires; renew silently.
      setInterval(() => {
        kc.updateToken(60).catch(err => console.warn('Token refresh failed:', err));
      }, 30_000);
    } else {
      wireSigninClicks();
    }
  } catch (err) {
    console.error('Keycloak init failed:', err);
    const hint = String(err).toLowerCase().includes('cors') ||
                 String(err).toLowerCase().includes('failed to fetch')
      ? ' — likely CORS. Add this page\'s origin to the Keycloak client\'s "Web Origins" (or use "+").'
      : '';
    showDiagnostic(`Keycloak init failed: ${err.message || err}${hint}`, 'error');
    wireSigninClicks();
  }
  }