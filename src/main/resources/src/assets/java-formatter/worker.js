// Official playground API. Refresh the pinned release with tools/vendor-java-formatter.py.
const wrapper = new URL('./21.2.0/open-java-format.js', self.location.href);
importScripts(wrapper.href);
const config = new GraalVM.Config();
config.wasm_path = wrapper.href + '.wasm';
const ready = GraalVM.run([], config);

// Format fragments in a legal Java context, removing only the scaffolding we added.
function formatFragment(source) {
    const direct = self.openJavaFormat.format(source);
    if (direct.ok) return direct.output;

    // A named annotation argument is neither an assignment nor a declaration.
    if (/^\s*\w+\s*=\s*@/.test(source)) {
        const annotation = self.openJavaFormat.format('@Example(' + source + ')\nclass Sample {}');
        const match = annotation.ok && /^@Example\(([\s\S]+)\)\s*class Sample \{\}\s*$/.exec(annotation.output);
        if (match) return match[1].trim();
    }

    const contexts = [
        ['class Sample {\n    void example() {', '    }\n}', 8],
        ['module sample {', '}', 4],
        ['class Sample {', '}', 4],
        ['', 'class Sample {}', 0],
    ];
    for (const [before, after, indent] of contexts) {
        const result = self.openJavaFormat.format(before + '\n' + source + '\n' + after);
        if (!result.ok) continue;
        const code = result.output.trimEnd();
        if (!code.startsWith(before) || !code.endsWith('\n' + after)) continue;
        return code.slice(before.length, -after.length - 1).trimEnd()
            .split('\n').map(line => line.startsWith(' '.repeat(indent)) ? line.slice(indent) : line)
            .join('\n').trimStart();
    }
    // An expression copied without a semicolon can be formatted as a return value.
    const expression = self.openJavaFormat.format('class Sample {\n    Object value() {\n        return ' + source + ';\n    }\n}');
    const body = expression.ok && /^class Sample \{\n    Object value\(\) \{\n        return\s+([\s\S]+);\n    \}\n\}\s*$/.exec(expression.output);
    return body ? body[1].replace(/^ {8}/gm, '') : null;
}

// Some examples combine package-info, module directives and usage in one view.
function format(source) {
    const formatted = formatFragment(source);
    if (formatted != null) return formatted;
    const sections = source.split(/\r?\n(?:[ \t]*\r?\n)+(?=\S)/);
    if (sections.length < 2) return null;
    const parts = sections.map(formatFragment);
    return parts.every(Boolean) ? parts.map(part => part.trimEnd()).join('\n\n') : null;
}

self.onmessage = async ({ data: { id, source } }) => {
    try {
        await ready;
        const start = performance.now();
        const code = format(source);
        const elapsed = performance.now() - start;
        self.postMessage({ id, code, elapsed });
    } catch {
        // Keep the original file available on browsers without WasmGC.
        self.postMessage({ id, code: null });
    }
};
