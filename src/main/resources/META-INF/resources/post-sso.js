// Post-SSO (install ticket) page. The server already gated this route with
// @Authenticated, so the user is logged in by the time this runs. API calls
// rely on the same-origin OIDC session cookie ({ credentials: 'same-origin' })
// rather than a JS-managed bearer token. Sign-out is a plain link to /logout
// which Quarkus handles via RP-initiated logout.

const WAITLIST_ME_URL = '/api/waitlist/me';
const WAITLIST_TYPE = 'flashcards_reserve';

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

// Identify the user in PostHog. Email is rendered into a body data-attribute
// by Qute (server-side), so we don't need a JS Keycloak adapter to fetch it.
const userEmail = document.body.dataset.userEmail || '';
if (userEmail) {
  try {
    window.posthog && window.posthog.identify && window.posthog.identify(userEmail, { email: userEmail });
  } catch {}
}

track('install_link_shown');

// CTA click tracking — the href is already rendered server-side by Qute.
const installCta = document.querySelector('[data-install-cta]');
if (installCta) {
  installCta.addEventListener('click', () => track('install_link_clicked'));
}

// Copy-to-clipboard for the manual MCP URL.
const urlText = document.querySelector('[data-install-url-text]');
const copyBtn = document.querySelector('[data-install-url-copy]');
if (copyBtn && urlText) {
  copyBtn.addEventListener('click', async () => {
    track('manual_install_url_copied');
    const url = urlText.textContent.trim();
    try {
      await navigator.clipboard.writeText(url);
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

const docsLink = document.querySelector('[data-manual-docs]');
if (docsLink) {
  docsLink.addEventListener('click', () => track('manual_install_docs_clicked'));
}

// Reserve $49 lifetime: POSTs to /api/waitlist/me. The endpoint uses
// @RolesAllowed("**"); under hybrid OIDC, the same-origin session cookie
// authenticates this request — no bearer token needed.
const reserveBtn = document.querySelector('[data-reserve]');
if (reserveBtn) {
  const defaultLabel = reserveBtn.textContent.trim();
  reserveBtn.addEventListener('click', async () => {
    track('waitlist_submitted', { surface: 'post_sso' });
    reserveBtn.disabled = true;
    reserveBtn.textContent = 'Reserving…';
    try {
      const res = await fetch(WAITLIST_ME_URL, {
        method: 'POST',
        credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ type: WAITLIST_TYPE }),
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
