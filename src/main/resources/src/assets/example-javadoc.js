// Render only trusted formatting primitives. Comment content never becomes HTML.
const styles = new CSSStyleSheet();
styles.replaceSync(`
    :host { display: inline-block; width: 100%; vertical-align: top; position: relative;
        color: light-dark(#256452, #87c6ad); }
    article { white-space: normal; overflow-wrap: anywhere; box-sizing: border-box;
        margin: .18em 0 .45em; padding: .38em 2.3em .42em .95em;
        border-left: 2px solid light-dark(#69a58d, #437b67);
        background: linear-gradient(90deg, color-mix(in srgb, currentColor 6%, transparent), transparent);
        font: 1.1em/1.55 var(--wa-font-family-body, system-ui); }
    :host(.line-comment) article { white-space: pre-wrap; }
    p, pre, dl { margin: 0; }
    article > * + * { margin-top: .65em; }
    code, pre { font: .9em/1.5 var(--wa-font-family-code, monospace); }
    code { color: light-dark(#214d62, #c3e4f2); background: color-mix(in srgb, currentColor 10%, transparent);
        padding: .08em .32em; border-radius: .28em; box-decoration-break: clone; }
    pre { white-space: pre-wrap; padding-left: 1.2em; }
    dl { display: grid; grid-template-columns: fit-content(35%) minmax(0,1fr); gap: .3em 1em; }
    dt { font-weight: 600; }
    dd { margin: 0; }
    button { position: absolute; top: .2em; right: .2em; cursor: pointer; border: 0; padding: .25em;
        border-radius: .25em; color: inherit; background: transparent; font: inherit; opacity: .8; }
    button:is(:hover,:focus-visible) { background: color-mix(in srgb, currentColor 14%, transparent); opacity: 1; }
    :host([raw]) { box-sizing: border-box; padding-right: 2.4em; color: var(--comment-color); }
    :host([first]) { width: calc(100% - 2.8em); }
    :host([raw]) button { background: var(--syntax-background, var(--wa-color-neutral-fill-quiet)); }
`);

function element(tag, text) {
    const el = document.createElement(tag);
    if (text) el.textContent = text;
    return el;
}

function inline(parent, text) {
    const tokens = /\{@(code|link|linkplain|literal|value)\s+([^}]+)\}|<(code|tt|b|strong|i|em)>(.*?)<\/\3>|\x60([^\x60]+)\x60/gi;
    let pos = 0;
    for (const match of text.matchAll(tokens)) {
        parent.append(text.slice(pos, match.index));
        const [, kind, value, tag, body, tick] = match;
        const ref = kind === 'link' || kind === 'linkplain';
        const content = ref ? value.replace(/^\S+\s+/, '').replace(/^#/, '') : value ?? body ?? tick;
        if (kind === 'literal') parent.append(content);
        else parent.append(element(/^(b|i|strong|em)$/i.test(tag) ? tag : 'code', content));
        pos = match.index + match[0].length;
    }
    parent.append(text.slice(pos));
}

const labels = { param: 'Parameter', return: 'Returns', throws: 'Throws', exception: 'Throws',
    since: 'Since', see: 'See also', author: 'Author', apiNote: 'API note', implNote: 'Implementation note',
    implSpec: 'Implementation requirements', deprecated: 'Deprecated', version: 'Version' };

function render(comment) {
    const article = element('article');
    const text = comment.trim().slice(3, -2).replace(/^[ \t]*\* ?/gm, '').trim();
    const sections = text.split(/\n(?=@\w+)/);
    const body = text.startsWith('@') ? '' : sections.shift();
    for (const part of body.split(/(<pre>[\s\S]*?<\/pre>)/i)) {
        if (/^<pre>/i.test(part)) {
            const sample = part.slice(5, -6).trim().replace(/^\{@code\b([\s\S]*)\}$/, '$1');
            const lines = sample.replace(/^\s*\n/, '').trimEnd().split('\n');
            const indent = Math.min(...lines.filter(s => s.trim()).map(s => s.search(/\S/)));
            article.append(element('pre', lines.map(s => s.slice(indent)).join('\n')));
            continue;
        }
        for (const para of part.split(/<\/?p>|<br\s*\/?>|\n\s*\n/i)) {
            if (!para.trim()) continue;
            const p = element('p');
            inline(p, para.trim().replace(/\s+/g, ' '));
            article.append(p);
        }
    }
    const list = element('dl');
    for (const section of sections) {
        const [key, ...words] = section.slice(1).trim().split(/\s+/);
        const dd = element('dd');
        if (['param', 'throws', 'exception', 'see'].includes(key) && words.length && !words[0].startsWith('{')) {
            dd.append(element('code', words.shift()), ' ');
        }
        inline(dd, words.join(' '));
        list.append(element('dt', labels[key] ?? key), dd);
    }
    if (list.childElementCount) article.append(list);
    return article;
}

// Use the grammar's comment ranges to skip text blocks and literals.
// Split backwards to keep earlier offsets and the highlighter's live ranges valid.
export function renderJavaComments(code, redraw, foldedImportOffset) {
    const node = code.firstChild;
    if (!node || node.nextSibling || !CSS.highlights) return;
    const comments = [...(CSS.highlights.get('wa-comment') ?? [])]
        .filter(r => r.startContainer === node && r.endContainer === node && r.startOffset !== foldedImportOffset)
        .sort((a, b) => b.startOffset - a.startOffset);
    for (let i = 0; i < comments.length; i++) {
        const range = comments[i];
        const comment = range.toString();
        const line = comment.startsWith('//');
        if (!line && !comment.startsWith('/**')) continue;
        let start = node.data.lastIndexOf('\n', range.startOffset - 1) + 1;
        const end = range.endOffset;
        const indent = node.data.slice(start, range.startOffset);
        if (indent.trim() || !/^[ \t]*\r?(?:\n|$)/.test(node.data.slice(end))) continue;
        const article = line ? element('article') : render(comment);
        if (line) {
            // Group adjacent standalone lines, preserving indentation inside commented examples.
            const lines = [comment.slice(2).replace(/^ /, '')];
            while (i + 1 < comments.length) {
                const previous = comments[i + 1];
                const before = node.data.lastIndexOf('\n', previous.startOffset - 1) + 1;
                if (node.data.slice(before, previous.startOffset) !== indent ||
                    !/^[ \t]*\r?\n$/.test(node.data.slice(previous.endOffset, start)) ||
                    !previous.toString().startsWith('//')) break;
                lines.push(previous.toString().slice(2).replace(/^ /, ''));
                start = before;
                i++;
            }
            inline(article, lines.reverse().join('\n'));
            article.style.marginInlineStart = indent.replaceAll('\t', '    ').length + 'ch';
        }
        if (!article.textContent) continue;
        const host = element('span');
        host.className = line ? 'line-comment' : 'javadoc';
        if (!start) host.setAttribute('first', '');
        const root = host.attachShadow({mode: 'open'});
        root.adoptedStyleSheets = [styles];
        const button = element('button', '</>');
        button.type = 'button';
        const label = line ? 'comment' : 'Javadoc';
        button.title = 'Show ' + label + ' source';
        button.setAttribute('aria-label', button.title);
        const slot = element('slot');
        button.onclick = () => {
            const raw = host.toggleAttribute('raw');
            button.title = raw ? 'Render ' + label : 'Show ' + label + ' source';
            button.setAttribute('aria-label', button.title);
            button.textContent = raw ? 'Aa' : '</>';
            root.firstChild.replaceWith(raw ? slot : article);
            redraw();
        };
        root.append(article, button);
        node.splitText(end);
        const raw = node.splitText(start);
        raw.replaceWith(host);
        host.append(raw);
    }
}
