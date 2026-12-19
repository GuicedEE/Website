// Official playground API. Refresh the pinned release with tools/vendor-java-formatter.py.
const wrapper = new URL('./21.2.0/open-java-format.js', self.location.href);
importScripts(wrapper.href);
const config = new GraalVM.Config();
config.wasm_path = wrapper.href + '.wasm';
const ready = GraalVM.run([], config);

self.onmessage = async ({ data: { id, source } }) => {
    try {
        await ready;
        const start = performance.now();
        const result = self.openJavaFormat.format(source);
        const elapsed = performance.now() - start;
        self.postMessage({ id, code: result.ok ? result.output : null, elapsed });
    } catch {
        // Keep the original file available on browsers without WasmGC.
        self.postMessage({ id, code: null });
    }
};
