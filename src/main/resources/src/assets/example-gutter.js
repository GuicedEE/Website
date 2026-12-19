import { renderJavaComments } from './example-javadoc.js';

function importBlock(source, language) {
    if (!['java', 'kotlin'].includes(language)) return;
    const lines = source.split(/\r?\n/);
    const isImport = line => /^\s*import\s+[\w`$]+(?:\.[\w`$*]+)+(?:\s+as\s+\S+)?\s*;?\s*$/.test(line);
    const start = lines.findIndex(isImport);
    if (start < 0) return;
    let end = start, count = 1;
    for (let i = start + 1; i < lines.length; i++) {
        if (!lines[i].trim()) continue;
        if (!isImport(lines[i])) break;
        end = i;
        count++;
    }
    lines.splice(start, end - start + 1, '// ' + count + (count === 1 ? ' import' : ' imports'));
    const offset = lines.slice(0, start).reduce((sum, line) => sum + line.length + 1, 0);
    return { start, count, skipped: end - start, folded: lines.join('\n'), offset };
}

function attach(view) {
    const pre = view.shadowRoot?.querySelector('pre');
    const code = pre?.querySelector('code');
    if (!code) return;
    const style = document.createElement('style');
    style.textContent = `
        pre { position: relative; padding-inline-start: 5.5ch !important; }
        .numbers { position: absolute; inset: 0 auto 0 0; width: 4.5ch; user-select: none;
            border-right: 1px solid var(--wa-color-neutral-border-quiet); color: var(--wa-color-text-quiet); }
        .numbers span, .numbers button { position: absolute; right: .6ch; font: inherit; line-height: 1; }
        .numbers button { cursor: pointer; border: none; background: transparent; padding: 0;
            color: var(--wa-color-brand-on-quiet); width: 100%; right: 0; text-align: right; padding-right: .6ch; }
        .numbers button::before { content: '▸'; position: absolute; left: 0; width: 1.6ch; text-align: center; }
        .numbers button[aria-expanded=false]::after {
            content: ''; position: absolute; top: 0; left: var(--summary-left);
            width: var(--summary-width); height: var(--summary-height);
        }
        .numbers button[aria-expanded=false]:hover::after { border-bottom: 1px dotted; }
        .numbers button[aria-expanded=true]::before { content: '▾'; }
        .numbers button[aria-expanded=true]::after {
            content: ''; position: absolute; pointer-events: none; left: .8ch; top: .9em;
            width: .65ch; height: max(.25em, calc(var(--import-end) - .9em));
            border-left: 1px solid; border-bottom: 1px solid; border-bottom-left-radius: 2px;
        }
        .numbers button:hover { background: var(--wa-color-brand-fill-quiet); }
    `;
    const gutter = document.createElement('div');
    gutter.className = 'numbers';
    const toggle = document.createElement('button');
    toggle.type = 'button';
    const original = view.hasAttribute('data-original');
    let source, block, expanded;
    // Getting Started also packages these live samples into a downloadable project.
    view.fullSource = () => block && view.code === block.folded ? source : view.code;
    toggle.onclick = () => {
        expanded = !expanded;
        view.code = expanded ? source : block.folded;
    };
    pre.append(style, gutter);

    function draw() {
        if (view.code !== source && view.code !== block?.folded) {
            source = view.code || '';
            block = original ? undefined : importBlock(source, view.language);
            expanded = false;
            if (block) {
                view.code = block.folded;
                return;
            }
        }
        // The built-in copy button normally follows the displayed text.
        const copy = view.shadowRoot.querySelector('wa-copy-button');
        if (copy) copy.value = source;
        if (!code.firstChild || !pre.clientWidth) {
            gutter.replaceChildren();
            return;
        }
        if (!original && view.language === 'java') renderJavaComments(code, draw, expanded ? undefined : block?.offset);
        const range = new Range();
        const {top: origin, left} = gutter.getBoundingClientRect();
        const rows = [];
        const text = code.textContent;
        let part = code.firstChild, base = 0, position = 0, importEnd;
        for (const [i, line] of text.split('\n').entries()) {
            if (position === text.length) break;
            while (position >= base + part.textContent.length) {
                base += part.textContent.length;
                part = part.nextSibling;
            }
            const offset = position - base;
            position += line.length + 1;
            if (part.nodeType === Node.ELEMENT_NODE && !part.hasAttribute('raw')) {
                // Only the first source line gets a number in rendered documentation.
                if (!offset) rows[i] = part.getBoundingClientRect().top - origin;
                continue;
            }
            const node = part.nodeType === Node.TEXT_NODE ? part : part.firstChild;
            // On empty CRLF lines the CR belongs to the previous visual row.
            const start = line === '\r' && offset + 1 < node.length ? offset + 1 : offset;
            range.setStart(node, start);
            range.setEnd(node, start + 1);
            rows[i] = range.getBoundingClientRect().top - origin;
            if (!expanded && i === block?.start) {
                // Extend the gutter button over the summary without splitting the highlighter's text node.
                range.setEnd(node, offset + line.length);
                const summary = range.getBoundingClientRect();
                toggle.style.setProperty('--summary-left', (summary.left - left) + 'px');
                toggle.style.setProperty('--summary-width', summary.width + 'px');
                toggle.style.setProperty('--summary-height', summary.height + 'px');
            }
            if (expanded && i === block.start + block.skipped) {
                // Measure the last character so the guide includes wrapped continuations.
                const end = offset + line.trimEnd().length;
                range.setStart(node, end - 1);
                range.setEnd(node, end);
                const last = range.getBoundingClientRect();
                importEnd = last.top + last.height / 2 - origin - rows[block.start];
            }
        }
        const labels = rows.map((top, i) => {
            const number = i + 1 + (block && !expanded && i > block.start ? block.skipped : 0);
            const label = i === block?.start ? toggle : document.createElement('span');
            label.style.top = top + 'px';
            if (label === toggle) {
                label.title = (expanded ? 'Collapse ' : 'Expand ') + block.count + (block.count === 1 ? ' import' : ' imports');
                label.setAttribute('aria-label', label.title);
                label.setAttribute('aria-expanded', String(expanded));
                if (expanded) label.style.setProperty('--import-end', importEnd + 'px');
                label.textContent = String(number);
            } else {
                label.setAttribute('aria-hidden', 'true');
                label.textContent = String(number);
            }
            return label;
        });
        const focused = view.shadowRoot.activeElement === toggle;
        gutter.replaceChildren(...labels.filter(Boolean));
        if (focused) toggle.focus({preventScroll: true});
    }
    // Copy feedback bubbles the same lifecycle events as the surrounding dialog.
    const keepTooltipLocal = event => event.stopPropagation();
    view.addEventListener('wa-after-show', keepTooltipLocal);
    view.addEventListener('wa-after-hide', keepTooltipLocal);
    view.addEventListener('wa-load', draw);
    const changes = new MutationObserver(draw);
    changes.observe(code, {childList: true, characterData: true, subtree: true});
    const resize = new ResizeObserver(draw);
    resize.observe(pre);
    draw();
    return () => {
        view.removeEventListener('wa-after-show', keepTooltipLocal);
        view.removeEventListener('wa-after-hide', keepTooltipLocal);
        view.removeEventListener('wa-load', draw);
        changes.disconnect();
        resize.disconnect();
        gutter.remove();
        style.remove();
        if (block && view.code === block.folded) view.code = source;
        delete view.fullSource;
    };
}

export async function mountExampleGutters(signal) {
    await customElements.whenDefined('wa-code-highlighter');
    if (signal.aborted) return;
    const active = new Map();
    function register(view) {
        if (active.has(view) || !view.isConnected) return;
        const ready = view.updateComplete;
        active.set(view, {ready});
        ready.then(() => {
            const entry = active.get(view);
            if (entry?.ready === ready && !entry.cleanup) entry.cleanup = attach(view);
        });
    }

    // Angular inserts samples on route changes and when dialogs or details open.
    // Visit new subtrees only. Gutter updates live in shadow DOM outside this observer.
    const observer = new MutationObserver(records => {
        let removed = false;
        for (const record of records) {
            removed ||= record.removedNodes.length > 0;
            for (const node of record.addedNodes) {
                if (node.nodeType !== Node.ELEMENT_NODE) continue;
                if (node.matches('wa-code-highlighter')) register(node);
                else node.querySelectorAll('wa-code-highlighter').forEach(register);
            }
        }
        if (removed) {
            for (const [view, entry] of active) {
                if (view.isConnected) continue;
                entry.cleanup?.();
                active.delete(view);
            }
        }
    });
    observer.observe(document.body, {childList: true, subtree: true});
    signal.addEventListener('abort', () => {
        observer.disconnect();
        active.forEach(entry => entry.cleanup?.());
        active.clear();
    }, {once: true});
    document.querySelectorAll('wa-code-highlighter').forEach(register);
}
