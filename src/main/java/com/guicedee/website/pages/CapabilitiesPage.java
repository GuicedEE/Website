package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;

@NgComponent("guicedee-capabilities")
@NgRoutable(path = "capabilities")
public class CapabilitiesPage extends WebsitePage<CapabilitiesPage> implements INgComponent<CapabilitiesPage> {
    public CapabilitiesPage() {
        packCapabilities();
    }

    private DivSimple<?> exampleDisclosure(String title, UsageSample sample) {
        var details = pageDetails(title);
        details.addClass("code-details");
        details.add(sample.content());
        return details;
    }

    private UsageSample commandUsage(String maven, String gradle) {
        return new UsageSample("app.useGradle() ? 'Gradle · Shell' : 'Maven · Shell'",
                buildToolSamples(maven, gradle, "bash", "bash"));
    }

    private UsageSample containerUsage() {
        String docker = """
                FROM gcr.io/distroless/base-nossl-debian12
                COPY %s/jlink-image /app/jrt
                ENV CLOUD=true
                ENTRYPOINT ["/app/jrt/bin/myservice"]""";
        return new UsageSample("'Dockerfile'", buildToolSamples(docker.formatted("target"),
                docker.formatted("build"), "dockerfile", "dockerfile"));
    }

    private void packCapabilities() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.Large);
        layout.addClass("platform-guide indexed-guide chapter-guide");
        getMain().add(layout);
        layout.add(buildIntro());
        addChapters(layout,
                new Topic("Core & configuration", buildArchitectureSection(), buildInjectionCapability(), buildConfigCapability()),
                new Topic("HTTP & proxy", buildWebCapability(), buildHttpProxyCapability()),
                new Topic("REST APIs", buildRestCapability(), buildRestClientCapability()),
                new Topic("Authentication", buildSecurityCapability()),
                new Topic("Identity providers", buildProviders()),
                new Topic("Authorization", buildAuthorization()),
                new Topic("WebSockets", buildWebSocketCapability()),
                new Topic("Persistence", buildPersistenceCapability()),
                new Topic("Redis", buildRedisCapability()),
                new Topic("RabbitMQ", buildMessagingCapability()),
                new Topic("Apache Kafka", buildKafka()),
                new Topic("IBM MQ", buildIbmMq()),
                new Topic("Modular SDKs", buildModularSdkPreview()),
                new Topic("Service discovery", buildServiceDiscoveryCapability()),
                new Topic("Runtime detection", buildRuntimeAutoconfigureCapability()),
                new Topic("Verticles", buildVerticleCapability()),
                new Topic("Clustering & continuity", buildClusteringCapability()),
                new Topic("JLink & deployment", buildJLinkCapability()),
                new Topic("WebAssembly", buildWebAssemblySupport()),
                new Topic("Observability", buildObservabilityCapability()),
                new Topic("Logging", buildLoggingCapability()),
                new Topic("Fault tolerance", buildFaultToleranceCapability()));
    }

    private WaStack<?> buildWebAssemblySupport() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        // Preserve the heading fragment used by earlier home-page and search links.
        content.setID("find-portable-java-one-proven-step-at-a-time");
        content.add(richText("WebAssembly is a core GuicedEE capability. Follow the [step-by-step deployment guide](/platform/webassembly-deployment) or open the [WebAssembly examples](https://github.com/GuicedEE/Examples/tree/master/WebAssembly).", "m"));
        var hosts = grid(2);
        hosts.add(withUsage(contentCard(
                "Browser Wasm GC",
                "Chrome for Testing 159.0.8154.6 and Firefox 159.0 on Linux x86-64 loaded the TeaVM module and its JavaScript runtime. Both passed synchronous Guice injection, provider and scope cleanup, typed Fetch requests and WebSocket reconnection.",
                "A JWebMP badge rendered identically on the JVM, in Wasmtime and in both browsers. The browsers also exercised Bootstrap 5.3.8 collapse and an Angular 22.2.6 button that called Wasm twice, displaying 1, 2 and 4.",
                Appearance.Outlined, "m", "m"),
                "Browser Wasm GC", "Serve the compiled browser assets over HTTP and open the local page in a WebAssembly GC browser.",
                fixedUsage("cd browser\n# In the directory containing the built index.html\npython3 -m http.server 8000 --bind 127.0.0.1", "bash")));
        hosts.add(withUsage(contentCard(
                "Standalone WASI in Wasmtime",
                "All 11 workflow jobs passed, including five Guice compiler probes. The five used the TeaVM 0.16.0 C backend and wasi-sdk 34. Wasmtime 50.0.1 exercised constructor injection, providers, singleton and request scopes, reflective calls, generic metadata, queues, atomics and cooperative locks.",
                "The build registered GuiceProbe.Service.value() for interception. In Wasmtime one injector called through to the service and another returned early. Each additional intercepted method needs build-time registration.",
                Appearance.Outlined, "m", "m"),
                "Standalone WASI in Wasmtime", "Run a compiled WASI command with Wasmtime. Replace the filename with your build output.",
                fixedUsage("wasmtime run orders.wasm", "bash")));
        content.add(hosts);
        content.add(richText(
                "Separate [WASI HTTP examples](https://github.com/GuicedEE/WebAssembly/blob/ea18359fd4eb58022d9a5d63fa78efd53e081605/docs/portable-baseline.md) verified 120 raw and 150 typed outbound requests, including Jackson decoding and recovery after failures. A bounded inbound route handled 18 wire requests.",
                "m"));
        content.add(headingText("h3", "m", "What stays on the JVM"));
        content.add(bodyText(
                "The browser sends requests to JVM services. Database access, broker connections, SMTP, cluster discovery and inbound HTTP servers run there. The build host generates the Angular component and compiles the application before the browser loads it.",
                "m"));
        content.add(richText(
                "[Read the component support matrix](https://github.com/GuicedEE/WebAssembly/blob/ea18359fd4eb58022d9a5d63fa78efd53e081605/docs/browser-candidate-2.7.0-snapshot.md) for the tested operations, dependency versions and limits.", "m"));
        content.add(richText(
                "Reproduce the [browser example](https://github.com/GuicedEE/WebAssembly/blob/c8c0dfb34dc5b628182d0cbe9f863d08b448a0a0/browser/README.md) or the [standalone probes](https://github.com/GuicedEE/WebAssembly/blob/c8c0dfb34dc5b628182d0cbe9f863d08b448a0a0/README.md). "
                        + "See the [hosted browser results](https://github.com/GuicedEE/WebAssembly/actions/runs/47222369029) and [hosted WASI results](https://github.com/GuicedEE/WebAssembly/actions/runs/47222370009) from the same revision.",
                "m"));
        return guideStep("webassembly", "find-webassembly-support-in-guiced-2-7-0",
                "Choose a WebAssembly host",
                "Choose the browser for page interactions or WASI for standalone command modules. Each host has its own verified set of operations.",
                content);
    }

    private WaCard<?> buildIntro() {
        var content = new WaStack<>();
        content.setGap(PageSize.Small);
        var heading = homeHeading("Capabilities", FontAwesomeSharpDuotoneIcons.star);
        heading.setID("find-platform-capabilities");
        heading.addAttribute("data-search-anchor", "find-platform-capabilities");
        content.add(heading);
        content.add(headingText("h2", "l", "Choose the modules for your application"));
        content.add(bodyText("Select a topic in the menu or follow the chapter links. Open a card to see the code, build settings or configuration for that feature.", "m"));
        var card = new WaCard<>();
        card.setAppearance(Appearance.Filled);
        card.addClass("page-intro-banner");
        card.add(content);
        return card;
    }

    private WaStack<?> buildArchitectureSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var diagrams = new WaGrid<>();
        diagrams.addClass("architecture-comparison");
        diagrams.setGap(PageSize.Large);
        var diagram = new WaStack<>();
        diagram.setTag("figure");
        diagram.addAttribute(
                "aria-label", "Application architecture: your code, selected modules, and the Guiced foundation");
        diagram.setGap(PageSize.Small);
        diagram.addStyle("width:100%;max-width:48rem;margin:0 auto;box-sizing:border-box");
        diagram.add(headingText("h3", "m", "JVM application"));

        diagram.add(architectureLayer("Your application", "Business logic, services and endpoints", false,
                "Inject a service into the resource that handles incoming orders.",
                    sourceUsage("@Inject private OrderService orders;", "@Inject lateinit var orders: OrderService")));
        diagram.add(architectureConnector());

        var modules = architectureLayer("Modules you choose", "Choose HTTP, data, messaging, security or observability modules", false,
                "Import the GuicedEE BOM and add the REST adapter to expose resources.",
                    dependencyUsage("com.guicedee", "rest"));
        diagram.add(modules);
        diagram.add(architectureConnector());
        diagram.add(architectureLayer(
                "Guiced foundation", "Guice injection and lifecycle · Vert.x reactive runtime", true,
                "Resolve the application injector at startup.",
                    sourceUsage("IGuiceContext.instance().inject();", "IGuiceContext.instance().inject()")));

        var caption = bodyText("Java 25 · JPMS modules · One aligned BOM", "s");
        caption.setTag("figcaption");
        caption.setWaColorText("quiet");
        caption.addStyle("text-align:center;padding-top:var(--wa-spacing-small)");
        diagram.add(caption);
        diagrams.add(diagram);

        var wasm = new WaStack<>();
        wasm.setTag("figure");
        wasm.setGap(PageSize.Small);
        wasm.addAttribute("aria-label", "WebAssembly execution hosts and JVM services");
        wasm.addStyle("width:100%;margin:0;box-sizing:border-box");
        wasm.add(headingText("h3", "m", "WebAssembly execution hosts"));
        wasm.add(architectureLayer("Browser", "Wasm GC and JavaScript share page events, Fetch and WebSockets", false,
                "Check that the web server returns the WebAssembly MIME type for the compiled module.",
                    fixedUsage("curl -I http://localhost:8000/app.wasm\n# Expect Content-Type: application/wasm", "bash")));
        wasm.add(architectureLayer("Standalone", "Wasmtime runs WASI command modules compiled from Java", false,
                "Run the compiled command with the standalone WASI host.",
                    fixedUsage("wasmtime run app.wasm", "bash")));
        var wasmCaption = bodyText("Guiced GuicedVersionHere · Server-side integrations run on the JVM", "s");
        wasmCaption.setTag("figcaption");
        wasmCaption.setWaColorText("quiet");
        wasmCaption.addStyle("text-align:center;padding-top:var(--wa-spacing-small)");
        wasm.add(wasmCaption);
        diagrams.add(wasm);
        content.add(diagrams);

        return guideStep("architecture", "find-layered-composable-modular",
                "Compose a modular application",
                "Compose your application from JPMS modules. Add only what you need.",
                content);
    }

    private WaCard<?> architectureLayer(String title, String description, boolean foundation,
                                        String explanation, UsageSample example) {
        var card = new WaCard<>();
        card.setAppearance(foundation ? Appearance.Filled : Appearance.Outlined);
        card.addStyle("width:100%;box-sizing:border-box");
        if (foundation) {
            card.addStyle("--wa-panel-border-color:var(--wa-color-brand)");
        }
        var text = new WaStack<>();
        text.setGap(PageSize.ExtraSmall);
        text.add(headingText("h3", "m", title));
        var detail = bodyText(description, "m");
        detail.setWaColorText("quiet");
        text.add(detail);
        card.add(text);
        return withUsage(card, title, explanation, example);
    }

    private DivSimple<?> architectureConnector() {
        var connector = new DivSimple<>();
        connector.addAttribute("aria-hidden", "true");
        connector.addStyle("text-align:center;color:var(--wa-color-brand);font-size:1.5rem;line-height:1");
        connector.setText("↓");
        return connector;
    }

    private WaStack<?> buildInjectionCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard(
                "ClassGraph discovery",
                "Scans application classes and annotations at startup to discover components and modules.",
                "JVM scanner mode",
                "Open the resource package for injection after discovery.",
                fixedUsage("opens com.example.orders to com.google.guice;", "jpms")));
        grid.add(usageCard(
                "SPI discovery",
                "Registers application discovery providers through JPMS or META-INF/services without a ClassGraph scan. Native-image uses SPI discovery.",
                "JVM and native-image",
                "Register the discovery provider in the application descriptor.",
                fixedUsage("provides IGuiceDiscovery\n    with com.example.OrderDiscovery;", "jpms")));
        grid.add(usageCard(
                "Guice injector",
                "Full Google Guice 7 injector with AOP, multibindings, and assisted inject support.",
                null,
                "Resolve the service once the context has started.",
                sourceUsage("OrderService orders = IGuiceContext.get(OrderService.class);",
                        "val orders = IGuiceContext.get(OrderService::class.java)")));
        grid.add(usageCard(
                "SPI lifecycle",
                "IGuiceConfigurator → IGuicePreStartup → IGuiceModule → IGuicePostStartup → IGuicePreDestroy.",
                null,
                "Register the startup hook that warms the cache after injection.",
                fixedUsage("provides IGuicePostStartup\n    with com.example.AppStartup;", "jpms")));
        grid.add(usageCard(
                "@CallScope",
                "Context-scoped injection across application entry points, including REST requests, WebSocket connections and event bus messages. The call context can propagate across asynchronous work.",
                null,
                "Inject this component wherever the current call is handled.",
                sourceUsage("@CallScope\npublic class RequestState { public String orderId; }",
                        "@CallScope\nclass RequestState { var orderId: String? = null }")));
        grid.add(usageCard(
                "@InjectLogger", "Named Log4j2 logger injection — no static fields, no boilerplate.", null,
                "Give the handler its own logging category.",
                sourceUsage("@InjectLogger(\"orders\")\nprivate Logger log;",
                        "@InjectLogger(\"orders\")\nlateinit var log: Logger")));
        grid.add(usageCard(
                "@Verticle", "Scope components to dedicated Vert.x verticles for isolated execution.", null,
                "Place the descriptor alongside the order resources.",
                fixedUsage("@Verticle(value = \"orders\", workerPoolSize = 8)\npackage com.example.orders;", "package")));
        content.add(grid);
        var discoveryBenchmarks = new WaButton<>("Compare discovery benchmarks", Variant.Brand);
        discoveryBenchmarks.setAppearance(Appearance.Outlined);
        discoveryBenchmarks.setAsLink(
                "https://github.com/GuicedEE/benchmarks/blob/master/RESULTS.md#jvm-discovery-boundaries",
                "_blank",
                null);
        discoveryBenchmarks.addAttribute("rel", "noopener noreferrer");
        content.add(discoveryBenchmarks);

        content.add(sourceExample("Example: Custom lifecycle hook", """
                        public class AppStartup
                            implements IGuicePostStartup<AppStartup> {

                            @Inject
                            private SomeService service;

                            @Override
                            public List<Uni<Boolean>> postLoad() {
                                service.warmUpCaches();
                                return List.of(Uni.createFrom().item(true));
                            }

                            @Override
                            public Integer sortOrder() {
                                return 100; // lower = earlier
                            }
                        }""", """
                        class AppStartup : IGuicePostStartup<AppStartup> {

                            @Inject
                            lateinit var service: SomeService

                            override fun postLoad(): List<Uni<Boolean>> {
                                service.warmUpCaches()
                                return listOf(Uni.createFrom().item(true))
                            }

                            override fun sortOrder(): Int {
                                return 100 // lower = earlier
                            }
                        }"""));

        return guideStep("injection-lifecycle", "find-the-foundation-of-everything",
                "Discover components and manage their lifecycle",
                "com.guicedee:inject — ClassGraph or SPI discovery, Guice DI, and deterministic lifecycle hooks.",
                content);
    }

    private WaStack<?> buildWebCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard("Auto-start HTTP", "HTTP server starts via IGuicePostStartup. Default port 8080.", null,
                "With the BOM imported, add the web module and start the context. The default port is 8080.",
                dependencyUsage("com.guicedee", "web")));
        grid.add(usageCard("HTTPS/TLS", "JKS and PKCS#12 keystores auto-detected by file extension.", null,
                "Mount the keystore and inject HTTPS_KEYSTORE_PASSWORD through your secret store.",
                fixedUsage("HTTPS_ENABLED=true\nHTTPS_PORT=8443\nHTTPS_KEYSTORE=/run/secrets/server.p12\nHTTPS_KEYSTORE_TYPE=PKCS12", "properties")));
        grid.add(usageCard(
                "Body handling", "BodyHandler pre-configured with uploads, form merging, size limits.", null,
                "Limit requests to one MiB and test both sides of the limit.",
                fixedUsage("VERTX_MAX_BODY_SIZE=1048576", "properties")));
        grid.add(usageCard("Per-verticle routers", "Isolated sub-routers for @Verticle-annotated packages.", null,
                "Put the route configurator in this package to isolate its routes.",
                fixedUsage("@Verticle(value = \"orders-api\", capabilities = {Capabilities.Rest})\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "3 SPI extension points",
                "VertxHttpServerOptionsConfigurator, VertxHttpServerConfigurator, VertxRouterConfigurator.",
                null,
                "Register a router hook to add a route after server creation.",
                fixedUsage("provides VertxRouterConfigurator\n    with com.example.MyRoutes;", "jpms")));
        grid.add(usageCard(
                "Environment-driven", "HTTP_PORT, HTTPS_PORT, HTTP_ENABLED, HTTPS_ENABLED, and more.", null,
                "Change the listener port before startup.",
                fixedUsage("HTTP_ENABLED=true\nHTTP_HOST=127.0.0.1\nHTTP_PORT=9090", "properties")));
        content.add(grid);

        content.add(sourceExample("Custom route via SPI", """
                        public class MyRoutes
                            implements VertxRouterConfigurator<MyRoutes> {

                            @Override
                            public Router builder(Router router) {
                                router.get("/ping").handler(ctx ->
                                    ctx.response().end("pong"));
                                return router;
                            }

                            @Override
                            public Integer sortOrder() { return 500; }
                        }""", """
                        class MyRoutes : VertxRouterConfigurator<MyRoutes> {

                            override fun builder(router: Router): Router {
                                router.get("/ping").handler { ctx -> ctx.response().end("pong") }
                                return router
                            }

                            override fun sortOrder(): Int { return 500 }
                        }"""));

        return guideStep("http-server", "find-reactive-by-nature",
                "Start an HTTP server",
                "com.guicedee:web — Vert.x 5 HTTP/HTTPS server with Router and BodyHandler.",
                content);
    }

    private WaStack<?> buildHttpProxyCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard(
                "Reverse proxy",
                "Forward all traffic from a proxy port to an origin server with a single module.",
                null,
                "Return this connection from the gateway module.",
                sourceUsage("new ProxyConnectionInfo()\n    .setProxyPort(8080)\n    .setOriginHost(\"api-server\")\n    .setOriginPort(3000);",
                        "ProxyConnectionInfo()\n    .setProxyPort(8080)\n    .setOriginHost(\"api-server\")\n    .setOriginPort(3000)")));
        grid.add(usageCard(
                "WebSocket support",
                "WebSocket upgrades forwarded transparently to the origin. Toggle with setWebSocketEnabled().",
                null,
                "Allow upgrades on the WebSocket origin connection.",
                sourceUsage("new ProxyConnectionInfo().setWebSocketEnabled(true);",
                        "ProxyConnectionInfo().setWebSocketEnabled(true)")));
        grid.add(usageCard(
                "Response caching", "Built-in cache with CacheOptions. Enable via setCachingEnabled(true).", null,
                "Enable caching on a proxy serving public content.",
                sourceUsage("new ProxyConnectionInfo().setCachingEnabled(true);",
                        "ProxyConnectionInfo().setCachingEnabled(true)")));
        grid.add(usageCard(
                "Interceptors",
                "Add ProxyInterceptor classes via Guice — rewrite headers, filter bodies, short-circuit responses.",
                null,
                "Register your interceptor on the proxy connection before startup.",
                sourceUsage("new ProxyConnectionInfo().addInterceptor(HeaderInterceptor.class);",
                        "ProxyConnectionInfo().addInterceptor(HeaderInterceptor::class.java)")));
        grid.add(usageCard(
                "Environment-driven", "PROXY_HOST, PROXY_PORT, PROXY_ORIGIN_HOST, PROXY_ORIGIN_PORT env vars.", null,
                "Forward the gateway listener to the internal API.",
                fixedUsage("PROXY_PORT=8080\nPROXY_ORIGIN_HOST=api-server\nPROXY_ORIGIN_PORT=3000", "properties")));
        grid.add(usageCard("@Named binding", "Inject HttpProxy with @Named qualifier for multi-proxy setups.", null,
                "Match the qualifier to the ProxyConnectionInfo name.",
                sourceUsage("@Inject @Named(\"api-gateway\")\nprivate HttpProxy gateway;",
                        "@Inject @Named(\"api-gateway\")\nlateinit var gateway: HttpProxy")));
        content.add(grid);

        content.add(sourceExample("Reverse proxy module", """
                        public class ApiGateway extends ProxyModule<ApiGateway> {

                            @Override
                            protected ProxyConnectionInfo getProxyConnectionInfo() {
                                return new ProxyConnectionInfo()
                                        .setName("api-gateway")
                                        .setProxyPort(8080)
                                        .setOriginHost("api-server")
                                        .setOriginPort(3000)
                                        .setWebSocketEnabled(true)
                                        .setCachingEnabled(false);
                            }
                        }""", """
                        class ApiGateway : ProxyModule<ApiGateway>() {

                            override fun getProxyConnectionInfo(): ProxyConnectionInfo {
                                return ProxyConnectionInfo()
                                        .setName("api-gateway")
                                        .setProxyPort(8080)
                                        .setOriginHost("api-server")
                                        .setOriginPort(3000)
                                        .setWebSocketEnabled(true)
                                        .setCachingEnabled(false)
                            }
                        }"""));

        return guideStep("http-proxy", "find-reverse-proxy-made-simple",
                "Forward requests through a reverse proxy",
                "com.guicedee:vertx + io.vertx:vertx-http-proxy — Vert.x 5 reverse proxy with interceptors, caching, and WebSocket support.",
                content);
    }

    private WaStack<?> buildServiceDiscoveryCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard(
                "Kubernetes resolution",
                "Resolves services via Kubernetes endpoints API with automatic namespace detection.",
                null,
                "Resolve endpoints in the namespace hosting the orders service.",
                fixedUsage("SERVICE_RESOLVER_TYPE=kubernetes\nSERVICE_RESOLVER_KUBE_NAMESPACE=orders", "properties")));
        grid.add(usageCard(
                "DNS SRV resolution", "Resolves services via DNS SRV records for non-Kubernetes environments.", null,
                "Check the SRV record from the client network.",
                fixedUsage("dig +short SRV _https._tcp.orders.example.com", "bash")));
        grid.add(usageCard(
                "Pluggable providers",
                "IServiceResolverProvider SPI for custom resolver backends (e.g. Consul, Eureka).",
                null,
                "Publish the resolver from its JPMS module.",
                fixedUsage("provides IServiceResolverProvider\n    with com.example.ConsulResolverProvider;", "jpms")));
        grid.add(usageCard(
                "Load balancing", "Built-in round-robin load balancing across healthy service instances.", null,
                "Reuse the resolving client across requests to distribute calls.",
                sourceUsage("client.request(new RequestOptions()\n    .setMethod(HttpMethod.GET)\n    .setServer(ServiceAddress.of(\"orders\"))\n    .setURI(\"/health\"));",
                        "client.request(RequestOptions()\n    .setMethod(HttpMethod.GET)\n    .setServer(ServiceAddress.of(\"orders\"))\n    .setURI(\"/health\"))")));
        grid.add(usageCard(
                "Environment-driven", "SERVICE_RESOLVER_TYPE, SERVICE_RESOLVER_KUBE_NAMESPACE, SERVICE_RESOLVER_SRV_HOST env vars.", null,
                "Select automatic discovery and supply the namespace.",
                fixedUsage("SERVICE_RESOLVER_TYPE=auto\nSERVICE_RESOLVER_KUBE_NAMESPACE=payments", "properties")));
        grid.add(usageCard(
                "Guice lifecycle", "Automatic startup/shutdown via IGuicePostStartup / IGuicePreDestroy.", null,
                "Add the module before starting the context to include its lifecycle hooks.",
                dependencyUsage("com.guicedee", "service-discovery")));
        content.add(grid);

        content.add(sourceExample("Using the service resolver with HttpClient", """
                        HttpClient client = vertx.httpClientBuilder()
                                .withAddressResolver(resolver)
                                .build();

                        ServiceAddress serviceAddress = ServiceAddress.of("my-service");
                        client.request(new RequestOptions()
                                .setMethod(HttpMethod.GET)
                                .setURI("/api/data")
                                .setServer(serviceAddress));""", """
                        val client = vertx.httpClientBuilder()
                                .withAddressResolver(resolver)
                                .build()

                        val serviceAddress = ServiceAddress.of("my-service")
                        client.request(RequestOptions()
                                .setMethod(HttpMethod.GET)
                                .setURI("/api/data")
                                .setServer(serviceAddress))"""));

        content.add(headingText("h3", "m", "Resolve a REST client by service name"));
        content.add(bodyText(
                "For a typed Guiced REST client, add com.guicedee:rest-client and com.guicedee:service-registry. Register the service URL, then refer to its name from @Endpoint. This registry lookup is separate from the Vert.x address resolver shown above.",
                "m"));
        content.add(codeBlockWithTitle("Register the service · package-info.java", """
                        @RegisteredService(name = "inventory-api",
                                url = "http://inventory.default.svc.cluster.local/api/data")
                        package com.example.app;

                        import com.guicedee.service.registry.RegisteredService;"""));
        content.add(sourceExample("Call it with RestClient", """
                        @Endpoint(url = "registry:inventory-api", method = "GET")
                        @Named("inventory")
                        private RestClient<Void, InventoryResponse> inventory;

                        public Uni<InventoryResponse> fetchInventory() {
                            return inventory.send();
                        }""", """
                        @Endpoint(url = "registry:inventory-api", method = "GET")
                        @Named("inventory")
                        lateinit var inventory: RestClient<Void, InventoryResponse>

                        fun fetchInventory(): Uni<InventoryResponse> {
                            return inventory.send()
                        }"""));
        content.add(bodyText(
                "The REST client resolves the named URL through the registry. Return or compose the Uni to execute the request. A bare registered name can also be used; full URLs pass through unchanged.",
                "s"));

        return guideStep("service-discovery", "find-client-side-service-resolution",
                "Resolve services by name",
                "com.guicedee:service-discovery — Vert.x Service Resolver with Kubernetes and DNS SRV backends, pluggable providers, and round-robin load balancing.",
                content);
    }

    private WaStack<?> buildRuntimeAutoconfigureCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard(
                "Azure Container Apps",
                "Detects CONTAINER_APP_NAME, CONTAINER_APP_REVISION, ACA regions, and internal DNS.",
                null,
                "Inspect the runtime markers on Azure Container Apps. These sample values illustrate what the detector sees.",
                fixedUsage("CONTAINER_APP_NAME=orders\nCONTAINER_APP_REVISION=orders--v2", "properties")));
        grid.add(usageCard(
                "AWS ECS / Fargate / Lambda",
                "Detects ECS_CONTAINER_METADATA_URI, AWS_REGION, task ARN, and VPC networking.",
                null,
                "Inspect the runtime markers on Amazon ECS. These sample values illustrate what the detector sees.",
                fixedUsage("ECS_CONTAINER_METADATA_URI=http://metadata.example.com/v3/task\nAWS_REGION=eu-west-1", "properties")));
        grid.add(usageCard(
                "GCP Cloud Run", "Detects K_SERVICE, K_REVISION, CLOUD_RUN_REGION, and Cloud Run URLs.", null,
                "Inspect the runtime markers on Cloud Run. These sample values illustrate what the detector sees.",
                fixedUsage("K_SERVICE=orders\nK_REVISION=orders-00002\nCLOUD_RUN_REGION=europe-west1", "properties")));
        grid.add(usageCard(
                "DigitalOcean App Platform", "Detects DIGITALOCEAN_APP_NAME, APP_URL, and DO region codes.", null,
                "Inspect the runtime markers on DigitalOcean. These sample values illustrate what the detector sees.",
                fixedUsage("DIGITALOCEAN_APP_NAME=orders\nAPP_URL=https://orders.example.com", "properties")));
        grid.add(usageCard(
                "Kubernetes (generic)",
                "Detects KUBERNETES_SERVICE_HOST, POD_NAME, namespace, and cluster DNS.",
                null,
                "Inspect the runtime markers on Kubernetes. These sample values illustrate what the detector sees.",
                fixedUsage("KUBERNETES_SERVICE_HOST=10.0.0.1\nPOD_NAME=orders-7cb4\nKUBERNETES_NAMESPACE=shop", "properties")));
        grid.add(usageCard(
                "ICloudRuntimeProvider SPI",
                "Plug in custom cloud providers — implement and register via ServiceLoader.",
                null,
                "Register a detector for your hosting platform.",
                fixedUsage("provides ICloudRuntimeProvider\n    with com.example.HostingPlatformProvider;", "jpms")));
        grid.add(usageCard(
                "Zero-config pairing",
                "Pairs with service-discovery 'auto' resolver type. When runtime is detected, the correct resolver is chosen automatically.",
                null,
                "Let service discovery select the backend for the detected platform.",
                fixedUsage("SERVICE_RESOLVER_TYPE=auto", "properties")));
        grid.add(usageCard(
                "Environment defaults",
                "Infers service name, port, hostname, region, and fills missing Guiced config automatically.",
                null,
                "Read the detected name and region from CloudRuntimeInfo.",
                sourceUsage("String name = runtimeInfo.getServiceName();\nString region = runtimeInfo.getRegion();",
                        "val name = runtimeInfo.serviceName\nval region = runtimeInfo.region")));
        content.add(grid);

        content.add(sourceExample("Auto-detected runtime info", """
                        @Inject private CloudRuntimeInfo runtimeInfo;

                        runtimeInfo.getPlatform();    // AZURE_CONTAINER_APPS, AWS_ECS, GCP_CLOUD_RUN, ...
                        runtimeInfo.getServiceName(); // from CONTAINER_APP_NAME, K_SERVICE, etc.
                        runtimeInfo.getRegion();      // from cloud-specific env vars
                        runtimeInfo.getHostname();    // pod/container hostname""", """
                        @Inject lateinit var runtimeInfo: CloudRuntimeInfo

                        runtimeInfo.getPlatform()    // AZURE_CONTAINER_APPS, AWS_ECS, GCP_CLOUD_RUN, ...
                        runtimeInfo.getServiceName() // from CONTAINER_APP_NAME, K_SERVICE, etc.
                        runtimeInfo.getRegion()      // from cloud-specific env vars
                        runtimeInfo.getHostname()    // pod/container hostname"""));

        return guideStep("runtime-autoconfigure", "find-cloud-aware-from-the-first-request",
                "Detect the cloud runtime",
                "com.guicedee:runtime-autoconfigure — zero-config cloud platform detection SPI with providers for Azure, AWS, GCP, DigitalOcean, and Kubernetes.",
                content);
    }

    private WaStack<?> buildRedisCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard(
                "All 4 modes",
                "Standalone, Sentinel, Cluster, and Replication — configured via a single RedisConnectionInfo or @RedisOptions annotation.",
                null,
                "Supply multiple seed addresses for cluster mode.",
                fixedUsage("@RedisOptions(mode = RedisOptions.Mode.CLUSTER,\n    endpoints = {\"redis://cache-a:6379\", \"redis://cache-b:6379\"})\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "@RedisOptions annotation",
                "Zero-code annotation-driven config with ${ENV_VAR:default} placeholder support on any class or package-info.",
                null,
                "Configure a local development fallback for the cache address.",
                fixedUsage("@RedisOptions(name = \"cache\",\n    connectionString = \"${REDIS_URL:redis://localhost:6379/0}\")\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "Connection pooling", "Built-in pool with configurable maxPoolSize and maxWaitingHandlers.", null,
                "Bound both active connections and waiting requests.",
                fixedUsage("@RedisOptions(maxPoolSize = 8, maxWaitingHandlers = 32)\npackage com.example.orders;", "package")));
        grid.add(usageCard("TLS support", "SSL/TLS with PEM certificates and hostname verification.", null,
                "Supply the trusted certificate and the server name.",
                fixedUsage("@RedisOptions(tlsEnabled = true,\n    tlsCertPath = \"/run/secrets/redis.pem\", tlsVerifyHost = \"cache.example.com\")\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "RESP2 & RESP3", "Choose your protocol version or let the client auto-negotiate RESP3.", null,
                "Pin RESP2 for a legacy server. Use AUTO for negotiation.",
                fixedUsage("@RedisOptions(protocol = RedisOptions.Protocol.RESP2)\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "Pub/Sub", "Subscribe to channels, publish messages — full Redis messaging support.", null,
                "Subscribe in one shell and publish from another.",
                fixedUsage("redis-cli SUBSCRIBE orders\n# Second terminal\nredis-cli PUBLISH orders created", "bash")));
        grid.add(usageCard(
                "Environment-driven",
                "${REDIS_URL}, REDIS_PASSWORD, REDIS_MODE, REDIS_MAX_POOL_SIZE env vars with override hierarchy.",
                null,
                "Configure the cache before starting the service.",
                fixedUsage("REDIS_CONNECTION_STRING=redis://cache:6379/0\nREDIS_MAX_POOL_SIZE=12", "properties")));
        grid.add(usageCard(
                "@Named binding",
                "Inject Redis and RedisAPI with @Named qualifier for multi-connection setups.",
                null,
                "Inject the client registered under the cache connection name.",
                sourceUsage("@Inject @Named(\"cache\")\nprivate RedisAPI cache;",
                        "@Inject @Named(\"cache\")\nlateinit var cache: RedisAPI")));
        content.add(grid);

        content.add(codeBlockWithTitle("Annotation-based Redis (zero code)", """
                        @RedisOptions(
                                name = "cache",
                                connectionString = "${REDIS_URL:redis://localhost:6379/0}",
                                maxPoolSize = 8
                        )
                        package com.example.app;"""));

        content.add(sourceExample("Programmatic Redis module", """
                        public class CacheRedis extends RedisModule<CacheRedis> {

                            @Override
                            protected RedisConnectionInfo getRedisConnectionInfo() {
                                return new RedisConnectionInfo()
                                        .setName("cache")
                                        .setConnectionString("redis://localhost:6379/0")
                                        .setMaxPoolSize(8)
                                        .setDefaultConnection(true);
                            }
                        }""", """
                        class CacheRedis : RedisModule<CacheRedis>() {

                            override fun getRedisConnectionInfo(): RedisConnectionInfo {
                                return RedisConnectionInfo()
                                        .setName("cache")
                                        .setConnectionString("redis://localhost:6379/0")
                                        .setMaxPoolSize(8)
                                        .setDefaultConnection(true)
                            }
                        }"""));

        content.add(codeBlockWithTitle("Sentinel HA configuration", """
                        @RedisOptions(
                                name = "ha-redis",
                                mode = RedisOptions.Mode.SENTINEL,
                                connectionString = "redis://sentinel1:5000",
                                endpoints = {"redis://sentinel2:5000", "redis://sentinel3:5000"},
                                masterName = "${REDIS_MASTER:mymaster}"
                        )"""));

        content.add(sourceExample("Inject and use", """
                        @Inject RedisAPI redis;

                        redis.set(List.of("key", "value"))
                                .onSuccess(r -> log.info("stored"));

                        redis.get("key")
                                .onSuccess(v -> log.info("value = {}", v));""", """
                        @Inject lateinit var redis: RedisAPI

                        redis.set(listOf("key", "value"))
                                .onSuccess { log.info("stored") }

                        redis.get("key")
                                .onSuccess { v -> log.info("value = {}", v) }"""));

        return guideStep("redis", "find-high-performance-key-value-store",
                "Connect to Redis",
                "com.guicedee:vertx + io.vertx:vertx-redis-client — Vert.x 5 Redis client with annotation-driven config, pooling, clustering, TLS, pub/sub, and full environment variable support.",
                content);
    }

    private WaStack<?> buildRestCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(sourceExample("Full-featured REST resource", """
                        @Path("/api/orders")
                        @Produces(MediaType.APPLICATION_JSON)
                        public class OrderResource {

                            @Inject private OrderService orders;

                            @GET
                            public List<Order> list(
                                    @QueryParam("status") String status,
                                    @QueryParam("limit") @DefaultValue("50") int limit) {
                                return orders.find(status, limit);
                            }

                            @GET @Path("/{id}")
                            public Order get(@PathParam("id") Long id) {
                                return orders.findById(id);
                            }

                            @POST @Consumes(MediaType.APPLICATION_JSON)
                            public Order create(Order order) {
                                return orders.save(order);
                            }

                            @PUT @Path("/{id}")
                            @Consumes(MediaType.APPLICATION_JSON)
                            public Order update(@PathParam("id") Long id,
                                                Order order) {
                                return orders.update(id, order);
                            }

                            @DELETE @Path("/{id}")
                            public void delete(@PathParam("id") Long id) {
                                orders.delete(id);
                            }
                        }""", """
                        @Path("/api/orders")
                        @Produces(MediaType.APPLICATION_JSON)
                        class OrderResource {

                            @Inject lateinit var orders: OrderService

                            @GET
                            fun list(
                                    @QueryParam("status") status: String?,
                                    @QueryParam("limit") @DefaultValue("50") limit: Int): List<Order> {
                                return orders.find(status, limit)
                            }

                            @GET @Path("/{id}")
                            fun get(@PathParam("id") id: Long): Order {
                                return orders.findById(id)
                            }

                            @POST @Consumes(MediaType.APPLICATION_JSON)
                            fun create(order: Order): Order {
                                return orders.save(order)
                            }

                            @PUT @Path("/{id}")
                            @Consumes(MediaType.APPLICATION_JSON)
                            fun update(@PathParam("id") id: Long,
                                                order: Order): Order {
                                return orders.update(id, order)
                            }

                            @DELETE @Path("/{id}")
                            fun delete(@PathParam("id") id: Long) {
                                orders.delete(id)
                            }
                        }"""));

        var note = bodyText(
                "All HTTP methods, path parameters, query parameters, header parameters, "
                        + "cookie parameters, form parameters, matrix parameters, and bean parameters are supported. "
                        + "Jackson serialization is automatic.",
                "s");
        note.setWaColorText("quiet");
        content.add(note);

        return guideStep("rest-jax-rs", "find-standard-annotations-zero-registration",
                "Expose a REST resource",
                "com.guicedee:rest — Jakarta REST adapter for Vert.x 5.",
                content);
    }

    private WaStack<?> buildRestClientCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(usageCard(
                "@Endpoint annotation",
                "Declare URL, HTTP method, protocol, security, and timeouts on a RestClient field. "
                        + "One annotation defines everything the client needs.",
                null,
                "Declare the request template on the client field.",
                sourceUsage("@Endpoint(url = \"https://api.example.com/users/{id}\", method = \"GET\")\nprivate RestClient<Void, UserResponse> users;",
                        "@Endpoint(url = \"https://api.example.com/users/{id}\", method = \"GET\")\nlateinit var users: RestClient<Void, UserResponse>")));

        grid.add(usageCard(
                "Typed RestClient<S,R>",
                "Fully generic — Jackson (de)serialization preserves nested generics. "
                        + "send() returns Uni<R>, publish() returns Uni<Void>.",
                null,
                "Preserve the element type when decoding a list response.",
                sourceUsage("@Endpoint(url = \"https://api.example.com/users\", method = \"GET\")\nprivate RestClient<Void, List<UserResponse>> users;",
                        "@Endpoint(url = \"https://api.example.com/users\", method = \"GET\")\nlateinit var users: RestClient<Void, List<UserResponse>>")));

        grid.add(usageCard(
                "Path parameters",
                "{paramName} placeholders with fluent .pathParam() builder. "
                        + "URL-encoded per RFC 3986. Unresolved placeholders throw at call time.",
                null,
                "Supply the path segment before sending the request.",
                sourceUsage("Uni<UserResponse> user = userClient.pathParam(\"userId\", \"123\").send();",
                        "val user = userClient.pathParam(\"userId\", \"123\").send()")));

        grid.add(usageCard(
                "Multiple auth strategies",
                "Bearer, JWT, Basic, ApiKey — all via @EndpointSecurity. "
                        + "Credentials support ${ENV_VAR} placeholders.",
                null,
                "Supply the token at runtime and keep its placeholder in the declaration.",
                sourceUsage("@Endpoint(url = \"https://api.example.com/me\",\n    security = @EndpointSecurity(value = SecurityType.Bearer, token = \"${API_TOKEN}\"))\nRestClient<Void, UserResponse> me;",
                        "@Endpoint(url = \"https://api.example.com/me\", security = EndpointSecurity(value = SecurityType.Bearer, token = \"\\${API_TOKEN}\"))\nlateinit var me: RestClient<Void, UserResponse>")));

        grid.add(usageCard(
                "Package-level @Endpoint",
                "Declare shared base URL and options on package-info.java. "
                        + "Field-level URLs starting with / append to the base.",
                null,
                "Set the base URL once for clients in this package.",
                fixedUsage("@Endpoint(url = \"https://api.example.com\")\npackage com.example.orders;", "package")));

        grid.add(usageCard(
                "RestClientConfigurator SPI",
                "Hook into WebClient construction for custom SSL, proxy, or " + "Vert.x WebClientOptions.",
                null,
                "Make the client customizer discoverable from the application module.",
                fixedUsage("provides RestClientConfigurator\n    with com.example.ApiClientOptions;", "jpms")));

        content.add(grid);

        content.add(sourceExample("REST Client — outbound calls with annotation-driven config", """
                        @Endpoint(url = "https://api.example.com/users/{userId}",
                                  method = "GET",
                                  security = @EndpointSecurity(
                                      value = SecurityType.Bearer,
                                      token = "${API_TOKEN}"),
                                  options = @EndpointOptions(
                                      connectTimeout = 5000, readTimeout = 10000))
                        @Named("get-user")
                        private RestClient<Void, UserResponse> userClient;

                        // Call with path parameters:
                        Uni<UserResponse> user = userClient
                            .pathParam("userId", "123")
                            .send();""", """
                        @Endpoint(url = "https://api.example.com/users/{userId}",
                                  method = "GET",
                                  security = EndpointSecurity(
                                      value = SecurityType.Bearer,
                                      token = "\\${API_TOKEN}"),
                                  options = EndpointOptions(
                                      connectTimeout = 5000, readTimeout = 10000))
                        @Named("get-user")
                        lateinit var userClient: RestClient<Void, UserResponse>

                        // Call with path parameters:
                        val user = userClient
                            .pathParam("userId", "123")
                            .send()"""));

        return guideStep("rest-client", "find-typed-reactive-annotation-driven",
                "Call a REST API",
                "com.guicedee:rest-client — outbound HTTP calls with @Endpoint, @EndpointSecurity, and Uni<R>.",
                content);
    }

    private WaStack<?> buildSecurityCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(usageCard(
                "@AuthOptions",
                "Core annotation for ChainAuth (ANY/ALL), KeyStore, PEM keys, PRNG, and leeway. "
                        + "The foundation that all auth providers chain into.",
                null,
                "Select the authentication chain mode for this package.",
                fixedUsage("@AuthOptions(chainMode = AuthOptions.ChainMode.ANY)\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "@OAuth2Options / OIDC",
                "OAuth2 and OpenID Connect support with well-known providers (Google, Keycloak, Azure AD, GitHub, Okta, etc.). "
                        + "Authorization Code, Password, Client Credentials, and JWT flows.",
                null,
                "Supply client credentials through the deployment environment.",
                fixedUsage("@OAuth2Options(flow = OAuth2Flow.AUTH_CODE,\n    clientId = \"${OAUTH2_CLIENT_ID}\", clientSecret = \"${OAUTH2_CLIENT_SECRET}\",\n    wellKnownProvider = WellKnownProvider.KEYCLOAK,\n    site = \"https://identity.example.com/realms/orders\")\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "@JwtAuthOptions / Multi-JWT",
                "JWT authentication with KeyStore, PEM, or JWK keys. HS256/RS256/ES256. "
                        + "Token generation, validation, issuer/audience checks. Supports multiple JWT configurations "
                        + "simultaneously via named providers or path-based selection.",
                null,
                "Set the expected issuer and audience alongside your verification keys.",
                fixedUsage("@JwtAuthOptions(algorithm = \"RS256\",\n    issuer = \"https://identity.example.com\", audience = {\"orders\"},\n    keystorePath = \"keys.jceks\", keystorePassword = \"${JWT_KEYSTORE_PASSWORD}\")\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "@OtpAuthOptions",
                "One-Time Passwords — TOTP (Google Authenticator) and HOTP (counter-based). "
                        + "IOtpAuthenticatorService SPI for storage callbacks. QR code URI generation.",
                null,
                "Use six digits with a 30-second step and cap attempts.",
                fixedUsage("@OtpAuthOptions(passwordLength = 6, period = 30, authAttemptsLimit = 3)\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "IGuicedAuthenticationProvider SPI",
                "Register custom authentication providers via ServiceLoader. "
                        + "JWT, OAuth2, Basic, UsernamePassword — implement and register in module-info.java.",
                null,
                "Register the provider that authenticates incoming credentials.",
                fixedUsage("provides IGuicedAuthenticationProvider\n    with com.example.OrdersAuthentication;", "jpms")));
        content.add(grid);


        content.add(codeBlockWithTitle("JWT authentication on package-info.java", """
                        @JwtAuthOptions(
                            keystorePath = "keystore.jceks",
                            keystoreType = "jceks",
                            keystorePassword = "${JWT_KEYSTORE_PASSWORD}",
                            algorithm = "RS256",
                            issuer = "my-corp.com",
                            audience = {"my-service"},
                            permissionsClaimKey = "realm_access/roles",
                            authorizationType = JwtAuthorizationType.JWT
                        )
                        package com.example.auth;"""));

        content.add(codeBlockWithTitle("OAuth2 with OIDC Discovery", """
                        @OAuth2Options(
                            flow = OAuth2Flow.AUTH_CODE,
                            clientId = "${OAUTH2_CLIENT_ID}",
                            clientSecret = "${OAUTH2_CLIENT_SECRET}",
                            wellKnownProvider = WellKnownProvider.KEYCLOAK,
                            site = "https://identity.example.com/realms/my-app"
                        )
                        package com.example.auth;"""));

        content.add(sourceExample("TOTP (Google Authenticator) setup", """
                        @OtpAuthOptions(type = OtpType.TOTP, passwordLength = 6, period = 30)
                        package com.example.auth;

                        // Implement IOtpAuthenticatorService for storage:
                        // provides IOtpAuthenticatorService with MyOtpService;

                        @Inject private TotpAuth totpAuth;
                        OtpKey key = OtpKeyGenerator.create().generate();
                        String qrUri = totpAuth.generateUri(key, "MyApp", "user@eg.com");""", """
                        // Keep the package annotations in src/main/java/package-info.java
                        // @OtpAuthOptions(type = OtpType.TOTP, passwordLength = 6, period = 30)
                        // package com.example.auth;

                        // Implement IOtpAuthenticatorService for storage:
                        // provides IOtpAuthenticatorService with MyOtpService

                        @Inject lateinit var totpAuth: TotpAuth
                        val key = OtpKeyGenerator.create().generate()
                        val qrUri = totpAuth.generateUri(key, "MyApp", "user@eg.com")"""));

        return guideStep("security-authentication", "find-8-auth-providers-all-annotation-driven",
                "Authenticate requests",
                "Configure the authentication chain and choose how requests present their credentials.",
                content);
    }

    private WaStack<?> buildProviders() {
        var content = new WaStack<>();
        var grid = grid(2);
        grid.add(usageCard(
                "@PropertyFileAuthOptions",
                "Apache Shiro-format properties file with users, passwords, roles, and permissions. "
                        + "Both authentication and authorization from a single file.",
                null,
                "Mount the user and role file at the configured path.",
                fixedUsage("@PropertyFileAuthOptions(path = \"/run/secrets/users.properties\")\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "@LdapAuthOptions",
                "LDAP authentication with configurable query template (uid={0},ou=users,dc=...), "
                        + "authentication mechanism, and referral behavior.",
                null,
                "Replace the directory base with the unit containing your users.",
                fixedUsage("@LdapAuthOptions(url = \"ldaps://directory.example.com\",\n    authenticationQuery = \"uid={0},ou=users,dc=example,dc=com\")\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "@HtpasswdAuthOptions",
                "Apache htpasswd file authentication. Plain text and hashed passwords. "
                        + "File loaded once at startup — authentication only, no authorization.",
                null,
                "Mount the password file read-only and leave plaintext authentication disabled.",
                fixedUsage("@HtpasswdAuthOptions(path = \"/run/secrets/.htpasswd\", plainTextEnabled = false)\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "@HtdigestAuthOptions",
                "Apache htdigest file for HTTP Digest authentication. "
                        + "File loaded once at startup — authentication only.",
                null,
                "Select the digest credentials file used by this realm.",
                fixedUsage("@HtdigestAuthOptions(path = \"/run/secrets/.htdigest\")\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "Nimbus OAuth2/OIDC & DPoP",
                "BOM-managed oauth2-oidc-sdk service with an explicit JPMS descriptor and bundled JSON dependencies. "
                        + "Use Nimbus JOSE/JWT and DPoP APIs in jlink images; configure request validation in your application.",
                null,
                "With the BOM imported, add the SDK to the application validating OAuth2 proofs.",
                dependencyUsage("com.guicedee.services", "oauth2-oidc-sdk")));
        grid.add(usageCard(
                "Keycloak provider API for JPMS",
                "BOM-managed keycloak-api service for compiling modular Keycloak extensions. It combines the provider-facing "
                        + "Keycloak API packages in org.keycloak.api and relocates binary Jackson usage to Jackson 3.",
                null,
                "Compile against the host API and deploy only your provider JAR.",
                dependencyUsage("com.guicedee.services", "keycloak-api")));
        content.add(grid);

        content.add(exampleDisclosure("Nimbus for modular OAuth2/OIDC and DPoP applications", dependencyUsage("com.guicedee.services", "oauth2-oidc-sdk")));
        content.add(moduleExample("module-info.java", """
                        module my.app {
                            requires oauth2.oidc.sdk;
                            requires com.nimbusds.jose.jwt;
                        }"""));
        content.add(bodyText(
                "The service bundles Nimbus OAuth2/OIDC 11.38.2, content-type 2.3, lang-tag 1.7, "
                        + "JSON Smart and Accessors Smart 2.6.0. Nimbus JOSE/JWT 10.10 and ASM remain separate named modules. "
                        + "Replace the original OAuth2/OIDC dependency and exclude duplicate bundled libraries from other dependency paths.",
                "m"));
        content.add(bodyText(
                "DPoP request validation combines access-token signature, issuer, audience and expiry checks "
                        + "with proof signature, HTTP method/URI, token hash and cnf.jkt key binding checks. Enforce single-use proof IDs "
                        + "with a replay store shared by all instances, and reject requests when trust configuration or replay storage is unavailable. "
                        + "OAuth2 discovery and Jakarta role annotations do not install this request-proof boundary; "
                        + "authenticate the request before applying role authorization.",
                "m"));
        content.add(bodyText(
                "This service covers core OAuth2/OIDC and JDK-backed DPoP cryptography. "
                        + "Optional upstream SAML, servlet and additional crypto-provider integrations require separate dependency "
                        + "and module-read configuration; they are not enabled by adding the service.",
                "m"));

        content.add(exampleDisclosure("Compile a modular Keycloak provider against Jackson 3", dependencyUsage("com.guicedee.services", "keycloak-api")));
        content.add(moduleExample("module-info.java", """
                        module my.keycloak.provider {
                            requires static org.keycloak.api;
                        }"""));
        content.add(bodyText(
                "keycloak-api is built from Keycloak 26.8.2 and is a compile-only boundary. "
                        + "Do not copy the Guiced bundle into a Keycloak server; deploy only your provider JAR and let the server supply "
                        + "its own Keycloak runtime classes.",
                "m"));

        return guideStep("security-providers", "find-identity-providers", "Connect an identity provider",
                "Choose a user store or add the modular client libraries for an external identity service.", content);
    }

    private WaStack<?> buildAuthorization() {
        var content = new WaStack<>();
        var grid = grid(2);
        grid.add(usageCard(
                "@AbacOptions",
                "Attribute-Based Access Control with JSON policies. Match user attributes (eq, ne, has) "
                        + "and grant permissions. Custom Function<User, Boolean> matchers via IAbacPolicyProvider SPI.",
                null,
                "Load policies from application resources and test allowed and denied requests.",
                fixedUsage("@AbacOptions(policyFiles = {\"policies/orders.json\"})\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "IGuicedAuthorizationProvider SPI",
                "Register authorization providers via ServiceLoader. "
                        + "Role-based, permission-based, wildcard, and logical combinations (And/Or/Not).",
                null,
                "Expose the policy provider for authenticated users.",
                fixedUsage("provides IGuicedAuthorizationProvider\n    with com.example.OrderPermissions;", "jpms")));
        grid.add(usageCard(
                "@RolesAllowed / @PermitAll / @DenyAll",
                "Standard Jakarta annotations at class or method level. "
                        + "SecurityHandler checks roles against the authenticated Vert.x User.",
                null,
                "Restrict this method to the orders role.",
                sourceUsage("@RolesAllowed(\"orders\")\npublic Order getOrder() { return service.current(); }",
                        "@RolesAllowed(\"orders\")\nfun getOrder(): Order = service.current()")));
        content.add(grid);

        content.add(codeBlockWithTitle("ABAC policy-based authorization", """
                        @AbacOptions(
                            policyFiles = {"policies/admin.json", "policies/readonly.json"}
                        )
                        package com.example.auth;

                        // admin.json:
                        // {"name":"Admin DELETE","attributes":{"/principal/role":{"eq":"admin"}},
                        //  "authorizations":[{"type":"wildcard","permission":"admin:*"}]}"""));

        content.add(sourceExample("Jakarta security annotations on REST endpoints", """
                        @Path("/api/admin")
                        @RolesAllowed({"admin", "super-admin"})
                        public class AdminResource {

                            @GET @Path("/users")
                            public Uni<List<User>> listUsers() {
                                return userService.findAll();
                            }

                            @DELETE @Path("/users/{id}")
                            @RolesAllowed("super-admin")  // overrides class
                            public Uni<Void> deleteUser(@PathParam("id") String id) {
                                return userService.delete(id);
                            }

                            @GET @Path("/health")
                            @PermitAll  // no auth needed
                            public String health() { return "OK"; }
                        }""", """
                        @Path("/api/admin")
                        @RolesAllowed("admin", "super-admin")
                        class AdminResource {

                            @GET @Path("/users")
                            fun listUsers(): Uni<List<User>> {
                                return userService.findAll()
                            }

                            @DELETE @Path("/users/{id}")
                            @RolesAllowed("super-admin")  // overrides class
                            fun deleteUser(@PathParam("id") id: String): Uni<Void> {
                                return userService.delete(id)
                            }

                            @GET @Path("/health")
                            @PermitAll  // no auth needed
                            fun health(): String { return "OK" }
                        }"""));

        return guideStep("security-authorization", "find-authorize-requests", "Authorize requests",
                "Apply roles and attribute policies after the user has been authenticated.", content);
    }

    private WaStack<?> buildVerticleCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(usageCard(
                "@Verticle annotation",
                "Annotate a package to create an isolated verticle with its own worker pool, "
                        + "threading model, instance count, and HA settings.",
                null,
                "Put the payment resources in a dedicated worker pool.",
                fixedUsage("@Verticle(value = \"payments\", workerPoolSize = 16)\npackage com.example.orders;", "package")));

        grid.add(usageCard(
                "Per-verticle sub-routers",
                "VertxRouterConfigurators in @Verticle packages get their own Router, "
                        + "mounted as sub-routers on the main Router.",
                null,
                "In the verticle package, add the route in your router configurator.",
                sourceUsage("router.get(\"/ping\").handler(ctx -> ctx.response().end(\"pong\"));",
                        "router.get(\"/ping\").handler { ctx -> ctx.response().end(\"pong\") }")));

        grid.add(usageCard(
                "Capabilities enum",
                "Rest, RabbitMQ, Kafka, IBM MQ, Web, Telemetry, Persistence, Sockets, OpenAPI, Swagger, "
                        + "WebServices, Cerial (serial ports) — each maps to its module package.",
                null,
                "Enable REST and persistence for this group of resources.",
                fixedUsage("@Verticle(value = \"payments\",\n    capabilities = {Capabilities.Rest, Capabilities.Persistence})\npackage com.example.orders;", "package")));

        grid.add(usageCard(
                "Worker pool sizing",
                "workerPoolSize, maxWorkerExecuteTime, and maxWorkerExecuteTimeUnit "
                        + "per verticle. EVENT_LOOP vs WORKER threading model.",
                null,
                "Set both the pool size and maximum worker execution time.",
                fixedUsage("@Verticle(value = \"reports\", workerPoolSize = 4,\n    maxWorkerExecuteTime = 30, maxWorkerExecuteTimeUnit = TimeUnit.SECONDS)\npackage com.example.orders;", "package")));

        grid.add(usageCard(
                "VertxRouterConfigurator SPI",
                "Add routes and middleware. sortOrder() controls execution order — "
                        + "infrastructure first, application routes later.",
                null,
                "Register a configurator for the API sub-router.",
                fixedUsage("provides VertxRouterConfigurator\n    with com.example.payments.PaymentRoutes;", "jpms")));

        grid.add(usageCard(
                "3 server SPI hooks",
                "VertxHttpServerOptionsConfigurator (before creation), "
                        + "VertxHttpServerConfigurator (after creation), VertxRouterConfigurator (routes).",
                null,
                "Register the options hook that runs before HTTP server creation.",
                fixedUsage("provides VertxHttpServerOptionsConfigurator\n    with com.example.ServerOptions;", "jpms")));

        content.add(grid);

        content.add(codeBlockWithTitle("Isolating APIs with @Verticle", """
                        // package-info.java
                        @Verticle(value = "payments-pool",
                                  workerPoolSize = 16,
                                  maxWorkerExecuteTime = 30,
                                  maxWorkerExecuteTimeUnit = TimeUnit.SECONDS,
                                  capabilities = {Capabilities.Rest,
                                                  Capabilities.Persistence})
                        package com.example.payments;

                        // Any @Path resource in com.example.payments gets
                        // its own worker pool and sub-router — isolated
                        // from other API groups."""));

        return guideStep("verticles-deployment", "find-isolated-worker-pools-spi-driven-config",
                "Isolate traffic with verticles",
                "@Verticle packages with per-pool threading, 3 SPI hooks, and environment-driven server config.",
                content);
    }

    private WaStack<?> buildPersistenceCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard(
                "Hibernate Reactive 5.1 CR3 and ORM 8 CR2", "Fully async persistence with Mutiny.SessionFactory.", null,
                "Use the injected reactive session factory to load an entity by ID.",
                sourceUsage("Uni<Product> product = sf.withSession(s -> s.find(Product.class, id));",
                        "val product = sf.withSession { it.find(Product::class.java, id) }")));
        grid.add(usageCard("Multi-database", "PostgreSQL, MySQL, SQL Server, Oracle, and DB2.", null,
                "Select the connection URL for the configured persistence unit and install the matching driver.",
                fixedUsage("DB_URL=jdbc:postgresql://localhost:5432/orders\n# Alternative for MySQL\n# DB_URL=jdbc:mysql://localhost:3306/orders", "properties")));
        grid.add(usageCard(
                "MongoDB",
                "Vert.x MongoClient with Guice injection via MongoModule. No JPA — native document API.",
                null,
                "Return a connection descriptor from the Mongo module.",
                sourceUsage("new MongoConnectionInfo()\n    .setConnectionString(\"mongodb://localhost:27017\");",
                        "MongoConnectionInfo()\n    .setConnectionString(\"mongodb://localhost:27017\")")));
        grid.add(usageCard(
                "Cassandra",
                "Vert.x CassandraClient with Guice injection via CassandraModule. CQL queries, streaming, and prepared statements.",
                null,
                "Add the local contact point to the Cassandra module.",
                sourceUsage("new CassandraConnectionInfo().addContactPoint(\"localhost\", 9042);",
                        "CassandraConnectionInfo().addContactPoint(\"localhost\", 9042)")));
        grid.add(usageCard("Env var resolution", "${DB_URL}, ${DB_USER}, ${DB_PASSWORD} in persistence.xml.", null,
                "Resolve the JDBC URL and user at startup. Inject DB_PASSWORD from the deployment secret store.",
                fixedUsage("DB_URL=jdbc:postgresql://db:5432/orders\nDB_USER=orders_service", "properties")));
        grid.add(usageCard("Multiple units", "Multiple DatabaseModule subclasses with @Named qualifiers.", null,
                "Register each database module separately to keep the persistence units independent.",
                fixedUsage("provides IGuiceModule with\n    com.example.orders.OrderDatabase,\n    com.example.billing.BillingDatabase;", "jpms")));
        grid.add(usageCard("Vert.x connection pool", "Pre-initialized shared pools on the event loop.", null,
                "Include the persistence integration before configuring the reactive SQL pool.",
                dependencyUsage("com.guicedee", "persistence")));
        grid.add(usageCard(
                "Lifecycle managed", "PersistService.start()/stop() integrated with lifecycle hooks.", null,
                "In a standalone application, close the context when processing has finished.",
                sourceUsage("IGuiceContext.instance().destroy();",
                        "IGuiceContext.instance().destroy()")));
        content.add(grid);

        content.add(sourceExample("Reactive query with Mutiny", """
                        @Inject
                        private Mutiny.SessionFactory sf;

                        public Uni<List<Product>> findByCategory(String cat) {
                            return sf.withSession(session ->
                                session.createQuery(
                                    "FROM Product WHERE category = :cat",
                                    Product.class)
                                .setParameter("cat", cat)
                                .getResultList());
                        }""", """
                        @Inject
                        lateinit var sf: Mutiny.SessionFactory

                        fun findByCategory(cat: String): Uni<List<Product>> {
                            return sf.withSession { session ->
                                session.createQuery(
                                    "FROM Product WHERE category = :cat",
                                    Product::class.java)
                                .setParameter("cat", cat)
                                .resultList }
                        }"""));

        content.add(sourceExample("MongoDB — document storage with MongoModule", """
                        // 1. Subclass MongoModule
                        public class MyMongoModule
                                extends MongoModule<MyMongoModule> {
                            @Override
                            protected MongoConnectionInfo getMongoConnectionInfo() {
                                return new MongoConnectionInfo()
                                    .setConnectionString("${MONGO_URL:mongodb://localhost:27017}")
                                    .setDatabaseName("${MONGO_DB:mydb}");
                            }
                        }

                        // 2. Register in module-info.java
                        provides IGuiceModule with MyMongoModule;

                        // 3. Inject and use
                        @Inject private MongoClient mongoClient;

                        mongoClient.save("books", new JsonObject()
                            .put("title", "The Hobbit")
                            .put("author", "J. R. R. Tolkien"))
                            .onComplete(res -> {
                                System.out.println("Saved: " + res.result());
                            });""", """
                        // 1. Subclass MongoModule
                        class MyMongoModule : MongoModule<MyMongoModule>() {
                            override fun getMongoConnectionInfo(): MongoConnectionInfo {
                                return MongoConnectionInfo()
                                    .setConnectionString("\\${MONGO_URL:mongodb://localhost:27017}")
                                    .setDatabaseName("\\${MONGO_DB:mydb}")
                            }
                        }

                        // 2. Register in module-info.java
                        // provides IGuiceModule with MyMongoModule;

                        // 3. Inject and use
                        @Inject lateinit var mongoClient: MongoClient

                        mongoClient.save("books", JsonObject()
                            .put("title", "The Hobbit")
                            .put("author", "J. R. R. Tolkien"))
                            .onComplete { res ->
                                System.out.println("Saved: " + res.result())
                            }"""));

        content.add(sourceExample("Cassandra — wide-column storage with CassandraModule", """
                        // 1. Subclass CassandraModule
                        public class MyCassandraModule
                                extends CassandraModule<MyCassandraModule> {
                            @Override
                            protected CassandraConnectionInfo getCassandraConnectionInfo() {
                                return new CassandraConnectionInfo()
                                    .addContactPoint("localhost", 9042)
                                    .setKeyspace("my_keyspace");
                            }
                        }

                        // 2. Register in module-info.java
                        provides IGuiceModule with MyCassandraModule;

                        // 3. Inject and use
                        @Inject private CassandraClient cassandraClient;

                        cassandraClient.executeWithFullFetch(
                            "SELECT * FROM users WHERE id = ?", id)
                            .onComplete(ar -> {
                                for (Row row : ar.result()) {
                                    System.out.println(row.getString("name"));
                                }
                            });""", """
                        // 1. Subclass CassandraModule
                        class MyCassandraModule : CassandraModule<MyCassandraModule>() {
                            override fun getCassandraConnectionInfo(): CassandraConnectionInfo {
                                return CassandraConnectionInfo()
                                    .addContactPoint("localhost", 9042)
                                    .setKeyspace("my_keyspace")
                            }
                        }

                        // 2. Register in module-info.java
                        // provides IGuiceModule with MyCassandraModule;

                        // 3. Inject and use
                        @Inject lateinit var cassandraClient: CassandraClient

                        cassandraClient.executeWithFullFetch(
                            "SELECT * FROM users WHERE id = ?", id)
                            .onComplete { ar ->
                                for (row in ar.result()) {
                                    System.out.println(row.getString("name"))
                                }
                            }"""));

        return guideStep("persistence", "find-reactive-sql-document-and-wide-column-databases",
                "Connect to a database",
                "com.guicedee:persistence — Hibernate Reactive on Vert.x SQL Client + MongoDB + Cassandra.",
                content);
    }

    private WaStack<?> buildWebSocketCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard("Call-scoped", "Each connection gets its own Guice @CallScope.", null,
                "Keep the current connection in call-scoped state.",
                sourceUsage("@CallScope\npublic class ChatState { public String room; }",
                        "@CallScope\nclass ChatState { var room: String? = null }")));
        grid.add(usageCard("Action routing", "JSON messages dispatched to receivers by action name.", null,
                "Return the action name from the message receiver to route incoming chat events.",
                sourceUsage("public Set<String> messageNames() { return Set.of(\"chat\"); }",
                        "override fun messageNames(): Set<String> = setOf(\"chat\")")));
        grid.add(usageCard(
                "Group broadcast",
                "Publish to named groups across nodes, once per local recipient. Empty groups release their consumers.",
                null,
                "Send to members of the lobby group from the injected WebSocket service.",
                sourceUsage("ws.broadcastMessage(\"chat:lobby\", text);",
                        "ws.broadcastMessage(\"chat:lobby\", text)")));
        grid.add(usageCard(
                "Bounded slow clients",
                "64 KiB write queues, outgoing UTF-8 payloads up to 1 MiB, and overload close status 1013 with a two-second physical transport deadline.",
                null,
                "Check the write queue inside the Vert.x socket handler before sending another frame.",
                sourceUsage("if (!socket.writeQueueFull()) {\n    socket.writeTextMessage(text);\n}",
                        "if (!socket.writeQueueFull()) {\n    socket.writeTextMessage(text)\n}")));
        grid.add(usageCard("Per-message compression", "RFC 7692 enabled by default.", null,
                "In browser developer tools, inspect the WebSocket upgrade response for the negotiated extension.",
                fixedUsage("Sec-WebSocket-Extensions: permessage-deflate", "properties")));
        grid.add(usageCard("SPI lifecycle hooks", "Intercept group add/remove/publish operations.", null,
                "Exercise the join and leave hooks with the same group name.",
                sourceUsage("ws.addToGroup(\"chat:lobby\");\nws.removeFromGroup(\"chat:lobby\");",
                        "ws.addToGroup(\"chat:lobby\")\nws.removeFromGroup(\"chat:lobby\")")));
        grid.add(usageCard("Reactive", "receiveMessage() returns Uni<Void> for non-blocking flow.", null,
                "Complete the receiver without blocking the event loop.",
                sourceUsage("return Uni.createFrom().voidItem();",
                        "return Uni.createFrom().voidItem()")));
        content.add(grid);

        return guideStep("websockets", "find-real-time-communication",
                "Handle WebSocket messages",
                "com.guicedee:websockets — RFC 6455 with action-based routing and group management.",
                content);
    }

    private WaStack<?> buildClusteringCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);
        content.add(bodyText(
                "Adding com.guicedee:hazelcast alone does not start a member or client. "
                        + "Enable the event-bus cluster explicitly with VERTX_CLUSTER_ENABLED=true or intentional server configuration. "
                        + "An explicit false overrides cluster activation; an intentionally requested embedded cache member can still run.",
                "m"));
        content.add(codeBlockWithTitle("package-info.java — explicit local TCP cluster", """
                        @com.guicedee.guicedhazelcast.HazelcastServerOptions(
                            clusterName = "orders-local", clustered = true, startLocal = false,
                            port = 5701, portAutoIncrement = false,
                            interfaces = "127.0.0.1", interfacesEnabled = true,
                            joinType = com.guicedee.guicedhazelcast.HazelcastServerOptions.JoinType.TCP,
                            tcpMembers = "127.0.0.1:5701,127.0.0.1:5702")
                        @com.guicedee.vertx.spi.EventBusOptions(
                            host = "127.0.0.1", port = 7801,
                            clusterPublicHost = "127.0.0.1", clusterPublicPort = 7801)
                        package com.example.orders.cluster;
                        """));
        content.add(codeBlockWithTitle("Separate processes — node A / node B", """
                        # Both processes: export these variables before starting the application.
                        # This example uses the annotation above; .env files are not auto-loaded.
                        VERTX_CLUSTER_ENABLED=true
                        HAZELCAST_CLIENT_ENABLED=false

                        # Node A                 # Node B
                        HAZELCAST_PORT=5701       # HAZELCAST_PORT=5702
                        HAZELCAST_PUBLIC_ADDRESS=127.0.0.1:5701
                        # Node B: HAZELCAST_PUBLIC_ADDRESS=127.0.0.1:5702
                        VERTX_EVENTBUS_PORT=7801  # VERTX_EVENTBUS_PORT=7802
                        VERTX_EVENTBUS_CLUSTER_PUBLIC_PORT=7801
                        # Node B: VERTX_EVENTBUS_CLUSTER_PUBLIC_PORT=7802
                        HTTP_PORT=8081           # HTTP_PORT=8082

                        # Single instance using the same annotation:
                        # VERTX_CLUSTER_ENABLED=false
                        # HAZELCAST_CLIENT_ENABLED=false
                        """, "properties"));
        content.add(bodyText(
                "Membership ports and event-bus ports are separate. Use reachable bind and advertised addresses "
                        + "when nodes run on different hosts; these loopback values are for local examples. Add com.guicedee:hazelcast "
                        + "and requires com.guicedee.guicedhazelcast. Keep one server annotation per assembled application. "
                        + "Cache-only applications use startLocal=true, clustered=false, and joinType=NONE.",
                "m"));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);
        grid.add(usageCard(
                "Lifecycle ownership",
                "Prepare Hazelcast before Vert.x without depending on a running event loop. Reuse one owned member; await Vert.x close before member shutdown. Failed joins and binds roll back startup.",
                null,
                "Start a cluster member with separate membership and event bus ports.",
                fixedUsage("VERTX_CLUSTER_ENABLED=true\nHAZELCAST_CLIENT_ENABLED=false\nHAZELCAST_PORT=5701\nVERTX_EVENTBUS_PORT=7801", "properties")));
        grid.add(usageCard(
                "Options composition",
                "VertxConfigurator.options customizes shared VertxOptions before builder hooks. Preserve metrics, bind/advertised endpoints and pool sizes together.",
                null,
                "Modify the supplied options object in the configurator to preserve earlier settings.",
                sourceUsage("options.setWorkerPoolSize(16);",
                        "options.setWorkerPoolSize(16)")));
        grid.add(usageCard(
                "Owned JCache",
                "Injected clients/members, caching providers and annotation cache resolvers reuse lifecycle-owned resources rather than starting another instance.",
                null,
                "Run a local member for cache access without joining a Vert.x cluster.",
                fixedUsage("@com.guicedee.guicedhazelcast.HazelcastServerOptions(\n    startLocal = true, clustered = false,\n    joinType = com.guicedee.guicedhazelcast.HazelcastServerOptions.JoinType.NONE)\npackage com.example.orders;", "package")));
        grid.add(usageCard(
                "Readiness",
                "Require VertXPreStartup.ready() plus the application's configured member quorum when clustered. Unclustered readiness needs no peers. Membership checks include failure-detection delay.",
                null,
                "Gate readiness on both startup and your configured member quorum.",
                sourceUsage("boolean ready = VertXPreStartup.ready() && members >= quorum;",
                        "val ready = VertXPreStartup.ready() && members >= quorum")));
        content.add(grid);

        content.add(codeBlockWithTitle("JWebMP Angular STOMP — command and broadcast paths", """
                        SEND /toBus/incoming
                          -> application policy -> socket-owner local consumer
                          -> private reply on that connection's registered subscription
                          -> /toStomp/<guid>.SessionStorage and .LocalStorage on that connection

                        Public group publish /toStomp/<group>
                          -> event-bus cluster -> intended subscribers on every node
                        """, "text"));
        content.add(bodyText(
                "Keep public group publish semantics. StompServerHandlerConfigurator composes subscribe, send, "
                        + "unsubscribe and close policies before protected ingress. Browser GUIDs are correlation, not user authority. "
                        + "Cross-node single-use tickets need atomic redemption and verified actor, server session, destination and expiry "
                        + "bindings; distribute only bounded lease metadata, while sockets remain local.",
                "m"));
        content.add(bodyText(
                "Reconnect restores ordinary listeners before the bounded command queue flushes. Secure tickets "
                        + "are never queued or replayed across sessions: obtain fresh capabilities, restore authorized subscriptions, "
                        + "and refresh an authoritative snapshot. Event-bus delivery is best effort, without durable replay or exactly-once effects.",
                "m"));
        content.add(bodyText(
                "The STOMP bridge bounds commands at 32 in flight per connection with a ten-second request timeout, "
                        + "bodies at 1 MiB, and ordinary subscriptions at 128. Its browser queue holds at most 256 commands and reports overflow. "
                        + "Raw and STOMP sockets clean up on close, end and errors; physical transport closure bounds peers that stop reading.",
                "m"));
        content.add(bodyText(
                "Validate single-instance regression and separate-JVM command ownership, fan-out, private channels, "
                        + "ticket races, owner loss, quorum recovery, and actual slow TCP peers. Regenerate Java-authored Angular and exercise "
                        + "two isolated browser contexts. Repeat against the packaged application and compare the exact tested framework JARs.",
                "m"));
        return guideStep("clustering-websocket-continuity", "find-scale-with-explicit-ownership",
                "Share events across cluster members",
                "Guiced Hazelcast lifecycle, JWebMP STOMP routing, bounded sockets and reconnect recovery.",
                content);
    }

    private WaStack<?> buildMessagingCapability() {
        var rabbitSection = new WaStack<>();

        rabbitSection.add(sourceExample("RabbitMQ — annotation-driven messaging", """
                        @RabbitConnectionOptions(
                            host = "localhost", port = 5672,
                            user = "guest", password = "guest"
                        )
                        public class OrderEvents {

                            @RabbitExchange("orders")
                            @RabbitQueue("order.created")
                            public void onOrderCreated(Order order) {
                                // Process the order event
                            }
                        }""", """
                        @RabbitConnectionOptions(
                            host = "localhost", port = 5672,
                            user = "guest", password = "guest"
                        )
                        class OrderEvents {

                            @RabbitExchange("orders")
                            @RabbitQueue("order.created")
                            fun onOrderCreated(order: Order) {
                                // Process the order event
                            }
                        }"""));

        var settings = headingText("h3", "m", "Configure the RabbitMQ connection and handlers");
        settings.setID("find-rabbitmq");
        settings.addAttribute("data-search-anchor", "find-rabbitmq");
        rabbitSection.add(settings);
        var rabbitFeatures = new WaGrid<>();
        rabbitFeatures.setMinColumnSize("14rem");
        rabbitFeatures.setGap(PageSize.Small);
        rabbitFeatures.add(usageCard(
                "Annotation-driven", "Connections, exchanges, queues, consumers all via annotations.", null,
                "Bind an order handler to the exchange and queue.",
                sourceUsage("@RabbitExchange(\"orders\")\n@RabbitQueue(\"order.created\")\npublic void created(Order order) { service.save(order); }",
                        "@RabbitExchange(\"orders\")\n@RabbitQueue(\"order.created\")\nfun created(order: Order) { service.save(order) }")));
        rabbitFeatures.add(usageCard("Auto-recovery", "Connection and channel recovery built in.", null,
                "Allow the client to recover a previously established connection.",
                sourceUsage("@RabbitConnectionOptions(automaticRecoveryEnabled = true)\npublic class Orders {}",
                        "@RabbitConnectionOptions(automaticRecoveryEnabled = true)\nclass Orders")));
        rabbitFeatures.add(usageCard("Vert.x native", "Uses Vert.x RabbitMQ client for non-blocking IO.", null,
                "Add the reactive messaging integration with the GuicedEE BOM imported.",
                dependencyUsage("com.guicedee", "rabbitmq")));
        rabbitFeatures.add(
                usageCard("Env overrides", "Override host, port, credentials via environment variables.", null,
                        "Supply the shared broker host and port at deployment time.",
                        fixedUsage("RABBITMQ_HOST=broker.example.com\nRABBITMQ_PORT=5672", "properties")));
        rabbitSection.add(rabbitFeatures);
        return guideStep("messaging", "find-event-driven-architecture-rabbitmq-kafka-and-ibm-mq",
                "Route messages with RabbitMQ",
                "Use `com.guicedee:rabbitmq` to bind an exchange and queue to an event handler.",
                rabbitSection);
    }

    private WaStack<?> buildKafka() {
        var kafkaSection = new WaStack<>();
        kafkaSection.setGap(PageSize.Medium);

        var kafkaIntro = bodyTextHtml(
                "Annotation-driven " + brandCode("Apache Kafka") + " integration built on the "
                        + brandCode("Vert.x Kafka Client") + ". "
                        + "Declare connections, topics, consumers, and publishers with annotations — everything is discovered at startup via ClassGraph, wired through Guice, and managed by Vert.x.",
                "m");
        kafkaIntro.setWaColorText("quiet");
        kafkaSection.add(kafkaIntro);

        kafkaSection.add(sourceExample("Kafka — define a connection, consumer, and publisher", """
                        // package-info.java — declare connection and topic
                        @KafkaConnectionOptions(
                            value = "my-connection",
                            bootstrapServers = "localhost:9092",
                            groupId = "my-group"
                        )
                        @KafkaTopicCreate(value = "order-events",
                            partitions = 3, replicationFactor = 1)
                        package com.example.messaging;

                        // Consumer
                        @KafkaTopicDefinition("order-events")
                        public class OrderConsumer
                                implements KafkaTopicConsumer<String, String> {
                            @Override
                            public void consume(KafkaConsumerRecord<String, String> record) {
                                System.out.println("Received: " + record.value());
                            }
                        }

                        // Publisher injection
                        @Inject @Named("order-events")
                        private KafkaTopicPublisher orderPublisher;""", """
                        // Keep the package annotations in src/main/java/package-info.java
                        // // package-info.java — declare connection and topic
                        // @KafkaConnectionOptions(
                        //     value = "my-connection",
                        //     bootstrapServers = "localhost:9092",
                        //     groupId = "my-group"
                        // )
                        // @KafkaTopicCreate(value = "order-events",
                        //     partitions = 3, replicationFactor = 1)
                        // package com.example.messaging;

                        // Consumer
                        @KafkaTopicDefinition("order-events")
                        class OrderConsumer : KafkaTopicConsumer<String, String> {
                            override fun consume(record: KafkaConsumerRecord<String, String>) {
                                System.out.println("Received: " + record.value())
                            }
                        }

                        // Publisher injection
                        @Inject @Named("order-events")
                        lateinit var orderPublisher: KafkaTopicPublisher"""));

        var kafkaFeatures = new WaGrid<>();
        kafkaFeatures.setMinColumnSize("14rem");
        kafkaFeatures.setGap(PageSize.Small);
        kafkaFeatures.add(usageCard(
                "Annotation-driven",
                "@KafkaConnectionOptions, @KafkaTopicDefinition, @KafkaTopicCreate — declare the entire topology.",
                null,
                "Declare the connection and consumer group in the messaging package.",
                fixedUsage("@KafkaConnectionOptions(value = \"orders\",\n    bootstrapServers = \"localhost:9092\", groupId = \"orders-api\")\npackage com.example.orders;", "package")));
        kafkaFeatures.add(usageCard(
                "Auto-discovery",
                "KafkaPreStartup scans the classpath via ClassGraph to find all annotated declarations.",
                null,
                "Annotate the consumer class so startup discovery can associate it with this topic.",
                sourceUsage("@KafkaTopicDefinition(\"order-events\")\npublic class Orders extends BaseOrderConsumer {}",
                        "@KafkaTopicDefinition(\"order-events\")\nclass Orders : BaseOrderConsumer()")));
        kafkaFeatures.add(usageCard(
                "Guice-managed",
                "Consumers bound as singletons. KafkaTopicPublisher instances injectable by @Named(\"topic-name\").",
                null,
                "Use the topic name as the publisher qualifier.",
                sourceUsage("@Inject @Named(\"order-events\")\nprivate KafkaTopicPublisher publisher;",
                        "@Inject @Named(\"order-events\")\nlateinit var publisher: KafkaTopicPublisher")));
        kafkaFeatures.add(usageCard(
                "Admin client",
                "Topics created at startup via KafkaAdminClient using @KafkaTopicCreate (repeatable).",
                null,
                "Create a three-partition topic for a single-broker development cluster.",
                fixedUsage("@KafkaTopicCreate(value = \"order-events\", partitions = 3, replicationFactor = 1)\npackage com.example.orders;", "package")));
        kafkaFeatures.add(usageCard(
                "Worker threads",
                "@KafkaTopicOptions(worker = true) offloads message processing to the Vert.x worker pool.",
                null,
                "Offload blocking work in the topic consumer.",
                sourceUsage("@KafkaTopicOptions(worker = true)\n@KafkaTopicDefinition(\"reports\")\npublic class Reports extends ReportConsumer {}",
                        "@KafkaTopicOptions(worker = true)\n@KafkaTopicDefinition(\"reports\")\nclass Reports : ReportConsumer()")));
        kafkaFeatures.add(usageCard(
                "Call-scoped handling",
                "Each message is processed within a Guiced CallScoper transaction boundary.",
                null,
                "Inject per-message state into the consumer through a provider.",
                sourceUsage("@Inject\nprivate Provider<RequestState> state;",
                        "@Inject\nlateinit var state: Provider<RequestState>")));
        kafkaFeatures.add(usageCard(
                "Env overrides",
                "KAFKA_{NAME}_{PROPERTY} for name-specific, KAFKA_{PROPERTY} for global fallback.",
                null,
                "Override the broker list for the orders connection.",
                fixedUsage("KAFKA_ORDERS_BOOTSTRAP_SERVERS=broker:9092", "properties")));
        kafkaFeatures.add(usageCard(
                "Graceful shutdown",
                "All consumers, producers, and admin clients are closed on application shutdown.",
                null,
                "Let the context run registered shutdown hooks for all broker clients.",
                sourceUsage("IGuiceContext.instance().destroy();",
                        "IGuiceContext.instance().destroy()")));
        kafkaSection.add(kafkaFeatures);
        return guideStep("kafka", "find-apache-kafka", "Publish and consume Kafka events",
                "Use `com.guicedee:kafka` to declare topics, publish messages and handle records.", kafkaSection);
    }

    private WaStack<?> buildIbmMq() {
        var ibmmqSection = new WaStack<>();
        ibmmqSection.setGap(PageSize.Medium);

        var ibmmqIntro = bodyTextHtml(
                "Annotation-driven " + brandCode("IBM MQ") + " integration using the IBM MQ JMS client. "
                        + "Define connections, queues, consumers, and publishers with annotations — auto-discovered and wired through Guice.",
                "m");
        ibmmqIntro.setWaColorText("quiet");
        ibmmqSection.add(ibmmqIntro);

        ibmmqSection.add(sourceExample("IBM MQ — connection, consumer, and publisher", """
                        // package-info.java — declare connection
                        @IBMMQConnectionOptions(
                            value = "my-connection",
                            host = "localhost",
                            port = 1414,
                            queueManager = "QM1",
                            channel = "DEV.APP.SVRCONN"
                        )
                        package com.example.messaging;

                        // Consumer
                        @IBMMQQueueDefinition("DEV.QUEUE.1")
                        public class OrderConsumer implements IBMMQConsumer {
                            @Override
                            public void consume(Message message) {
                                // process message
                            }
                        }

                        // Publisher injection
                        @Inject @Named("DEV.QUEUE.1")
                        private IBMMQPublisher publisher;""", """
                        // Keep the package annotations in src/main/java/package-info.java
                        // // package-info.java — declare connection
                        // @IBMMQConnectionOptions(
                        //     value = "my-connection",
                        //     host = "localhost",
                        //     port = 1414,
                        //     queueManager = "QM1",
                        //     channel = "DEV.APP.SVRCONN"
                        // )
                        // package com.example.messaging;

                        // Consumer
                        @IBMMQQueueDefinition("DEV.QUEUE.1")
                        class OrderConsumer : IBMMQConsumer {
                            override fun consume(message: Message) {
                                // process message
                            }
                        }

                        // Publisher injection
                        @Inject @Named("DEV.QUEUE.1")
                        lateinit var publisher: IBMMQPublisher"""));

        var ibmmqFeatures = new WaGrid<>();
        ibmmqFeatures.setMinColumnSize("14rem");
        ibmmqFeatures.setGap(PageSize.Small);
        ibmmqFeatures.add(usageCard(
                "Annotation-driven",
                "@IBMMQConnectionOptions and @IBMMQQueueDefinition — declare connections and queues.",
                null,
                "Connect to a local development queue manager.",
                fixedUsage("@IBMMQConnectionOptions(value = \"orders\", host = \"localhost\",\n    port = 1414, queueManager = \"QM1\", channel = \"DEV.APP.SVRCONN\")\npackage com.example.orders;", "package")));
        ibmmqFeatures.add(usageCard(
                "Auto-discovery",
                "Classpath scanning via ClassGraph finds all annotated connection and queue declarations.",
                null,
                "Mark the consumer class with its queue name for startup discovery.",
                sourceUsage("@IBMMQQueueDefinition(\"DEV.QUEUE.1\")\npublic class Orders extends BaseQueueConsumer {}",
                        "@IBMMQQueueDefinition(\"DEV.QUEUE.1\")\nclass Orders : BaseQueueConsumer()")));
        ibmmqFeatures.add(usageCard(
                "Guice-managed", "Consumers and publishers are Guice-managed singletons, injectable by @Named.", null,
                "Match the publisher qualifier to the declared queue.",
                sourceUsage("@Inject @Named(\"DEV.QUEUE.1\")\nprivate IBMMQPublisher publisher;",
                        "@Inject @Named(\"DEV.QUEUE.1\")\nlateinit var publisher: IBMMQPublisher")));
        ibmmqFeatures.add(usageCard(
                "Env overrides",
                "IBMMQ_{NAME}_{PROPERTY} for name-specific, IBMMQ_{PROPERTY} for global fallback.",
                null,
                "Override the host and port for the orders connection.",
                fixedUsage("IBMMQ_ORDERS_HOST=mq.example.com\nIBMMQ_ORDERS_PORT=1414", "properties")));
        ibmmqSection.add(ibmmqFeatures);
        return guideStep("ibm-mq", "find-ibm-mq", "Connect to an IBM MQ queue",
                "Use `com.guicedee:ibmmq` to connect a queue manager and bind a consumer.", ibmmqSection);
    }

    private WaStack<?> buildObservabilityCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("18rem");
        grid.setGap(PageSize.Medium);

        grid.add(withUsage(featureCardWithCoordinate(
                "Health — /health",
                "@Liveness, @Readiness, @Startup checks. Configurable paths. 2-second timeout per check. "
                        + "Kubernetes probe-ready.",
                "com.guicedee:health"), "Health — /health",
                "Import the GuicedEE BOM, add this dependency and restart. Check /health/live for output.",
                dependencyUsage("com.guicedee", "health")));

        grid.add(withUsage(featureCardWithCoordinate(
                "Metrics — Prometheus",
                "@Counted, @Timed, @Gauge annotations. Dropwizard Metrics backend. "
                        + "Prometheus scrape endpoint + Graphite reporting.",
                "com.guicedee:metrics"), "Metrics — Prometheus",
                "Import the GuicedEE BOM, add this dependency and restart. Check /metrics for output.",
                dependencyUsage("com.guicedee", "metrics")));

        grid.add(withUsage(featureCardWithCoordinate(
                "Telemetry — OTLP",
                "@Trace and @SpanAttribute for distributed tracing. OTLP export to Tempo, Jaeger. "
                        + "Uni-aware span completion. Log4j2 correlation.",
                "com.guicedee:telemetry"), "Telemetry — OTLP",
                "Import the GuicedEE BOM, add this dependency and restart. Check your configured OTLP collector for output.",
                dependencyUsage("com.guicedee", "telemetry")));

        grid.add(withUsage(featureCardWithCoordinate(
                "OpenAPI — /openapi.json",
                "OpenAPI 3.1 spec generated from JAX-RS annotations. " + "Swagger UI at /swagger/ with zero code.",
                "com.guicedee:openapi"), "OpenAPI — /openapi.json",
                "Import the GuicedEE BOM, add this dependency and restart. Check /openapi.json for output.",
                dependencyUsage("com.guicedee", "openapi")));

        content.add(grid);

        content.add(richText("[Configure telemetry and OTLP export](/platform/telemetry)", "m"));
        return guideStep("observability", "find-see-everything-measure-everything",
                "Monitor service health and performance",
                "Health, Metrics, Telemetry, and OpenAPI — all discoverable and auto-registered.",
                content);
    }

    private WaStack<?> buildLoggingCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(usageCard(
                "CLOUD=true → JSON",
                "Set CLOUD=true and all console appenders switch to compact JSON layout. "
                        + "No log4j2.xml required — but if you already have one, it still works. "
                        + "This is a programmatic alternative configured in the GuiceContext static initializer.",
                null,
                "Enable compact JSON before starting a container.",
                fixedUsage("CLOUD=true\nLOG_LEVEL=INFO", "properties")));

        grid.add(usageCard(
                "Highlighted local dev",
                "ANSI-highlighted patterns with colored log levels, fixed-width logger names, and thread IDs. "
                        + "When CLOUD is not set, this is the default.",
                null,
                "Keep readable local output and include debug events.",
                fixedUsage("CLOUD=false\nLOG_LEVEL=DEBUG", "properties")));

        grid.add(usageCard(
                "Stdout/Stderr split",
                "DEBUG and INFO go to stdout. WARN, ERROR, FATAL go to stderr. "
                        + "Containers capture them separately — no sidecar log shippers needed.",
                null,
                "Capture regular output and error output in separate files.",
                fixedUsage("java -jar orders.jar >orders.log 2>orders-errors.log", "bash")));

        grid.add(usageCard(
                "Rolling file appenders",
                "LogUtils.addFileRollingLogger() creates daily/size-based rolling appenders. "
                        + "100 MB per file, 30 files retained. Skipped entirely in cloud mode.",
                null,
                "Give the service a dedicated rolling log directory.",
                sourceUsage("LogUtils.addFileRollingLogger(\"orders\", \"logs\");",
                        "LogUtils.addFileRollingLogger(\"orders\", \"logs\")")));

        grid.add(usageCard(
                "@InjectLogger",
                "Inject named Log4j2 loggers with @InjectLogger(\"name\"). "
                        + "No static fields, no LoggerFactory boilerplate. Wired by Log4JTypeListener.",
                null,
                "Inject a named audit logger into the handler.",
                sourceUsage("@InjectLogger(\"orders.audit\")\nprivate Logger audit;",
                        "@InjectLogger(\"orders.audit\")\nlateinit var audit: Logger")));

        grid.add(usageCard(
                "Log4JConfigurator SPI",
                "Implement Log4JConfigurator and register via ServiceLoader. "
                        + "Runs during static init — before any application code logs.",
                null,
                "Register the logging configurator in the application descriptor.",
                fixedUsage("provides Log4JConfigurator\n    with com.example.LoggingSetup;", "jpms")));

        grid.add(usageCard(
                "Runtime layout switch",
                "GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON) switches all appenders "
                        + "between CURRENT, FIXED, HIGHLIGHT, and JSON at runtime. No restart.",
                null,
                "Switch the running application to structured output.",
                sourceUsage("GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON);",
                        "GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON)")));

        grid.add(usageCard(
                "Log level via env vars",
                "LOG_LEVEL, GUICEDEE_LOG_LEVEL, guicedee.log.level, DEBUG=true, TRACE=true. "
                        + "All resolved at startup, overridable via env vars at deploy time.",
                null,
                "Reduce application logging to warnings and errors.",
                fixedUsage("GUICEDEE_LOG_LEVEL=WARN", "properties")));

        grid.add(usageCard(
                "OpenTelemetry correlation",
                "When the telemetry module is present, log records are correlated with active trace spans "
                        + "and exported via OTLP alongside traces. Logs + traces in one view.",
                null,
                "Install telemetry and emit logs inside an active span to inspect the trace identifiers.",
                dependencyUsage("com.guicedee", "telemetry")));

        content.add(grid);

        content.add(codeBlockWithTitle("Cloud vs local logging — one env var", """
                        # Local: colorized, human-readable
                        [2026-03-06 14:23:01.123] [c.e.myservice.OrderService ] [vert.x-eventloop-0 ] [INFO ] - Order placed

                        # Cloud: CLOUD=true → structured JSON
                        {"instant":{"epochSecond":1741270981,"nanoOfSecond":123000000},
                         "thread":"vert.x-eventloop-0","level":"INFO",
                         "loggerName":"com.example.myservice.OrderService",
                         "message":"Order placed"}""", "text"));

        return guideStep("logging", "find-production-ready-from-day-one",
                "Configure application logging",
                "CLOUD=true switches to JSON. Locally you get ANSI highlighting. Standard log4j2.xml and Log4j2 APIs still work — this is simply a more programmatic approach.",
                content);
    }

    private WaStack<?> buildConfigCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(mermaidDiagramWithTitle("Three-tier configuration model", """
                        graph LR
                            A["1. Annotation defaults<br/>(in code)"] --> B["2. Environment variables<br/>(deploy-time override)"]
                            B --> C["3. SPI hooks<br/>(programmatic control)"]
                            style A fill:#29202a,stroke:#a94f78,color:#f5edf2
                            style B fill:#202434,stroke:#777bc1,color:#f1f1f8
                            style C fill:#192b27,stroke:#459e85,color:#eaf7f2"""));

        content.add(sourceExample("Example: Telemetry configuration tiers", """
                        // Tier 1: Annotation defaults (in code)
                        @TelemetryOptions(
                            serviceName = "my-service",
                            otlpEndpoint = "http://localhost:4318"
                        )

                        // Tier 2: Environment override (no code change)
                        // TELEMETRY_SERVICE_NAME=production-service
                        // TELEMETRY_OTLP_ENDPOINT=http://tempo:4318

                        // Tier 3: SPI hook (programmatic control)
                        public class MyTelemetryConfig
                            implements GuiceTelemetryRegistration<MyTelemetryConfig> {
                            @Override
                            public OpenTelemetry configure(OpenTelemetry telemetry) {
                                return telemetry;
                            }
                        }""", """
                        // Tier 1: Annotation defaults (in code)
                        @TelemetryOptions(
                            serviceName = "my-service",
                            otlpEndpoint = "http://localhost:4318"
                        )

                        // Tier 2: Environment override (no code change)
                        // TELEMETRY_SERVICE_NAME=production-service
                        // TELEMETRY_OTLP_ENDPOINT=http://tempo:4318

                        // Tier 3: SPI hook (programmatic control)
                        class MyTelemetryConfig : GuiceTelemetryRegistration<MyTelemetryConfig> {
                            override fun configure(telemetry: OpenTelemetry): OpenTelemetry {
                                return telemetry
                            }
                        }"""));

        var note = bodyText(
                "This three-tier pattern applies to every Guiced module: "
                        + "HTTP server, health, metrics, telemetry, persistence, RabbitMQ, Kafka, IBM MQ, and more. "
                        + "You only need MicroProfile Config properties files if you want "
                        + "@ConfigProperty injection — everything else works with annotations and env vars.",
                "m");
        note.setWaColorText("quiet");
        content.add(note);

        return guideStep("configuration", "find-annotations-env-vars-spi-hooks",
                "Override configuration defaults",
                "com.guicedee:config — MicroProfile Config via SmallRye.",
                content);
    }

    private WaStack<?> buildFaultToleranceCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(sourceExample("Resilience patterns via annotations", """
                        @Retry(maxRetries = 3, delay = 200)
                        @CircuitBreaker(requestVolumeThreshold = 20,
                            failureRatio = 0.5, delay = 5000)
                        @Timeout(value = 2000)
                        public Uni<PaymentResult> processPayment(
                                PaymentRequest request) {
                            return paymentGateway.charge(request);
                        }

                        @Fallback(fallbackMethod = "cachedPrice")
                        public Uni<Price> getPrice(String productId) {
                            return priceService.lookup(productId);
                        }

                        public Uni<Price> cachedPrice(String productId) {
                            return Uni.createFrom().item(priceCache.get(productId));
                        }""", """
                        @Retry(maxRetries = 3, delay = 200)
                        @CircuitBreaker(requestVolumeThreshold = 20,
                            failureRatio = 0.5, delay = 5000)
                        @Timeout(value = 2000)
                        open fun processPayment(
                                request: PaymentRequest): Uni<PaymentResult> {
                            return paymentGateway.charge(request)
                        }

                        @Fallback(fallbackMethod = "cachedPrice")
                        open fun getPrice(productId: String): Uni<Price> {
                            return priceService.lookup(productId)
                        }

                        open fun cachedPrice(productId: String): Uni<Price> {
                            return Uni.createFrom().item(priceCache.get(productId))
                        }"""));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("12rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard("@Retry", "Automatic retry with configurable max retries and delay.", null,
                "Retry an idempotent read up to three times.",
                sourceUsage("@Retry(maxRetries = 3, delay = 200)\npublic Price price(String id) { return prices.lookup(id); }",
                        "@Retry(maxRetries = 3, delay = 200)\nopen fun price(id: String): Price = prices.lookup(id)")));
        grid.add(usageCard("@CircuitBreaker", "Prevent cascading failures with circuit breaker pattern.", null,
                "Open the circuit when half the calls in the window fail.",
                sourceUsage("@CircuitBreaker(requestVolumeThreshold = 20, failureRatio = 0.5, delay = 5000)\npublic Price price(String id) { return prices.lookup(id); }",
                        "@CircuitBreaker(requestVolumeThreshold = 20, failureRatio = 0.5, delay = 5000)\nopen fun price(id: String): Price = prices.lookup(id)")));
        grid.add(usageCard("@Timeout", "Set maximum execution time for methods.", null,
                "Limit the price lookup to two seconds.",
                sourceUsage("@Timeout(value = 2000)\npublic Price price(String id) { return prices.lookup(id); }",
                        "@Timeout(value = 2000)\nopen fun price(id: String): Price = prices.lookup(id)")));
        grid.add(usageCard("@Bulkhead", "Limit concurrent executions to protect resources.", null,
                "Limit concurrent price lookups to eight.",
                sourceUsage("@Bulkhead(value = 8)\npublic Price price(String id) { return prices.lookup(id); }",
                        "@Bulkhead(value = 8)\nopen fun price(id: String): Price = prices.lookup(id)")));
        grid.add(usageCard("@Fallback", "Provide alternative behavior when primary logic fails.", null,
                "Return a cached price if the lookup fails.",
                sourceUsage("@Fallback(fallbackMethod = \"cachedPrice\")\npublic Price price(String id) { return prices.lookup(id); }\npublic Price cachedPrice(String id) { return cache.get(id); }",
                        "@Fallback(fallbackMethod = \"cachedPrice\")\nopen fun price(id: String): Price = prices.lookup(id)\nfun cachedPrice(id: String): Price = cache[id]!!")));
        content.add(grid);

        return guideStep("fault-tolerance", "find-production-resilience-zero-effort",
                "Improve production resilience",
                "com.guicedee:fault-tolerance — MicroProfile Fault Tolerance via Guice AOP.",
                content);
    }

    private WaStack<?> buildModularSdkPreview() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        var sdkGrid = new WaGrid<>();
        sdkGrid.setMinColumnSize("16rem");
        sdkGrid.setGap(PageSize.Small);
        sdkGrid.add(usageCard(
                "Firebase Admin",
                "com.guicedee.services:firebase-admin exposes firebase.admin and groups the Google SDK dependency closure for Auth, Messaging and Firestore. Firebase can be used independently of Commercetools.",
                "GuicedVersionHere",
                "With the BOM imported, add Firebase Admin to the server module.",
                dependencyUsage("com.guicedee.services", "firebase-admin")));
        sdkGrid.add(usageCard(
                "Commercetools API and GraphQL client",
                "com.guicedee.services:commercetools exposes commercetools.sdk.java.api, including GraphQL request/response models, RMF and HTTP integration. This supplies the commerce SDK client, not a GraphQL server.",
                "GuicedVersionHere",
                "Add the API client to the application that sends commerce requests.",
                dependencyUsage("com.guicedee.services", "commercetools")));
        sdkGrid.add(usageCard(
                "Shared dependencies and Jackson 3",
                "Commercetools uses external modular Netty, SLF4J, Bouncy Castle, Javassist, Commons, Failsafe, Java Money and Reactive Streams. Jackson 3 core/databind and shared annotations are external; its resolved graph contains no Jackson 2 core/databind. Firebase's private dependency closure is separate.",
                "Modular libraries",
                "Inspect the runtime dependency tree to confirm that the commerce client uses Jackson 3.",
                commandUsage("mvn dependency:tree -Dincludes=tools.jackson.core", "./gradlew dependencyInsight --dependency jackson-databind --configuration runtimeClasspath")));
        sdkGrid.add(usageCard(
                "Zstd and Okio wrappers",
                "The zstd-jni artifact preserves com.github.luben.zstd_jni and native resources while correcting its descriptor. The okio artifact supplies the explicit okio module needed by Moneta, OkHttp and Kotlin. Both use the com.guicedee.modules.services group.",
                "Linkable dependency graph",
                "Declare the explicit module names after adding both wrappers.",
                fixedUsage("requires com.github.luben.zstd_jni;\nrequires okio;", "jpms")));
        content.add(sdkGrid);
        content.add(bodyText(
                "Import com.guicedee:bom:GuicedVersionHere to align the SDKs and their modular dependencies.",
                "m"));
        return guideStep("modular-sdks", "find-firebase-and-commerce-integrations",
                "Add Firebase or Commercetools",
                "Vendor SDKs with shared modular support libraries and SDK-scoped API documentation.",
                content);
    }

    private WaStack<?> buildJLinkCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(usageCard(
                "JLink custom runtimes",
                "Every module is JPMS Level 3. Use the moditect-maven-plugin to build a trimmed "
                        + "JRE with only the modules you need. ~40-60 MB vs ~500 MB full JDK.",
                null,
                "Run the image build after configuring the plugin shown below.",
                commandUsage("mvn clean package", "./gradlew createRuntimeImage")));

        grid.add(usageCard(
                "JPackage native installers",
                "MSI on Windows, DEB/RPM on Linux, DMG on macOS. Wrap your JLink image into "
                        + "a native installer — zero JDK required by end users.",
                null,
                "Wrap the existing custom runtime and modular launcher in a local application image.",
                commandUsage("jpackage --type app-image --name Orders --runtime-image target/jlink-image --module orders/com.example.Main", "jpackage --type app-image --name Orders --runtime-image build/jlink-image --module orders/com.example.Main")));

        grid.add(usageCard(
                "Distroless Docker",
                "Copy the JLink image into a scratch or distroless base. No JDK layer, "
                        + "no package manager, no shell. Cloud Run, Kubernetes, ECS ready.",
                null,
                "Copy only the generated runtime image into the container.",
                containerUsage()));

        grid.add(usageCard(
                "~300 ms cold start",
                "JRT skips classpath scanning for JDK modules. Combined with Vert.x non-blocking boot "
                        + "and ClassGraph, REST services are ready in under 300 ms.",
                null,
                "Time the launcher on your hardware if the application supports a help command.",
                commandUsage("time target/jlink-image/bin/myservice --help", "time build/jlink-image/bin/myservice --help")));

        grid.add(usageCard(
                "50+ JPMS service wrappers",
                "Hibernate, Jackson, Vert.x, Netty, Log4j2 — all ship as proper JPMS modules. "
                        + "JLink resolves the entire dependency graph cleanly.",
                null,
                "Inspect the generated runtime for named modules required by the application.",
                commandUsage("target/jlink-image/bin/java --list-modules", "build/jlink-image/bin/java --list-modules")));

        grid.add(usageCard(
                "CI/CD integration",
                "Build JLink images in CI, push to container registry. "
                        + "Terraform/Cloud Run/K8s reference JLink images — never fat JARs on generic JDKs.",
                null,
                "Build the runtime before packaging the container in CI.",
                commandUsage("mvn -B clean package\ndocker build -t orders:local .", "./gradlew --no-daemon createRuntimeImage\ndocker build -t orders:local .")));

        content.add(grid);

        content.add(headingText("h3", "l", "Native examples on Linux"));
        content.add(bodyTextHtml(
                "The Guiced 2.7.0 examples catalog records Linux x86-64 native runs for 67 targets. "
                        + "For linked JVM delivery, 63 examples include the application in the runtime image and four use an external module launcher. "
                        + "The <a href=\"https://github.com/GuicedEE/DevelopmentSuite/blob/master/docs/native-image/verification/cross-product.json\">cross-product verification report</a> records the tested candidate, launchers, fixtures and artifact hashes.", "m"));
        content.add(codeBlockWithTitle("Run Health/Basic from the Guiced Examples checkout", """
                python3 tools/native-image/build.py Health/Basic
                ./Health/Basic/target/native-image/health-basic-example
                # In a second terminal
                curl --fail http://localhost:8080/health/live""", "bash"));
        content.add(bodyTextHtml(
                "Use Maven 4, GraalVM CE JDK 25.0.5.1 with native-image, and a native C toolchain. "
                        + "The <a href=\"https://github.com/GuicedEE/Examples/blob/bbf8dbbc4382d8159b2f9090d4716bcf8f9f1a1a/tools/native-image/README.md\">builder guide</a> lists prerequisites for services such as databases and message brokers.", "m"));
        content.add(bodyTextHtml(
                "On the JVM and a GraalVM native server, Chromium expanded AG Grid Enterprise order groups, exported an AG Charts Enterprise heatmap, and selected a booking on a FullCalendar Premium resource timeline. "
                        + "The server supplied the order model and local scripts. Chromium ran the components with runtime license keys. "
                        + "The core JWebMP example also ran from a jlink image. "
                        + "<a href=\"https://github.com/JWebMP/Examples/issues/9#issuecomment-7394509401\">JWebMP results and reproduction commands</a>.", "m"));

        content.add(mavenGradleCodeBlock("Moditect JLink plugin configuration", """
                        <!-- pom.xml — moditect-maven-plugin creates the JLink image -->
                        <plugin>
                            <groupId>org.moditect</groupId>
                            <artifactId>moditect-maven-plugin</artifactId>
                            <executions>
                                <execution>
                                    <id>add-module-infos</id>
                                    <phase>none</phase>
                                    <configuration combine.self="override">
                                        <skip>true</skip>
                                    </configuration>
                                </execution>
                                <execution>
                                    <id>create-runtime-image</id>
                                    <phase>package</phase>
                                    <goals>
                                        <goal>create-runtime-image</goal>
                                    </goals>
                                    <configuration>
                                        <modulePath>
                                            <path>${project.build.directory}/libs</path>
                                            <path>${project.build.directory}/${project.build.finalName}.jar</path>
                                        </modulePath>
                                        <modules>
                                            <module>my.service</module>
                                        </modules>
                                        <jarInclusionPolicy>NONE</jarInclusionPolicy>
                                        <launcher>
                                            <name>myservice</name>
                                            <module>my.service/com.example.Main</module>
                                        </launcher>
                                        <noHeaderFiles>true</noHeaderFiles>
                                        <noManPages>true</noManPages>
                                        <stripDebug>true</stripDebug>
                                        <outputDirectory>
                                            ${project.build.directory}/jlink-image
                                        </outputDirectory>
                                    </configuration>
                                </execution>
                            </executions>
                        </plugin>""", """
                        // build.gradle — moditect Gradle plugin creates the JLink image
                        plugins {
                            id 'org.moditect.gradleplugin' version '1.3.0.Final'
                        }

                        moditect {
                            createRuntimeImage {
                                modulePath = [
                                    file("${buildDir}/libs"),
                                    tasks.jar.archiveFile
                                ]
                                modules = ['my.service']
                                jarInclusionPolicy = 'NONE'
                                launcher {
                                    name = 'myservice'
                                    module = 'my.service/com.example.Main'
                                }
                                noHeaderFiles = true
                                noManPages = true
                                stripDebug = true
                                outputDirectory = file("${buildDir}/jlink-image")
                            }
                        }"""));

        content.add(exampleDisclosure("Dockerfile — distroless container", containerUsage()));
        content.add(exampleDisclosure("Build the container", commandUsage(
                "mvn clean package\ndocker build -t my-service:latest .",
                "./gradlew createRuntimeImage\ndocker build -t my-service:latest .")));

        content.add(exampleDisclosure("Link the runtime directly with the JDK", commandUsage(
                "jlink --module-path target/libs --add-modules my.service --output target/jlink-image --strip-debug --no-header-files --no-man-pages",
                "jlink --module-path build/libs --add-modules my.service --output build/jlink-image --strip-debug --no-header-files --no-man-pages")));

        var note = bodyText(
                "Every module declares 'provides' and 'uses' in module-info.java, "
                        + "so JLink resolves the full SPI graph. No reflection hacks, no runtime classpath surprises. "
                        + "What you declare is exactly what ships.",
                "s");
        note.setWaColorText("quiet");
        content.add(note);

        return guideStep("jlink-deployment", "find-custom-runtimes-in-minimal-containers",
                "Package a custom Java runtime",
                "Use JLink to bundle the modules your service needs, then distribute the runtime as an installer or container.",
                content);
    }

}
