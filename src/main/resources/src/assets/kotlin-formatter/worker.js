// Refresh the pinned browser release with tools/vendor-kotlin-formatter.py.
import { formatSync, init } from './0.5.0/dist/index.browser.js';

let ready;
self.onmessage = async ({ data: { id, source } }) => {
    try {
        ready ??= init({ url: new URL('./0.5.0/kotlin_fmt.wasm', import.meta.url), encoding: 'none' });
        await ready;
        const start = performance.now();
        const code = formatSync(source, { style: 'kotlinlang', removeUnusedImports: false });
        self.postMessage({ id, code, elapsed: performance.now() - start });
    } catch {
        self.postMessage({ id, code: null });
    }
};
