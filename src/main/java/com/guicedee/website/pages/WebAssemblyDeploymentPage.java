package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-webassembly-deployment")
@NgRoutable(path = "platform/webassembly-deployment")
public class WebAssemblyDeploymentPage extends WebsitePage<WebAssemblyDeploymentPage> implements INgComponent<WebAssemblyDeploymentPage> {
    public WebAssemblyDeploymentPage() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(richText("Start with the [WebAssembly examples](https://github.com/GuicedEE/Examples/tree/master/WebAssembly) or browse the [runtime and compiler sources](https://github.com/GuicedEE/WebAssembly). To see it working now, open the [Angular example](https://jwebmp.com/examples/webassembly/angular.html) and click **Double** twice. The value changes from 1 to 2 to 4.", "m"));
        content.add(headingText("h2", "l", "1. Prepare the source"));
        content.add(bodyText("Use Linux x86-64, JDK 25 and Python 3.12 or later. For the browser build, install Node.js 24 and npm. The repository includes the Maven wrapper. These steps reproduce the verified build with its pinned Guiced 2.7 snapshot inputs.", "m"));
        content.add(codeBlockWithTitle("Get the verified revision", """
                git clone https://github.com/GuicedEE/WebAssembly.git
                cd WebAssembly
                git checkout c8c0dfb34dc5b628182d0cbe9f863d08b448a0a0""", "bash"));
        content.add(bodyText("Choose either path below. Start each one at the repository root. The browser and standalone hosts use different binaries.", "m"));

        content.add(headingText("h2", "l", "2A. Run Java in a browser"));
        addGuideSubheading(content, "Build the Wasm GC module and test the browser");
        content.add(bodyText("TeaVM compiles the Java entry point and generates its JavaScript loader. Playwright checks the result in Chromium and Firefox.", "m"));
        content.add(codeBlockWithTitle("Build and verify", """
                ./browser/build.sh
                (cd browser && npm ci && npx --no-install playwright install --with-deps chromium firefox && npm test)""", "bash"));
        addGuideSubheading(content, "Serve the example locally");
        content.add(codeBlockWithTitle("Stage the page, host imports and compiled files", """
                mkdir -p target/browser-demo
                cp -R browser/fixture/. target/browser-demo/
                cp browser/target/bundle/fixture.wasm browser/target/bundle/fixture.wasm-runtime.js target/browser-demo/
                python3 -m http.server 8080 --bind 127.0.0.1 --directory target/browser-demo""", "bash"));
        content.add(richText("Open `http://127.0.0.1:8080/` in your browser. The Java export `twice(21)` displays **Result 42**. Run `window.probe.exports.twice(13)` in the browser console to check for **26**.", "m"));
        addGuideSubheading(content, "Publish the browser files");
        content.add(richText("Publish the contents of `target/browser-demo` at the site root. Serve `.wasm` as `application/wasm`. Use Fetch or WebSockets for JVM services such as databases, messaging, SMTP and discovery.", "m"));
        content.add(infoNote("If loading fails, check the network responses for `fixture.wasm`, its matching loader, `host.js` and `serial.js`."));

        content.add(headingText("h2", "l", "2B. Run a standalone WASI command"));
        addGuideSubheading(content, "Build and verify Guice injection");
        content.add(bodyText("The runner prepares Wasmtime and wasi-sdk. To use existing installations, set WASMTIME to the executable and WASI_SDK_PATH to the SDK directory. The first command below sets the Linux stack limit used by the verified build.", "m"));
        content.add(codeBlockWithTitle("Build the command and run the checks", """
                ulimit -s 32768
                python3 scripts/run_probe.py guice-minimal
                python3 scripts/run_probe.py guice""", "bash"));
        content.add(richText("Check `target/evidence/guice/result.json` and the execution log for `WASI_GUICE_OK constructor provider singleton scope interceptor`. The example registers the intercepted method at build time. Register any additional methods before compiling.", "m"));
        addGuideSubheading(content, "Deploy the command module");
        content.add(bodyText("Copy target/c/guice/guice.wasm to a Wasmtime host. With Wasmtime 50.0.1 on PATH, run the command below from the build root or adjust the path on the destination. Check for the same success message.", "m"));
        content.add(codeBlockWithTitle("Launch with Wasmtime", """
                wasmtime run -W exceptions=y -W timeout=30s target/c/guice/guice.wasm""", "bash"));
        content.add(richText("See [WebAssembly capabilities](/capabilities#webassembly), the [component matrix](https://github.com/GuicedEE/WebAssembly/blob/main/docs/browser-candidate-2.7.0-snapshot.md) and the [WASI HTTP examples](https://github.com/GuicedEE/WebAssembly/tree/main/http) for supported operations and host requirements.", "m"));
        add(platformPage(PlatformTopic.WEBASSEMBLY_DEPLOYMENT,
                "Run Java in the browser or on Wasmtime",
                "WebAssembly is a core GuicedEE capability. Use Wasm GC for interactive browser applications and WASI for standalone commands.",
                content));
    }
}
