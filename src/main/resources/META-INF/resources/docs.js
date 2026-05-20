// copy-to-clipboard for the MCP URL chip in the docs page
(function () {
    const btn = document.querySelector('[data-mcp-url-copy]');
    const txt = document.querySelector('[data-mcp-url-text]');
    if (!btn || !txt) return;

    btn.addEventListener('click', async function () {
        const url = txt.textContent.trim();
        try {
            await navigator.clipboard.writeText(url);
            const prev = btn.textContent;
            btn.textContent = 'Copied';
            btn.classList.add('copied');
            setTimeout(function () {
                btn.textContent = prev;
                btn.classList.remove('copied');
            }, 1600);
        } catch (e) {
            const range = document.createRange();
            range.selectNodeContents(txt);
            const sel = window.getSelection();
            sel.removeAllRanges();
            sel.addRange(range);
        }
    });
})();