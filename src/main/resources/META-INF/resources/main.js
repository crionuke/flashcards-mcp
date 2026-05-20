// Main (landing) page. Auth is now server-side via Quarkus OIDC, so this file
// only handles analytics on the "Sign in" click. The button itself is a plain
// link to /post-sso, which Quarkus redirects to Keycloak via the code-flow.

const track = (event, props) => {
  console.log('[posthog] capture', event, props);
  try { window.posthog && window.posthog.capture && window.posthog.capture(event, props); } catch {}
};

document.querySelectorAll('[data-cta]').forEach(el =>
  el.addEventListener('click', () => {
    track('sso_clicked', { location: el.dataset.cta || el.id || null });
  })
);
