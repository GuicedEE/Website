package com.guicedee.website.pages;

import com.guicedee.website.catalog.ModuleCatalog;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.details.WaDetails;
import com.jwebmp.webawesome.components.dialog.WaDialog;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.tooltip.TooltipPlacement;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.markdown.Markdown;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@NgComponent("guicedee-capabilities")
@NgRoutable(path = "capabilities")
public class CapabilitiesPage extends WebsitePage<CapabilitiesPage> implements INgComponent<CapabilitiesPage> {
    public CapabilitiesPage() {
        packCapabilities();
    }

    private void packCapabilities() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.ExtraLarge);
        getMain().add(layout);

        layout.add(buildIntro());
        layout.add(buildArchitectureSection());
        layout.add(buildInjectionCapability());
        layout.add(buildWebCapability());
        layout.add(buildHttpProxyCapability());
        layout.add(buildServiceDiscoveryCapability());
        layout.add(buildRuntimeAutoconfigureCapability());
        layout.add(buildRedisCapability());
        layout.add(buildRestCapability());
        layout.add(buildRestClientCapability());
        layout.add(buildWebAssemblyPreview());
        layout.add(buildSecurityCapability());
        layout.add(buildVerticleCapability());
        layout.add(buildPersistenceCapability());
        layout.add(buildWebSocketCapability());
        layout.add(buildClusteringCapability());
        layout.add(buildMessagingCapability());
        layout.add(buildObservabilityCapability());
        layout.add(buildLoggingCapability());
        layout.add(buildConfigCapability());
        layout.add(buildFaultToleranceCapability());
        layout.add(buildModularSdkPreview());
        layout.add(buildJLinkCapability());
        layout.add(buildModuleCatalogSection());
    }

    private WaStack<?> buildWebAssemblyPreview() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        var status = new WaCluster<>();
        status.add(buildTag("Experimental", Variant.Neutral));
        status.add(buildTag("Browser and standalone WASI", Variant.Neutral));
        content.add(status);
        content.add(bodyText(
                "Guiced 2.7.0-SNAPSHOT runs a qualified subset of Java application logic in Chrome for Testing 159.0.8154.6 and Firefox 159.0 on Linux. The page loads a TeaVM Wasm GC module and its matching JavaScript runtime.",
                "l"));

        var progress = grid(2);
        progress.add(contentCard(
                "Injection and typed HTTP",
                "Guice providers, singletons and custom scopes pass lifecycle and failure checks. An experimental synchronous client sends GET and POST requests through WASI HTTP and maps selected responses with Jackson 3.",
                "The typed HTTP workload covered 150 requests, including deadlines, decode failures and recovery.",
                Appearance.Outlined,
                "m",
                "m"));
        progress.add(contentCard(
                "JWebMP rendering and Angular generation",
                "The JWebMP badge renderer produced identical fragments on the JVM, in standalone Wasmtime and in both browsers. Its Bootstrap 5.3.8 adapter supplies the pill styling and collapse attributes.",
                "The build host generates and compiles the Angular component. Its button calls a Wasm export in the browser.",
                Appearance.Outlined,
                "m",
                "m"));
        content.add(progress);
        content.add(bodyText(
                "Browser Fetch and WebSocket clients communicate with JVM services. Database access, inbound servers, broker connections and cluster discovery run on the backend.",
                "m"));
        content.add(bodyText(
                "Run ./browser/build.sh and then npm test in the browser directory of the pinned experiment. The fixture guide includes the browser installation command, module hashes and per-component limits.",
                "m"));

        var validation = new WaDetails<>();
        validation.setSummary("Guiced 2.7.0-SNAPSHOT verification");
        var evidence = new WaStack<>();
        evidence.setGap(PageSize.Small);
        evidence.add(bodyText(
                "The HTTP probe completed 129 calls, including nine deliberate connection refusals. A local server independently verified 120 received requests. Checks cover UTF-8 POST bodies, empty responses, 404/500 errors, header/body deadlines, truncated and oversized responses, and successful requests after every handled failure.",
                "m"));
        evidence.add(bodyText(
                "Cleanup passed under a 64-resource limit. Two leak comparisons exhausted the runtime limit as expected. The Guice probe separately verifies providers, scoped identity, cleanup and failure recovery.",
                "m"));
        evidence.add(bodyText(
                "The standalone Guice snapshot passed five scope checks on Linux. The browser suite separately verified synchronous injection, provider and scope cleanup, cancellation and recovery.",
                "s"));
        evidence.add(bodyText(
                "The Angular 22.2.6 production build displayed 1, 2 and 4 as two clicks invoked the browser Wasm module.",
                "s"));
        evidence.add(bodyTextHtml("<a href=\"https://github.com/GuicedEE/guicedee-wasi-experiment/blob/7358a2e2644aca284162d7d89b14cf6ad49c8cf0/browser/README.md\">Reproduce the browser qualification</a>", "m"));
        validation.add(evidence);
        content.add(validation);
        return buildSection(
                "WebAssembly",
                "Portable Java, one proven step at a time.",
                "Browser Wasm GC and standalone WASI execution for selected Guiced components.",
                false,
                content);
    }

    private WaCard<?> buildIntro() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(headingText("h1", "xl", "Platform Capabilities"));
        var intro = bodyText(
                "A deep dive into every capability Guiced provides. Each section includes "
                        + "code examples, configuration options, and the module coordinates you need to get started.",
                "l");
        intro.setWaColorText("quiet");
        content.add(intro);

        var tags = new WaCluster<>();
        tags.setGap(PageSize.Small);
        tags.add(buildTag("20+ modules", Variant.Brand));
        tags.add(buildTag("Zero config", Variant.Warning));
        tags.add(buildTag("MicroProfile", Variant.Success));
        tags.add(buildTag("Vert.x 5", Variant.Success));
        content.add(tags);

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

        diagram.add(architectureLayer("Your application", "Business logic, services and endpoints", false));
        diagram.add(architectureConnector());

        var modules = architectureLayer("Modules you choose", "Add the capabilities your application needs", false);
        var choices = new WaCluster<>();
        choices.setGap(PageSize.Small);
        choices.add(buildTag("HTTP & APIs", Variant.Neutral));
        choices.add(buildTag("Data & messaging", Variant.Neutral));
        choices.add(buildTag("Security & observability", Variant.Neutral));
        modules.add(choices);
        diagram.add(modules);
        diagram.add(architectureConnector());
        diagram.add(architectureLayer(
                "Guiced foundation", "Guice injection and lifecycle · Vert.x reactive runtime", true));

        var caption = bodyText("Java 25 · JPMS modules · One aligned BOM", "s");
        caption.setTag("figcaption");
        caption.setWaColorText("quiet");
        caption.addStyle("text-align:center;padding-top:var(--wa-spacing-small)");
        diagram.add(caption);
        diagrams.add(diagram);

        var wasm = new WaStack<>();
        wasm.setTag("figure");
        wasm.setGap(PageSize.Small);
        wasm.addAttribute(
                "aria-label", "Experimental WebAssembly architecture: application logic, Guice and WASI host");
        wasm.addStyle("width:100%;margin:0;box-sizing:border-box");
        wasm.add(headingText("h3", "m", "WebAssembly · experimental"));
        wasm.add(architectureLayer(
                "Java application logic",
                "Selected Jackson 3 DTOs feed JWebMP rendering and Angular generation",
                false));
        wasm.add(architectureConnector());
        wasm.add(architectureLayer(
                "Guice injection",
                "Providers, singletons and custom scopes verified in a standalone WASI probe",
                false));
        wasm.add(architectureConnector());
        wasm.add(architectureLayer("WASI host", "Outbound HTTP, deadlines and guest resource cleanup", true));
        var wasmCaption = bodyText("Experimental standalone WASI workloads", "s");
        wasmCaption.setTag("figcaption");
        wasmCaption.setWaColorText("quiet");
        wasmCaption.addStyle("text-align:center;padding-top:var(--wa-spacing-small)");
        wasm.add(wasmCaption);
        diagrams.add(wasm);
        content.add(diagrams);

        return buildSection(
                "Architecture",
                "Layered, composable, modular",
                "Compose your application from JPMS modules. Add only what you need.",
                false,
                content);
    }

    private WaCard<?> architectureLayer(String title, String description, boolean foundation) {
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
        return card;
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
        grid.add(featureCard(
                "ClassGraph discovery",
                "Scans application classes and annotations at startup to discover components and modules.",
                "JVM scanner mode"));
        grid.add(featureCard(
                "SPI discovery",
                "Registers application discovery providers through JPMS or META-INF/services without a ClassGraph scan. Native-image uses SPI discovery.",
                "JVM and native-image"));
        grid.add(featureCard(
                "Guice injector",
                "Full Google Guice 7 injector with AOP, multibindings, and assisted inject support.",
                null));
        grid.add(featureCard(
                "SPI lifecycle",
                "IGuiceConfigurator → IGuicePreStartup → IGuiceModule → IGuicePostStartup → IGuicePreDestroy.",
                null));
        grid.add(featureCard(
                "@CallScope",
                "Context-scoped injection across application entry points, including REST requests, WebSocket connections and event bus messages. The call context can propagate across asynchronous work.",
                null));
        grid.add(featureCard(
                "@InjectLogger", "Named Log4j2 logger injection — no static fields, no boilerplate.", null));
        grid.add(featureCard(
                "@Verticle", "Scope components to dedicated Vert.x verticles for isolated execution.", null));
        content.add(grid);
        var discoveryBenchmarks = new WaButton<>("Compare discovery benchmarks", Variant.Brand);
        discoveryBenchmarks.setAppearance(Appearance.Outlined);
        discoveryBenchmarks.setAsLink(
                "https://github.com/GuicedEE/benchmarks/blob/master/RESULTS.md#jvm-discovery-boundaries",
                "_blank",
                null);
        discoveryBenchmarks.addAttribute("rel", "noopener noreferrer");
        content.add(discoveryBenchmarks);

        content.add(codeBlockWithTitle("Example: Custom lifecycle hook", """
                        public class AppStartup
                            implements IGuicePostStartup<AppStartup> {

                            @Inject
                            private SomeService service;

                            @Override
                            public void postLoad() {
                                service.warmUpCaches();
                            }

                            @Override
                            public Integer sortOrder() {
                                return 100; // lower = earlier
                            }
                        }"""));

        return buildSection(
                "Injection & Lifecycle",
                "The foundation of everything",
                "guiced.net:inject — ClassGraph or SPI discovery, Guice DI, and deterministic lifecycle hooks.",
                true,
                content);
    }

    private WaStack<?> buildWebCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard("Auto-start HTTP", "HTTP server starts via IGuicePostStartup. Default port 8080.", null));
        grid.add(featureCard("HTTPS/TLS", "JKS and PKCS#12 keystores auto-detected by file extension.", null));
        grid.add(featureCard(
                "Body handling", "BodyHandler pre-configured with uploads, form merging, size limits.", null));
        grid.add(featureCard("Per-verticle routers", "Isolated sub-routers for @Verticle-annotated packages.", null));
        grid.add(featureCard(
                "3 SPI extension points",
                "VertxHttpServerOptionsConfigurator, VertxHttpServerConfigurator, VertxRouterConfigurator.",
                null));
        grid.add(featureCard(
                "Environment-driven", "HTTP_PORT, HTTPS_PORT, HTTP_ENABLED, HTTPS_ENABLED, and more.", null));
        content.add(grid);

        content.add(codeBlockWithTitle("Custom route via SPI", """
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
                        }"""));

        return buildSection(
                "HTTP Server",
                "Reactive by nature",
                "guiced.net:web — Vert.x 5 HTTP/HTTPS server with Router and BodyHandler.",
                false,
                content);
    }

    private WaStack<?> buildHttpProxyCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard(
                "Reverse proxy",
                "Forward all traffic from a proxy port to an origin server with a single module.",
                null));
        grid.add(featureCard(
                "WebSocket support",
                "WebSocket upgrades forwarded transparently to the origin. Toggle with setWebSocketEnabled().",
                null));
        grid.add(featureCard(
                "Response caching", "Built-in cache with CacheOptions. Enable via setCachingEnabled(true).", null));
        grid.add(featureCard(
                "Interceptors",
                "Add ProxyInterceptor classes via Guice — rewrite headers, filter bodies, short-circuit responses.",
                null));
        grid.add(featureCard(
                "Environment-driven", "PROXY_HOST, PROXY_PORT, PROXY_ORIGIN_HOST, PROXY_ORIGIN_PORT env vars.", null));
        grid.add(featureCard("@Named binding", "Inject HttpProxy with @Named qualifier for multi-proxy setups.", null));
        content.add(grid);

        content.add(codeBlockWithTitle("Reverse proxy module", """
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
                        }"""));

        return buildSection(
                "HTTP Proxy",
                "Reverse proxy made simple",
                "guiced.net:vertx + io.vertx:vertx-http-proxy — Vert.x 5 reverse proxy with interceptors, caching, and WebSocket support.",
                false,
                content);
    }

    private WaStack<?> buildServiceDiscoveryCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard(
                "Kubernetes resolution",
                "Resolves services via Kubernetes endpoints API with automatic namespace detection.",
                null));
        grid.add(featureCard(
                "DNS SRV resolution", "Resolves services via DNS SRV records for non-Kubernetes environments.", null));
        grid.add(featureCard(
                "Pluggable providers",
                "IServiceResolverProvider SPI for custom resolver backends (e.g. Consul, Eureka).",
                null));
        grid.add(featureCard(
                "Load balancing", "Built-in round-robin load balancing across healthy service instances.", null));
        grid.add(featureCard(
                "Environment-driven", "SERVICE_RESOLVER_TYPE, KUBERNETES_NAMESPACE, SRV_DNS_SERVER env vars.", null));
        grid.add(featureCard(
                "Guice lifecycle", "Automatic startup/shutdown via IGuicePostStartup / IGuicePreDestroy.", null));
        content.add(grid);

        content.add(codeBlockWithTitle("Using the service resolver with HttpClient", """
                        HttpClient client = vertx.httpClientBuilder()
                                .withAddressResolver(resolver)
                                .build();

                        ServiceAddress serviceAddress = ServiceAddress.of("my-service");
                        client.request(new RequestOptions()
                                .setMethod(HttpMethod.GET)
                                .setURI("/api/data")
                                .setServer(serviceAddress));"""));

        content.add(headingText("h3", "m", "Resolve a REST client by service name"));
        content.add(bodyText(
                "For a typed Guiced REST client, add guiced.net:rest-client and guiced.net:service-registry. Register the service URL, then refer to its name from @Endpoint. This registry lookup is separate from the Vert.x address resolver shown above.",
                "m"));
        content.add(codeBlockWithTitle("Register the service · package-info.java", """
                        @RegisteredService(name = "inventory-api",
                                url = "http://inventory.default.svc.cluster.local/api/data")
                        package com.example.app;

                        import com.guicedee.service.registry.RegisteredService;"""));
        content.add(codeBlockWithTitle("Call it with RestClient", """
                        @Endpoint(url = "registry:inventory-api", method = "GET")
                        @Named("inventory")
                        private RestClient<Void, InventoryResponse> inventory;

                        public Uni<InventoryResponse> fetchInventory() {
                            return inventory.send();
                        }"""));
        content.add(bodyText(
                "The REST client resolves the named URL through the registry. Return or compose the Uni to execute the request. A bare registered name can also be used; full URLs pass through unchanged.",
                "s"));

        return buildSection(
                "Service Discovery",
                "Client-side service resolution",
                "guiced.net:service-discovery — Vert.x Service Resolver with Kubernetes and DNS SRV backends, pluggable providers, and round-robin load balancing.",
                false,
                content);
    }

    private WaStack<?> buildRuntimeAutoconfigureCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard(
                "Azure Container Apps",
                "Detects CONTAINER_APP_NAME, CONTAINER_APP_REVISION, ACA regions, and internal DNS.",
                null));
        grid.add(featureCard(
                "AWS ECS / Fargate / Lambda",
                "Detects ECS_CONTAINER_METADATA_URI, AWS_REGION, task ARN, and VPC networking.",
                null));
        grid.add(featureCard(
                "GCP Cloud Run", "Detects K_SERVICE, K_REVISION, CLOUD_RUN_REGION, and Cloud Run URLs.", null));
        grid.add(featureCard(
                "DigitalOcean App Platform", "Detects DIGITALOCEAN_APP_NAME, APP_URL, and DO region codes.", null));
        grid.add(featureCard(
                "Kubernetes (generic)",
                "Detects KUBERNETES_SERVICE_HOST, POD_NAME, namespace, and cluster DNS.",
                null));
        grid.add(featureCard(
                "ICloudRuntimeProvider SPI",
                "Plug in custom cloud providers — implement and register via ServiceLoader.",
                null));
        grid.add(featureCard(
                "Zero-config pairing",
                "Pairs with service-discovery 'auto' resolver type. When runtime is detected, the correct resolver is chosen automatically.",
                null));
        grid.add(featureCard(
                "Environment defaults",
                "Infers service name, port, hostname, region, and fills missing Guiced config automatically.",
                null));
        content.add(grid);

        content.add(codeBlockWithTitle("Auto-detected runtime info", """
                        @Inject private CloudRuntimeInfo runtimeInfo;

                        runtimeInfo.getPlatform();    // AZURE_CONTAINER_APPS, AWS_ECS, GCP_CLOUD_RUN, ...
                        runtimeInfo.getServiceName(); // from CONTAINER_APP_NAME, K_SERVICE, etc.
                        runtimeInfo.getRegion();      // from cloud-specific env vars
                        runtimeInfo.getHostname();    // pod/container hostname"""));

        return buildSection(
                "Runtime Autoconfigure",
                "Cloud-aware from the first request",
                "guiced.net:runtime-autoconfigure — zero-config cloud platform detection SPI with providers for Azure, AWS, GCP, DigitalOcean, and Kubernetes.",
                false,
                content);
    }

    private WaStack<?> buildRedisCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard(
                "All 4 modes",
                "Standalone, Sentinel, Cluster, and Replication — configured via a single RedisConnectionInfo or @RedisOptions annotation.",
                null));
        grid.add(featureCard(
                "@RedisOptions annotation",
                "Zero-code annotation-driven config with ${ENV_VAR:default} placeholder support on any class or package-info.",
                null));
        grid.add(featureCard(
                "Connection pooling", "Built-in pool with configurable maxPoolSize and maxWaitingHandlers.", null));
        grid.add(featureCard("TLS support", "SSL/TLS with PEM certificates and hostname verification.", null));
        grid.add(featureCard(
                "RESP2 & RESP3", "Choose your protocol version or let the client auto-negotiate RESP3.", null));
        grid.add(featureCard(
                "Pub/Sub", "Subscribe to channels, publish messages — full Redis messaging support.", null));
        grid.add(featureCard(
                "Environment-driven",
                "${REDIS_URL}, REDIS_PASSWORD, REDIS_MODE, REDIS_MAX_POOL_SIZE env vars with override hierarchy.",
                null));
        grid.add(featureCard(
                "@Named binding",
                "Inject Redis and RedisAPI with @Named qualifier for multi-connection setups.",
                null));
        content.add(grid);

        content.add(codeBlockWithTitle("Annotation-based Redis (zero code)", """
                        @RedisOptions(
                                name = "cache",
                                connectionString = "${REDIS_URL:redis://localhost:6379/0}",
                                maxPoolSize = 8
                        )
                        package com.example.app;"""));

        content.add(codeBlockWithTitle("Programmatic Redis module", """
                        public class CacheRedis extends RedisModule<CacheRedis> {

                            @Override
                            protected RedisConnectionInfo getRedisConnectionInfo() {
                                return new RedisConnectionInfo()
                                        .setName("cache")
                                        .setConnectionString("redis://localhost:6379/0")
                                        .setMaxPoolSize(8)
                                        .setDefaultConnection(true);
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

        content.add(codeBlockWithTitle("Inject and use", """
                        @Inject RedisAPI redis;

                        redis.set(List.of("key", "value"))
                                .onSuccess(r -> log.info("stored"));

                        redis.get("key")
                                .onSuccess(v -> log.info("value = {}", v));"""));

        return buildSection(
                "Redis",
                "High-performance key-value store",
                "guiced.net:vertx + io.vertx:vertx-redis-client — Vert.x 5 Redis client with annotation-driven config, pooling, clustering, TLS, pub/sub, and full environment variable support.",
                false,
                content);
    }

    private WaStack<?> buildRestCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(codeBlockWithTitle("Full-featured REST resource", """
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
                        }"""));

        var note = bodyText(
                "All HTTP methods, path parameters, query parameters, header parameters, "
                        + "cookie parameters, form parameters, matrix parameters, and bean parameters are supported. "
                        + "Jackson serialization is automatic.",
                "s");
        note.setWaColorText("quiet");
        content.add(note);

        return buildSection(
                "REST (JAX-RS)",
                "Standard annotations, zero registration",
                "guiced.net:rest — Jakarta REST adapter for Vert.x 5.",
                true,
                content);
    }

    private WaStack<?> buildRestClientCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(featureCard(
                "@Endpoint annotation",
                "Declare URL, HTTP method, protocol, security, and timeouts on a RestClient field. "
                        + "One annotation defines everything the client needs.",
                null));

        grid.add(featureCard(
                "Typed RestClient<S,R>",
                "Fully generic — Jackson (de)serialization preserves nested generics. "
                        + "send() returns Uni<R>, publish() returns Uni<Void>.",
                null));

        grid.add(featureCard(
                "Path parameters",
                "{paramName} placeholders with fluent .pathParam() builder. "
                        + "URL-encoded per RFC 3986. Unresolved placeholders throw at call time.",
                null));

        grid.add(featureCard(
                "Multiple auth strategies",
                "Bearer, JWT, Basic, ApiKey — all via @EndpointSecurity. "
                        + "Credentials support ${ENV_VAR} placeholders.",
                null));

        grid.add(featureCard(
                "Package-level @Endpoint",
                "Declare shared base URL and options on package-info.java. "
                        + "Field-level URLs starting with / append to the base.",
                null));

        grid.add(featureCard(
                "RestClientConfigurator SPI",
                "Hook into WebClient construction for custom SSL, proxy, or " + "Vert.x WebClientOptions.",
                null));

        content.add(grid);

        content.add(codeBlockWithTitle("REST Client — outbound calls with annotation-driven config", """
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
                            .send();"""));

        return buildSection(
                "REST Client",
                "Typed, reactive, annotation-driven",
                "guiced.net:rest-client — outbound HTTP calls with @Endpoint, @EndpointSecurity, and Uni<R>.",
                false,
                content);
    }

    private WaStack<?> buildSecurityCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(featureCard(
                "@AuthOptions",
                "Core annotation for ChainAuth (ANY/ALL), KeyStore, PEM keys, PRNG, and leeway. "
                        + "The foundation that all auth providers chain into.",
                null));

        grid.add(featureCard(
                "@OAuth2Options / OIDC",
                "OAuth2 and OpenID Connect support with well-known providers (Google, Keycloak, Azure AD, GitHub, Okta, etc.). "
                        + "Authorization Code, Password, Client Credentials, and JWT flows.",
                null));

        grid.add(featureCard(
                "@JwtAuthOptions / Multi-JWT",
                "JWT authentication with KeyStore, PEM, or JWK keys. HS256/RS256/ES256. "
                        + "Token generation, validation, issuer/audience checks. Supports multiple JWT configurations "
                        + "simultaneously via named providers or path-based selection.",
                null));

        grid.add(featureCard(
                "@AbacOptions",
                "Attribute-Based Access Control with JSON policies. Match user attributes (eq, ne, has) "
                        + "and grant permissions. Custom Function<User, Boolean> matchers via IAbacPolicyProvider SPI.",
                null));

        grid.add(featureCard(
                "@OtpAuthOptions",
                "One-Time Passwords — TOTP (Google Authenticator) and HOTP (counter-based). "
                        + "IOtpAuthenticatorService SPI for storage callbacks. QR code URI generation.",
                null));

        grid.add(featureCard(
                "@PropertyFileAuthOptions",
                "Apache Shiro-format properties file with users, passwords, roles, and permissions. "
                        + "Both authentication and authorization from a single file.",
                null));

        grid.add(featureCard(
                "@LdapAuthOptions",
                "LDAP authentication with configurable query template (uid={0},ou=users,dc=...), "
                        + "authentication mechanism, and referral behavior.",
                null));

        grid.add(featureCard(
                "@HtpasswdAuthOptions",
                "Apache htpasswd file authentication. Plain text and hashed passwords. "
                        + "File loaded once at startup — authentication only, no authorization.",
                null));

        grid.add(featureCard(
                "@HtdigestAuthOptions",
                "Apache htdigest file for HTTP Digest authentication. "
                        + "File loaded once at startup — authentication only.",
                null));

        grid.add(featureCard(
                "IGuicedAuthenticationProvider SPI",
                "Register custom authentication providers via ServiceLoader. "
                        + "JWT, OAuth2, Basic, UsernamePassword — implement and register in module-info.java.",
                null));

        grid.add(featureCard(
                "Nimbus OAuth2/OIDC & DPoP",
                "BOM-managed oauth2-oidc-sdk service with an explicit JPMS descriptor and bundled JSON dependencies. "
                        + "Use Nimbus JOSE/JWT and DPoP APIs in jlink images; configure request validation in your application.",
                null));

        grid.add(featureCard(
                "Keycloak provider API for JPMS",
                "BOM-managed keycloak-api service for compiling modular Keycloak extensions. It combines the provider-facing "
                        + "Keycloak API packages in org.keycloak.api and relocates binary Jackson usage to Jackson 3.",
                null));

        grid.add(featureCard(
                "IGuicedAuthorizationProvider SPI",
                "Register authorization providers via ServiceLoader. "
                        + "Role-based, permission-based, wildcard, and logical combinations (And/Or/Not).",
                null));

        grid.add(featureCard(
                "@RolesAllowed / @PermitAll / @DenyAll",
                "Standard Jakarta annotations at class or method level. "
                        + "SecurityHandler checks roles against the authenticated Vert.x User.",
                null));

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

        content.add(codeBlockWithTitle("Nimbus for modular OAuth2/OIDC and DPoP applications", """
                        <!-- Import guiced.net:bom:2.7.0-SNAPSHOT in dependencyManagement -->
                        <dependency>
                            <groupId>guiced.net.services</groupId>
                            <artifactId>oauth2-oidc-sdk</artifactId>
                        </dependency>

                        // module-info.java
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

        content.add(codeBlockWithTitle("Compile a modular Keycloak provider against Jackson 3", """
                        <dependency>
                            <groupId>guiced.net.services</groupId>
                            <artifactId>keycloak-api</artifactId>
                            <scope>provided</scope>
                        </dependency>

                        // module-info.java
                        module my.keycloak.provider {
                            requires static org.keycloak.api;
                        }"""));
        content.add(bodyText(
                "keycloak-api is built from Keycloak 26.8.2 and is a compile-only boundary. "
                        + "Do not copy the Guiced bundle into a Keycloak server; deploy only your provider JAR and let the server supply "
                        + "its own Keycloak runtime classes.",
                "m"));

        content.add(codeBlockWithTitle("ABAC policy-based authorization", """
                        @AbacOptions(
                            policyFiles = {"policies/admin.json", "policies/readonly.json"}
                        )
                        package com.example.auth;

                        // admin.json:
                        // {"name":"Admin DELETE","attributes":{"/principal/role":{"eq":"admin"}},
                        //  "authorizations":[{"type":"wildcard","permission":"admin:*"}]}"""));

        content.add(codeBlockWithTitle("TOTP (Google Authenticator) setup", """
                        @OtpAuthOptions(type = OtpType.TOTP, passwordLength = 6, period = 30)
                        package com.example.auth;

                        // Implement IOtpAuthenticatorService for storage:
                        // provides IOtpAuthenticatorService with MyOtpService;

                        @Inject private TotpAuth totpAuth;
                        OtpKey key = OtpKeyGenerator.create().generate();
                        String qrUri = totpAuth.generateUri(key, "MyApp", "user@eg.com");"""));

        content.add(codeBlockWithTitle("Jakarta security annotations on REST endpoints", """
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
                        }"""));

        return buildSection(
                "Security & Authentication",
                "8 auth providers — all annotation-driven",
                "OAuth2, JWT, ABAC, OTP, Property File, LDAP, htpasswd, htdigest — "
                        + "opt-in via annotations, override via env vars, inject via Guice.",
                true,
                content);
    }

    private WaStack<?> buildVerticleCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(featureCard(
                "@Verticle annotation",
                "Annotate a package to create an isolated verticle with its own worker pool, "
                        + "threading model, instance count, and HA settings.",
                null));

        grid.add(featureCard(
                "Per-verticle sub-routers",
                "VertxRouterConfigurators in @Verticle packages get their own Router, "
                        + "mounted as sub-routers on the main Router.",
                null));

        grid.add(featureCard(
                "Capabilities enum",
                "Rest, RabbitMQ, Kafka, IBM MQ, Web, Telemetry, Persistence, Sockets, OpenAPI, Swagger, "
                        + "WebServices, Cerial (serial ports) — each maps to its module package.",
                null));

        grid.add(featureCard(
                "Worker pool sizing",
                "workerPoolSize, maxWorkerExecuteTime, and maxWorkerExecuteTimeUnit "
                        + "per verticle. EVENT_LOOP vs WORKER threading model.",
                null));

        grid.add(featureCard(
                "VertxRouterConfigurator SPI",
                "Add routes and middleware. sortOrder() controls execution order — "
                        + "infrastructure first, application routes later.",
                null));

        grid.add(featureCard(
                "3 server SPI hooks",
                "VertxHttpServerOptionsConfigurator (before creation), "
                        + "VertxHttpServerConfigurator (after creation), VertxRouterConfigurator (routes).",
                null));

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

        return buildSection(
                "Verticles & Deployment",
                "Isolated worker pools, SPI-driven config",
                "@Verticle packages with per-pool threading, 3 SPI hooks, and environment-driven server config.",
                false,
                content);
    }

    private WaStack<?> buildPersistenceCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard(
                "Hibernate Reactive 5.1 CR3 and ORM 8 CR2", "Fully async persistence with Mutiny.SessionFactory.", null));
        grid.add(featureCard("Multi-database", "PostgreSQL, MySQL, SQL Server, Oracle, and DB2.", null));
        grid.add(featureCard(
                "MongoDB",
                "Vert.x MongoClient with Guice injection via MongoModule. No JPA — native document API.",
                null));
        grid.add(featureCard(
                "Cassandra",
                "Vert.x CassandraClient with Guice injection via CassandraModule. CQL queries, streaming, and prepared statements.",
                null));
        grid.add(featureCard("Env var resolution", "${DB_URL}, ${DB_USER}, ${DB_PASSWORD} in persistence.xml.", null));
        grid.add(featureCard("Multiple units", "Multiple DatabaseModule subclasses with @Named qualifiers.", null));
        grid.add(featureCard("Vert.x connection pool", "Pre-initialized shared pools on the event loop.", null));
        grid.add(featureCard(
                "Lifecycle managed", "PersistService.start()/stop() integrated with lifecycle hooks.", null));
        content.add(grid);

        content.add(codeBlockWithTitle("Reactive query with Mutiny", """
                        @Inject
                        private Mutiny.SessionFactory sf;

                        public Uni<List<Product>> findByCategory(String cat) {
                            return sf.withSession(session ->
                                session.createQuery(
                                    "FROM Product WHERE category = :cat",
                                    Product.class)
                                .setParameter("cat", cat)
                                .getResultList());
                        }"""));

        content.add(codeBlockWithTitle("MongoDB — document storage with MongoModule", """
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
                            });"""));

        content.add(codeBlockWithTitle("Cassandra — wide-column storage with CassandraModule", """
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
                            });"""));

        return buildSection(
                "Persistence",
                "Reactive SQL, document, and wide-column databases",
                "guiced.net:persistence — Hibernate Reactive on Vert.x SQL Client + MongoDB + Cassandra.",
                false,
                content);
    }

    private WaStack<?> buildWebSocketCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard("Call-scoped", "Each connection gets its own Guice @CallScope.", null));
        grid.add(featureCard("Action routing", "JSON messages dispatched to receivers by action name.", null));
        grid.add(featureCard(
                "Group broadcast",
                "Publish to named groups across nodes, once per local recipient. Empty groups release their consumers.",
                null));
        grid.add(featureCard(
                "Bounded slow clients",
                "64 KiB write queues, outgoing UTF-8 payloads up to 1 MiB, and overload close status 1013 with a two-second physical transport deadline.",
                null));
        grid.add(featureCard("Per-message compression", "RFC 7692 enabled by default.", null));
        grid.add(featureCard("SPI lifecycle hooks", "Intercept group add/remove/publish operations.", null));
        grid.add(featureCard("Reactive", "receiveMessage() returns Uni<Void> for non-blocking flow.", null));
        content.add(grid);

        return buildSection(
                "WebSockets",
                "Real-time communication",
                "guiced.net:websockets — RFC 6455 with action-based routing and group management.",
                true,
                content);
    }

    private WaStack<?> buildClusteringCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);
        content.add(bodyText(
                "Adding guiced.net:hazelcast alone does not start a member or client. "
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
                        """));
        content.add(bodyText(
                "Membership ports and event-bus ports are separate. Use reachable bind and advertised addresses "
                        + "when nodes run on different hosts; these loopback values are for local examples. Add guiced.net:hazelcast "
                        + "and requires com.guicedee.guicedhazelcast. Keep one server annotation per assembled application. "
                        + "Cache-only applications use startLocal=true, clustered=false, and joinType=NONE.",
                "m"));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);
        grid.add(featureCard(
                "Lifecycle ownership",
                "Prepare Hazelcast before Vert.x without depending on a running event loop. Reuse one owned member; await Vert.x close before member shutdown. Failed joins and binds roll back startup.",
                null));
        grid.add(featureCard(
                "Options composition",
                "VertxConfigurator.options customizes shared VertxOptions before builder hooks. Preserve metrics, bind/advertised endpoints and pool sizes together.",
                null));
        grid.add(featureCard(
                "Owned JCache",
                "Injected clients/members, caching providers and annotation cache resolvers reuse lifecycle-owned resources rather than starting another instance.",
                null));
        grid.add(featureCard(
                "Readiness",
                "Require VertXPreStartup.ready() plus the application's configured member quorum when clustered. Unclustered readiness needs no peers. Membership checks include failure-detection delay.",
                null));
        content.add(grid);

        content.add(codeBlockWithTitle("JWebMP Angular STOMP — command and broadcast paths", """
                        SEND /toBus/incoming
                          -> application policy -> socket-owner local consumer
                          -> private reply on that connection's registered subscription
                          -> /toStomp/<guid>.SessionStorage and .LocalStorage on that connection

                        Public group publish /toStomp/<group>
                          -> event-bus cluster -> intended subscribers on every node
                        """));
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
        return buildSection(
                "Clustering & WebSocket Continuity",
                "Scale with explicit ownership",
                "Guiced Hazelcast lifecycle, JWebMP STOMP routing, bounded sockets and reconnect recovery.",
                true,
                content);
    }

    private WaStack<?> buildMessagingCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        // ── RabbitMQ ──
        var rabbitSection = new WaStack<>();
        rabbitSection.setGap(PageSize.Medium);
        rabbitSection.add(headingText("h3", "m", "RabbitMQ"));

        rabbitSection.add(codeBlockWithTitle("RabbitMQ — annotation-driven messaging", """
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
                        }"""));

        var rabbitFeatures = new WaGrid<>();
        rabbitFeatures.setMinColumnSize("14rem");
        rabbitFeatures.setGap(PageSize.Small);
        rabbitFeatures.add(featureCard(
                "Annotation-driven", "Connections, exchanges, queues, consumers all via annotations.", null));
        rabbitFeatures.add(featureCard("Auto-recovery", "Connection and channel recovery built in.", null));
        rabbitFeatures.add(featureCard("Vert.x native", "Uses Vert.x RabbitMQ client for non-blocking IO.", null));
        rabbitFeatures.add(
                featureCard("Env overrides", "Override host, port, credentials via environment variables.", null));
        rabbitSection.add(rabbitFeatures);
        content.add(rabbitSection);

        // ── Kafka ──
        var kafkaSection = new WaStack<>();
        kafkaSection.setGap(PageSize.Medium);
        kafkaSection.add(headingText("h3", "m", "Apache Kafka"));

        var kafkaIntro = bodyTextHtml(
                "Annotation-driven " + brandCode("Apache Kafka") + " integration built on the "
                        + brandCode("Vert.x Kafka Client") + ". "
                        + "Declare connections, topics, consumers, and publishers with annotations — everything is discovered at startup via ClassGraph, wired through Guice, and managed by Vert.x.",
                "m");
        kafkaIntro.setWaColorText("quiet");
        kafkaSection.add(kafkaIntro);

        kafkaSection.add(codeBlockWithTitle("Kafka — define a connection, consumer, and publisher", """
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
                        private KafkaTopicPublisher orderPublisher;"""));

        var kafkaFeatures = new WaGrid<>();
        kafkaFeatures.setMinColumnSize("14rem");
        kafkaFeatures.setGap(PageSize.Small);
        kafkaFeatures.add(featureCard(
                "Annotation-driven",
                "@KafkaConnectionOptions, @KafkaTopicDefinition, @KafkaTopicCreate — declare the entire topology.",
                null));
        kafkaFeatures.add(featureCard(
                "Auto-discovery",
                "KafkaPreStartup scans the classpath via ClassGraph to find all annotated declarations.",
                null));
        kafkaFeatures.add(featureCard(
                "Guice-managed",
                "Consumers bound as singletons. KafkaTopicPublisher instances injectable by @Named(\"topic-name\").",
                null));
        kafkaFeatures.add(featureCard(
                "Admin client",
                "Topics created at startup via KafkaAdminClient using @KafkaTopicCreate (repeatable).",
                null));
        kafkaFeatures.add(featureCard(
                "Worker threads",
                "@KafkaTopicOptions(worker = true) offloads message processing to the Vert.x worker pool.",
                null));
        kafkaFeatures.add(featureCard(
                "Call-scoped handling",
                "Each message is processed within a Guiced CallScoper transaction boundary.",
                null));
        kafkaFeatures.add(featureCard(
                "Env overrides",
                "KAFKA_{NAME}_{PROPERTY} for name-specific, KAFKA_{PROPERTY} for global fallback.",
                null));
        kafkaFeatures.add(featureCard(
                "Graceful shutdown",
                "All consumers, producers, and admin clients are closed on application shutdown.",
                null));
        kafkaSection.add(kafkaFeatures);
        content.add(kafkaSection);

        // ── IBM MQ ──
        var ibmmqSection = new WaStack<>();
        ibmmqSection.setGap(PageSize.Medium);
        ibmmqSection.add(headingText("h3", "m", "IBM MQ"));

        var ibmmqIntro = bodyTextHtml(
                "Annotation-driven " + brandCode("IBM MQ") + " integration using the IBM MQ JMS client. "
                        + "Define connections, queues, consumers, and publishers with annotations — auto-discovered and wired through Guice.",
                "m");
        ibmmqIntro.setWaColorText("quiet");
        ibmmqSection.add(ibmmqIntro);

        ibmmqSection.add(codeBlockWithTitle("IBM MQ — connection, consumer, and publisher", """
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
                        private IBMMQPublisher publisher;"""));

        var ibmmqFeatures = new WaGrid<>();
        ibmmqFeatures.setMinColumnSize("14rem");
        ibmmqFeatures.setGap(PageSize.Small);
        ibmmqFeatures.add(featureCard(
                "Annotation-driven",
                "@IBMMQConnectionOptions and @IBMMQQueueDefinition — declare connections and queues.",
                null));
        ibmmqFeatures.add(featureCard(
                "Auto-discovery",
                "Classpath scanning via ClassGraph finds all annotated connection and queue declarations.",
                null));
        ibmmqFeatures.add(featureCard(
                "Guice-managed", "Consumers and publishers are Guice-managed singletons, injectable by @Named.", null));
        ibmmqFeatures.add(featureCard(
                "Env overrides",
                "IBMMQ_{NAME}_{PROPERTY} for name-specific, IBMMQ_{PROPERTY} for global fallback.",
                null));
        ibmmqSection.add(ibmmqFeatures);
        content.add(ibmmqSection);

        return buildSection(
                "Messaging",
                "Event-driven architecture — RabbitMQ, Kafka, and IBM MQ",
                "guiced.net:rabbitmq · guiced.net:kafka · guiced.net:ibmmq — three messaging integrations, all annotation-driven.",
                false,
                content);
    }

    private WaStack<?> buildObservabilityCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("18rem");
        grid.setGap(PageSize.Medium);

        grid.add(featureCardWithCoordinate(
                "Health — /health",
                "@Liveness, @Readiness, @Startup checks. Configurable paths. 2-second timeout per check. "
                        + "Kubernetes probe-ready.",
                "guiced.net:health"));

        grid.add(featureCardWithCoordinate(
                "Metrics — Prometheus",
                "@Counted, @Timed, @Gauge annotations. Dropwizard Metrics backend. "
                        + "Prometheus scrape endpoint + Graphite reporting.",
                "guiced.net:metrics"));

        grid.add(featureCardWithCoordinate(
                "Telemetry — OTLP",
                "@Trace and @SpanAttribute for distributed tracing. OTLP export to Tempo, Jaeger. "
                        + "Uni-aware span completion. Log4j2 correlation.",
                "guiced.net:telemetry"));

        grid.add(featureCardWithCoordinate(
                "OpenAPI — /openapi.json",
                "OpenAPI 3.1 spec generated from JAX-RS annotations. " + "Swagger UI at /swagger/ with zero code.",
                "guiced.net:openapi"));

        content.add(grid);

        return buildSection(
                "Observability",
                "See everything, measure everything",
                "Health, Metrics, Telemetry, and OpenAPI — all discoverable and auto-registered.",
                true,
                content);
    }

    private WaStack<?> buildLoggingCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(featureCard(
                "CLOUD=true → JSON",
                "Set CLOUD=true and all console appenders switch to compact JSON layout. "
                        + "No log4j2.xml required — but if you already have one, it still works. "
                        + "This is a programmatic alternative configured in the GuiceContext static initializer.",
                null));

        grid.add(featureCard(
                "Highlighted local dev",
                "ANSI-highlighted patterns with colored log levels, fixed-width logger names, and thread IDs. "
                        + "When CLOUD is not set, this is the default.",
                null));

        grid.add(featureCard(
                "Stdout/Stderr split",
                "DEBUG and INFO go to stdout. WARN, ERROR, FATAL go to stderr. "
                        + "Containers capture them separately — no sidecar log shippers needed.",
                null));

        grid.add(featureCard(
                "Rolling file appenders",
                "LogUtils.addFileRollingLogger() creates daily/size-based rolling appenders. "
                        + "100 MB per file, 30 files retained. Skipped entirely in cloud mode.",
                null));

        grid.add(featureCard(
                "@InjectLogger",
                "Inject named Log4j2 loggers with @InjectLogger(\"name\"). "
                        + "No static fields, no LoggerFactory boilerplate. Wired by Log4JTypeListener.",
                null));

        grid.add(featureCard(
                "Log4JConfigurator SPI",
                "Implement Log4JConfigurator and register via ServiceLoader. "
                        + "Runs during static init — before any application code logs.",
                null));

        grid.add(featureCard(
                "Runtime layout switch",
                "GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON) switches all appenders "
                        + "between CURRENT, FIXED, HIGHLIGHT, and JSON at runtime. No restart.",
                null));

        grid.add(featureCard(
                "Log level via env vars",
                "LOG_LEVEL, GUICEDEE_LOG_LEVEL, guicedee.log.level, DEBUG=true, TRACE=true. "
                        + "All resolved at startup, overridable via env vars at deploy time.",
                null));

        grid.add(featureCard(
                "OpenTelemetry correlation",
                "When the telemetry module is present, log records are correlated with active trace spans "
                        + "and exported via OTLP alongside traces. Logs + traces in one view.",
                null));

        content.add(grid);

        content.add(codeBlockWithTitle("Cloud vs local logging — one env var", """
                        # Local: colorized, human-readable
                        [2026-03-06 14:23:01.123] [c.e.myservice.OrderService ] [vert.x-eventloop-0 ] [INFO ] - Order placed

                        # Cloud: CLOUD=true → structured JSON
                        {"instant":{"epochSecond":1741270981,"nanoOfSecond":123000000},
                         "thread":"vert.x-eventloop-0","level":"INFO",
                         "loggerName":"com.example.myservice.OrderService",
                         "message":"Order placed"}"""));

        return buildSection(
                "Logging",
                "Production-ready from day one",
                "CLOUD=true switches to JSON. Locally you get ANSI highlighting. Standard log4j2.xml and Log4j2 APIs still work — this is simply a more programmatic approach.",
                false,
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

        content.add(codeBlockWithTitle("Example: Telemetry configuration tiers", """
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
                            implements GuiceTelemetryRegistration {
                            // Full programmatic customization
                        }"""));

        var note = bodyText(
                "This three-tier pattern applies to every Guiced module: "
                        + "HTTP server, health, metrics, telemetry, persistence, RabbitMQ, Kafka, IBM MQ, and more. "
                        + "You only need MicroProfile Config properties files if you want "
                        + "@ConfigProperty injection — everything else works with annotations and env vars.",
                "m");
        note.setWaColorText("quiet");
        content.add(note);

        return buildSection(
                "Configuration",
                "Annotations → Env vars → SPI hooks",
                "guiced.net:config — MicroProfile Config via SmallRye.",
                false,
                content);
    }

    private WaStack<?> buildFaultToleranceCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(codeBlockWithTitle("Resilience patterns via annotations", """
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
                        }"""));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("12rem");
        grid.setGap(PageSize.Small);
        grid.add(featureCard("@Retry", "Automatic retry with configurable max retries and delay.", null));
        grid.add(featureCard("@CircuitBreaker", "Prevent cascading failures with circuit breaker pattern.", null));
        grid.add(featureCard("@Timeout", "Set maximum execution time for methods.", null));
        grid.add(featureCard("@Bulkhead", "Limit concurrent executions to protect resources.", null));
        grid.add(featureCard("@Fallback", "Provide alternative behavior when primary logic fails.", null));
        content.add(grid);

        return buildSection(
                "Fault Tolerance",
                "Production resilience, zero effort",
                "guiced.net:fault-tolerance — MicroProfile Fault Tolerance via Guice AOP.",
                true,
                content);
    }

    private WaStack<?> buildModularSdkPreview() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        var sdkGrid = new WaGrid<>();
        sdkGrid.setMinColumnSize("16rem");
        sdkGrid.setGap(PageSize.Small);
        sdkGrid.add(featureCard(
                "Firebase Admin",
                "guiced.net.services:firebase-admin exposes firebase.admin and groups the Google SDK dependency closure for Auth, Messaging and Firestore. Firebase can be used independently of Commercetools.",
                "2.6.0"));
        sdkGrid.add(featureCard(
                "Commercetools API and GraphQL client",
                "guiced.net.services:commercetools exposes commercetools.sdk.java.api, including GraphQL request/response models, RMF and HTTP integration. This supplies the commerce SDK client, not a GraphQL server.",
                "2.6.0"));
        sdkGrid.add(featureCard(
                "Shared dependencies and Jackson 3",
                "Commercetools uses external modular Netty, SLF4J, Bouncy Castle, Javassist, Commons, Failsafe, Java Money and Reactive Streams. Jackson 3 core/databind and shared annotations are external; its resolved graph contains no Jackson 2 core/databind. Firebase's private dependency closure is separate.",
                "Modular libraries"));
        sdkGrid.add(featureCard(
                "Zstd and Okio wrappers",
                "The zstd-jni artifact preserves com.github.luben.zstd_jni and native resources while correcting its descriptor. The okio artifact supplies the explicit okio module needed by Moneta, OkHttp and Kotlin. Both use the com.guicedee.modules.services group.",
                "Linkable dependency graph"));
        content.add(sdkGrid);
        content.add(bodyText(
                "Use the Guiced BOM to align wrapper versions; Versioner and StandaloneBOM manage upstream versions. These additions are prepared for 2.6.0 and have passed local application-linking checks. Publication is pending.",
                "m"));
        return buildSection(
                "Modular SDKs",
                "Firebase and commerce integrations",
                "In 2.6.0: grouped vendor SDKs with shared modular support libraries and SDK-scoped API documentation.",
                true,
                content);
    }

    private WaStack<?> buildJLinkCapability() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(featureCard(
                "JLink custom runtimes",
                "Every module is JPMS Level 3. Use the moditect-maven-plugin to build a trimmed "
                        + "JRE with only the modules you need. ~40-60 MB vs ~500 MB full JDK.",
                null));

        grid.add(featureCard(
                "JPackage native installers",
                "MSI on Windows, DEB/RPM on Linux, DMG on macOS. Wrap your JLink image into "
                        + "a native installer — zero JDK required by end users.",
                null));

        grid.add(featureCard(
                "Distroless Docker",
                "Copy the JLink image into a scratch or distroless base. No JDK layer, "
                        + "no package manager, no shell. Cloud Run, Kubernetes, ECS ready.",
                null));

        grid.add(featureCard(
                "~300 ms cold start",
                "JRT skips classpath scanning for JDK modules. Combined with Vert.x non-blocking boot "
                        + "and ClassGraph, REST services are ready in under 300 ms.",
                null));

        grid.add(featureCard(
                "50+ JPMS service wrappers",
                "Hibernate, Jackson, Vert.x, Netty, Log4j2 — all ship as proper JPMS modules. "
                        + "JLink resolves the entire dependency graph cleanly.",
                null));

        grid.add(featureCard(
                "CI/CD integration",
                "Build JLink images in CI, push to container registry. "
                        + "Terraform/Cloud Run/K8s reference JLink images — never fat JARs on generic JDKs.",
                null));

        content.add(grid);

        content.add(headingText("h3", "l", "Native examples on Linux"));
        content.add(bodyTextHtml(
                "The Guiced 2.7.0-SNAPSHOT examples catalog records Linux x86-64 native runs for 67 targets. "
                        + "For linked JVM delivery, 63 examples include the application in the runtime image and four use an external module launcher. "
                        + "The <a href=\"https://github.com/GuicedEE/Examples/issues/14#issuecomment-7377144842\">catalog results</a> link each target to its revision, fixtures and artifact hashes.", "m"));
        content.add(codeBlockWithTitle("Run Health/Basic from the Guiced Examples checkout", """
                python3 tools/native-image/build.py Health/Basic
                ./Health/Basic/target/native-image/health-basic-example
                # In a second terminal
                curl --fail http://localhost:8080/health/live""", "bash"));
        content.add(bodyTextHtml(
                "Use Maven 4, a GraalVM JDK 25 with native-image, and a native C toolchain. "
                        + "The <a href=\"https://github.com/GuicedEE/Examples/blob/4a5aef7811197a2cf2b4ca309f8d2de15b58909a/tools/native-image/README.md\">builder guide</a> lists prerequisites for services such as databases and message brokers.", "m"));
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

        content.add(codeBlockWithTitle("Dockerfile — distroless container", """
                        FROM gcr.io/distroless/base-nossl-debian12
                        COPY target/jlink-image /app/jrt
                        ENV CLOUD=true
                        ENTRYPOINT ["/app/jrt/bin/myservice"]"""));

        content.add(codeBlockWithTitle("Build, push, deploy", """
                        # Maven
                        mvn clean package

                        # — or Gradle —
                        gradle build

                        # Then containerize and ship
                        docker build -t my-service:latest .
                        docker push registry.example.com/my-service:latest"""));

        var jlinkNote = bodyTextHtml(
                "<strong>Tip:</strong> You can also run " + brandCode("jlink") + " directly: "
                        + brandCode(
                                "jlink --module-path target/libs --add-modules my.service --output target/jlink-image --strip-debug --no-header-files --no-man-pages")
                        + ". The moditect plugin simply wraps this into your build lifecycle.",
                "s");
        jlinkNote.setWaColorText("quiet");
        content.add(jlinkNote);

        var note = bodyText(
                "Every module declares 'provides' and 'uses' in module-info.java, "
                        + "so JLink resolves the full SPI graph. No reflection hacks, no runtime classpath surprises. "
                        + "What you declare is exactly what ships.",
                "s");
        note.setWaColorText("quiet");
        content.add(note);

        return buildSection(
                "JLink & Deployment",
                "Custom runtimes in minimal containers",
                "JPMS Level 3 enables JLink, JPackage, and distroless Docker — ship your app as a ~40 MB image.",
                false,
                content);
    }

    private static final Map<String, String> EXAMPLE_PATHS = Map.ofEntries(
            Map.entry("inject", "Inject/Basic"),
            Map.entry("vertx", "Vertx/Basic"),
            Map.entry("web", "Web/Basic"),
            Map.entry("rest", "Rest/Basic"),
            Map.entry("rest-client", "RestClient/Basic"),
            Map.entry("websockets", "WebSockets/Basic"),
            Map.entry("persistence", "Persistence/Basic"),
            Map.entry("persistence-mongodb", "Persistence/MongoDB"),
            Map.entry("persistence-cassandra", "Persistence/Cassandra"),
            Map.entry("rabbitmq", "RabbitMQ/Basic"),
            Map.entry("kafka", "Kafka/Basic"),
            Map.entry("ibmmq", "IBMMQ/Basic"),
            Map.entry("openapi", "OpenAPI/Server"),
            Map.entry("swagger-ui", "OpenAPI/SwaggerUI"),
            Map.entry("webservices", "WebServices/Basic"),
            Map.entry("cerial", "Cerial/Basic"),
            Map.entry("cdi", "CDI/Basic"),
            Map.entry("config", "Config/Basic"),
            Map.entry("telemetry", "Telemetry/Basic"),
            Map.entry("jwt", "JWT/Claims"),
            Map.entry("health", "Health/Basic"),
            Map.entry("metrics", "Metrics/Basic"),
            Map.entry("hazelcast", "Hazelcast/Client"),
            Map.entry("mailclient", "MailClient/Basic"),
            Map.entry("fault-tolerance", "FaultTolerance/Basic"),
            Map.entry("service-discovery", "ServiceDiscovery/Basic"),
            Map.entry("runtime-autoconfigure", "RuntimeAutoconfigure/Basic"));

    private WaStack<?> buildModuleCatalogSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var desc = bodyText("Every Guiced module in the catalog, with coordinates and descriptions.", "m");
        desc.setWaColorText("quiet");
        content.add(desc);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("24rem");
        grid.setGap(PageSize.Medium);

        ModuleCatalog.getModules().forEach(module -> {
            var details = new WaDetails<>();
            details.setSummary(module.getName());

            var detailContent = new WaStack<>();
            detailContent.setGap(PageSize.Small);

            var description = bodyText(module.getDescription(), "s");
            description.setWaColorText("quiet");
            detailContent.add(description);

            detailContent.add(
                    coordinateBlock(module.getGroupId() + ":" + module.getArtifactId() + ":" + module.getVersion()));

            // Action links row
            var actions = new WaCluster<>();
            actions.setGap(PageSize.ExtraSmall);

            // View Documentation button — opens readme dialog
            var docsBtn = new WaButton<>(escapeAngular("View Docs"), Variant.Brand);
            docsBtn.setAppearance(Appearance.Outlined);
            docsBtn.setSize(com.jwebmp.webawesome.components.Size.Small);
            docsBtn.addAttribute(
                    "(click)", "openReadme('" + module.getId() + "', '" + escapeAngular(module.getName()) + "')");
            actions.add(docsBtn);

            // Example link with tooltip
            var examplePath = EXAMPLE_PATHS.get(module.getId());
            if (examplePath != null) {
                actions.add(exampleHeaderIcon(examplePath));
            }

            detailContent.add(actions);

            details.add(detailContent);
            grid.add(details);
        });

        content.add(grid);

        // Module README dialog
        buildReadmeDialog();

        return buildSection(
                "Full module catalog",
                "All " + ModuleCatalog.getModules().size() + " modules at a glance",
                "Expandable entries with coordinates, documentation, and example links.",
                false,
                content);
    }

    private void buildReadmeDialog() {
        var dialog = new WaDialog<>("module-readme-dialog");
        dialog.setLabel("Module Documentation");
        dialog.setLightDismiss(true);
        dialog.setScrolling(true);
        dialog.addAttribute("[open]", "readmeDialogOpen");
        dialog.addAttribute("(wa-after-hide)", "readmeDialogOpen = false");
        dialog.addStyle("--width", "min(90vw, 72rem)");

        var dialogHeader = new DivSimple<>();
        dialogHeader.addAttribute("slot", "label");
        var headerCluster = new WaCluster<>();
        headerCluster.split();
        headerCluster.setGap(PageSize.Small);
        var titleSpan = new DivSimple<>();
        titleSpan.setText("{{readmeModuleTitle}}");
        headerCluster.add(titleSpan);

        var headerActions = new WaCluster<>();
        headerActions.setGap(PageSize.ExtraSmall);

        var repoIcon = new WaIcon<>("github");
        repoIcon.addAttribute("family", "brands");
        repoIcon.addStyle("font-size", "var(--wa-font-size-l)");

        var repoBtn = new WaButton<>();
        repoBtn.setVariant(Variant.Brand);
        repoBtn.setAppearance(Appearance.Plain);
        repoBtn.setSize(com.jwebmp.webawesome.components.Size.Small);
        repoBtn.addAttribute("href", "{{currentRepoUrl}}");
        repoBtn.addAttribute("target", "_blank");
        repoBtn.add(repoIcon);
        headerActions.add(repoBtn);
        headerActions.add(new WaTooltip<>(repoBtn).setText("View Repository").setPlacement(TooltipPlacement.Top));

        headerCluster.add(headerActions);
        dialogHeader.add(headerCluster);
        dialog.add(dialogHeader);

        var md = new Markdown<>();
        md.setLineNumbers(true);
        md.setEmoji(true);
        md.setMermaid(true);
        md.setClipboard(true);
        md.addAttribute("[src]", "readmeSrc");
        md.addClass("wa-body-s");
        dialog.add(md);

        add(dialog);
    }

    @Override
    public List<String> fields() {
        var f = new ArrayList<>(super.fields());
        f.add("readmeDialogOpen = false;");
        f.add("readmeModuleTitle = '';");
        f.add("readmeSrc = '';");
        f.add("currentRepoUrl = '';");
        f.add("""
                readmeUrls: Record<string, string> = {
                    'inject': 'https://raw.githubusercontent.com/GuicedEE/GuicedInjection/refs/heads/master/README.md',
                    'client': 'https://raw.githubusercontent.com/GuicedEE/Client/refs/heads/master/README.md',
                    'vertx': 'https://raw.githubusercontent.com/GuicedEE/Guiced-Vert.x/refs/heads/master/README.md',
                    'web': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxWeb/refs/heads/master/README.md',
                    'rest': 'https://raw.githubusercontent.com/GuicedEE/RestServices/refs/heads/master/README.md',
                    'rest-client': 'https://raw.githubusercontent.com/GuicedEE/Rest-Client/refs/heads/master/README.md',
                    'websockets': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxSockets/refs/heads/master/README.md',
                    'persistence': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxPersistence/refs/heads/master/README.md',
                    'representations': 'https://raw.githubusercontent.com/GuicedEE/Representations/refs/heads/master/README.md',
                    'health': 'https://raw.githubusercontent.com/GuicedEE/Health/refs/heads/master/README.md',
                    'metrics': 'https://raw.githubusercontent.com/GuicedEE/Metrics/refs/heads/master/README.md',
                    'telemetry': 'https://raw.githubusercontent.com/GuicedEE/GuicedTelemetry/refs/heads/master/README.md',
                    'fault-tolerance': 'https://raw.githubusercontent.com/GuicedEE/FaultTolerance/refs/heads/master/README.md',
                    'config': 'https://raw.githubusercontent.com/GuicedEE/microprofile-config/refs/heads/master/README.md',
                    'rabbitmq': 'https://raw.githubusercontent.com/GuicedEE/GuicedRabbit/refs/heads/master/README.md',
                    'kafka': 'https://raw.githubusercontent.com/GuicedEE/GuicedKafka/refs/heads/master/README.md',
                    'ibmmq': 'https://raw.githubusercontent.com/GuicedEE/GuicedIBMMQ/refs/heads/master/README.md',
                    'openapi': 'https://raw.githubusercontent.com/GuicedEE/OpenAPI/refs/heads/master/README.md',
                    'swagger-ui': 'https://raw.githubusercontent.com/GuicedEE/SwaggerUI/refs/heads/master/README.md',
                    'webservices': 'https://raw.githubusercontent.com/GedMarc/Guiced-WebServices/refs/heads/master/README.md',
                    'cerial': 'https://raw.githubusercontent.com/GedMarc/GuicedCerial/refs/heads/master/README.md',
                    'cdi': 'https://raw.githubusercontent.com/GuicedEE/GuicedCDI/refs/heads/master/README.md',
                    'jwt': 'https://raw.githubusercontent.com/GuicedEE/JWT/refs/heads/master/README.md',
                    'graphql': 'https://raw.githubusercontent.com/GuicedEE/GraphQL/refs/heads/master/README.md',
                    'service-discovery': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxServiceDiscovery/refs/heads/master/README.md',
                    'runtime-autoconfigure': 'https://raw.githubusercontent.com/GuicedEE/RuntimeAutoconfigure/refs/heads/master/README.md'
                };
                """);
        return f;
    }

    @Override
    public List<String> methods() {
        var m = new ArrayList<>(super.methods());
        m.add("""
                openReadme(moduleId: string, title: string) {
                    this.readmeModuleTitle = title;
                    this.readmeSrc = this.readmeUrls[moduleId] || '';
                    const raw = this.readmeUrls[moduleId] || '';
                    const match = raw.match(/raw\\.githubusercontent\\.com\\/([^\\/]+\\/[^\\/]+)/);
                    this.currentRepoUrl = match ? 'https://github.com/' + match[1] : '';
                    this.readmeDialogOpen = true;
                }
                """);
        return m;
    }
}
