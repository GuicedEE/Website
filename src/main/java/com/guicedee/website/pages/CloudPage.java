package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.Span;
import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.details.WaDetails;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.timeline.WaTimeline;
import com.jwebmp.webawesome.components.timeline.WaTimelineItem;

/**
 * Cloud integration page — covers service registry, runtime autoconfigure,
 * health monitoring, multi-cloud support, and rest-client integration.
 */
@NgComponent("guicedee-cloud")
@NgRoutable(path = "cloud")
public class CloudPage extends WebsitePage<CloudPage> implements INgComponent<CloudPage> {
    public CloudPage() {
        renderCloud();
    }

    private void renderCloud() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.Large);
        layout.addClass("platform-guide indexed-guide chapter-guide cloud-guide");
        getMain().add(layout);

        var banner = new WaCard<>();
        banner.setAppearance(Appearance.Filled);
        banner.addClass("page-intro-banner");
        var intro = new WaStack<>();
        intro.setGap(PageSize.Small);
        intro.add(homeHeading("Cloud & Service Registry", FontAwesomeSharpDuotoneIcons.cloud));
        intro.add(headingText("h2", "l", "Connect services by name"));
        intro.add(bodyText("Register a peer, resolve its address and check its health before sending traffic. Open a card for an example and the dependencies to add after importing the GuicedEE BOM.", "m"));
        banner.add(intro);
        layout.add(banner);

        addChapters(layout,
                new Topic("Registry overview", buildArchitecture(), buildPlatforms()),
                new Topic("Project setup", buildInstallation(), buildDeclaration()),
                new Topic("Configuration", buildConfiguration()),
                new Topic("Client calls", buildResolution(), buildRestClient()),
                new Topic("Registry providers", buildSpi()),
                new Topic("Consul", buildConsul()),
                new Topic("OpenAPI", buildOpenapi()),
                new Topic("GraphQL gateway", buildGraphqlGateway()),
                new Topic("Health checks", buildHealth()),
                new Topic("Retry intervals", buildBackoff()),
                new Topic("Downstream readiness", buildDownstreamHealth()),
                new Topic("Status events", buildStatusEvents()),
                new Topic("Shutdown", buildShutdown(), buildReadyToBuild()));
    }

    @Override
    protected WaDetails<?> pageDetails(String summary) {
        var details = super.pageDetails(summary);
        details.setOpen(true);
        return details;
    }

    private WaCard<?> cloudCard(String title, String bodyHtml, String explanation,
                                UsageSample sample, String... dependencies) {
        var heading = headingText("h3", "m", title);
        if (title.startsWith("@")) heading.setText(brandCode(title));
        if (title.equals("DEGRADED = Healthy")) heading.setText(brandCode("DEGRADED") + " = Healthy");
        // Give long environment names a natural break point on narrow cards.
        return withUsage(featureCardHtml(heading, bodyHtml.replace("_", "_<wbr>"), null), title, explanation, sample,
                moduleDependencies(dependencies));
    }

    private WaStack<?> buildArchitecture() {
        var content = new WaStack<>();
        var flow = new WaTimeline<>()
                .setLabel("Service registry lifecycle")
                .setOrientation(WaTimeline.Orientation.Vertical)
                .setIconMarkerSize("2rem");
        flow.addItem(lifecycleStep(1, "**Detect the platform.** `RuntimeAutoConfigurePreStartup` reads the environment and deployment metadata at `MIN + 50`."));
        flow.addItem(lifecycleStep(2, "**Register peers.** `ServiceRegistryPreStartup` runs at `MIN + 150`. It scans `@RegisteredService` declarations, builds URLs, registers aliases and loads `IServiceRegistryProvider` implementations."));
        flow.addItem(lifecycleStep(3, "**Check health.** `ServiceRegistryPostStartup` schedules probes through the Vert.x `WebClient` at `MIN + 700`. Status changes notify listeners and repeated failures slow the probes."));
        flow.addItem(lifecycleStep(4, "**Shut down.** `ServiceRegistryPreDestroy` marks local self entries as `DOWN` and closes the health client."));
        content.add(flow);
        content.add(richText("With `registerSelf` enabled, runtime detection can add this process to its local registry. To publish a service to other processes, use a shared catalog such as [Consul](/cloud#consul).", "m"));
        return guideStep("architecture", "find-how-it-works",
                "Follow a service from startup to shutdown",
                "The registry stores services in the current JVM. Declare known peers or load them through a provider. A DNS suffix supplies the rest of the address for a known name.", content);
    }

    private WaTimelineItem<?> lifecycleStep(int number, String description) {
        var item = new WaTimelineItem<>();
        item.setVariant(Variant.Brand);
        item.addIcon(new Span<>().setText(Integer.toString(number)));
        item.add(richText(description, "m"));
        return item;
    }

    private WaStack<?> buildPlatforms() {
        var content = new WaStack<>();
        var grid = grid(3);
        grid.add(cloudCard("Azure Container Apps",
                "Use " + brandCode("CONTAINER_APP_ENV_DNS_SUFFIX") + " for sibling URLs and " + brandCode("runtime-autoconfigure") + " for revision and replica metadata.",
                "Inspect the environment supplied to the running container. The registry combines a known service name with the suffix.",
                fixedUsage("printenv CONTAINER_APP_NAME\nprintenv CONTAINER_APP_ENV_DNS_SUFFIX", "bash"),
                "com.guicedee:service-registry", "com.guicedee:runtime-autoconfigure"));
        grid.add(cloudCard("Kubernetes",
                "Declare the cluster DNS address with " + brandCode("@RegisteredService") + " or load a catalog through " + brandCode("IServiceRegistryProvider") + ".",
                "Replace the namespace and port with those of the Kubernetes Service.",
                fixedUsage("@RegisteredService(name = \"orders\",\n    url = \"http://orders.shop.svc.cluster.local:8080\")\npackage com.example.gateway;", "package"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Bare Metal / Custom",
                "Use a " + brandCode("${MY_URL}") + " placeholder or call " + brandCode("ServiceRegistry.register()") + " during application startup.",
                "Register a known internal endpoint before clients request it.",
                sourceUsage("ServiceRegistry.register(\"orders\", \"https://orders.example.com\");",
                        "ServiceRegistry.register(\"orders\", \"https://orders.example.com\")"),
                "com.guicedee:service-registry"));
        content.add(grid);
        return guideStep("platforms", "find-platform-auto-detection",
                "Choose how to locate services",
                "Set an explicit `url` when you know the address. Otherwise, supply a DNS suffix so the registry can construct URLs at startup.", content);
    }

    private WaStack<?> buildInstallation() {
        var content = new WaStack<>();
        var dependencies = pageDetails("Add the registry and REST client dependencies");
        dependencies.addClass("code-details");
        dependencies.add(moduleDependencies("com.guicedee:service-registry", "com.guicedee:rest-client").content());
        content.add(dependencies);
        content.add(moduleExample("module-info.java", """
                module my.app {
                    requires com.guicedee.service.registry;
                    requires com.guicedee.rest.client; // Optional for outbound calls
                }"""));
        return guideStep("installation", "find-getting-started",
                "Add the service registry",
                "Import the GuicedEE BOM first. Add the registry to the application and include the REST client if it calls other services by name.", content);
    }

    private WaStack<?> buildDeclaration() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Register known peers in package-info.java", """
                @ServiceRegistryOptions(healthCheckInterval = 30, healthPath = "/health/ready")
                @RegisteredService(name = "jwebmp-website",
                    aliases = {"jwebmp", "jwebswing"},
                    externalUrls = {"https://jwebmp.com", "https://jwebswing.com"},
                    kubernetesUrl = "http://jwebmp-website.default.svc.cluster.local")
                @RegisteredService(name = "payment-service",
                    url = "${PAYMENT_URL}",
                    healthPath = "/status")
                @RegisteredService(name = "hello-service",
                    url = "http://hello-service.myns.svc.cluster.local",
                    healthPath = "/healthz")
                package com.myapp;""", "java"));
        content.add(richText("An explicit `healthPath` overrides the registry default. Use `healthUrl` if a peer exposes health on a separate listener.", "m"));
        return guideStep("declaration", "find-declaring-services",
                "Declare services and aliases",
                "Keep package annotations in `src/main/java/package-info.java` for both languages. Supply `PAYMENT_URL` at deployment time and a DNS suffix for any peer without an explicit URL.", content);
    }

    private WaStack<?> buildConfiguration() {
        var content = new WaStack<>();
        var grid = grid(3);
        grid.add(cloudCard("@ServiceRegistryOptions",
                "The defaults are " + brandCode("healthCheckInterval = 30") + " seconds, " + brandCode("healthCheckTimeout = 5000") + " ms, " + brandCode("healthPath = \"/health/ready\"") + ", " + brandCode("registerSelf = true") + ", " + brandCode("useHttps = true") + " and " + brandCode("defaultPort = 0") + ".",
                "Set the polling interval and timeout independently. Set the interval to zero to disable periodic checks.",
                fixedUsage("@ServiceRegistryOptions(healthCheckInterval = 15,\n    healthCheckTimeout = 3000, registerSelf = true)\npackage com.example.gateway;", "package"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("@RegisteredService",
                "Give each service a " + brandCode("name") + ". Add " + brandCode("aliases") + ", " + brandCode("externalUrls") + " or " + brandCode("kubernetesUrl") + " for other callers. Use " + brandCode("openApiPath") + " and " + brandCode("graphqlPath") + " to advertise API endpoints.",
                "Resolve the orders API through either its canonical name or the shop alias.",
                fixedUsage("@RegisteredService(name = \"orders\", aliases = {\"shop\"},\n    url = \"https://orders.internal\", healthPath = \"/status\",\n    externalUrls = {\"https://orders.example.com\"})\npackage com.example.gateway;", "package"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Environment Variables",
                "Use " + brandCode("CONTAINER_APP_ENV_DNS_SUFFIX") + " on Azure and " + brandCode("SERVICE_REGISTRY_DNS_SUFFIX") + " as a fallback. URL fields accept " + brandCode("${VAR}") + " placeholders.",
                "Supply the shared suffix for known names and the payment URL referenced by the declaration.",
                fixedUsage("SERVICE_REGISTRY_DNS_SUFFIX=internal.example.com\nPAYMENT_URL=https://payments.example.com", "properties"),
                "com.guicedee:service-registry"));
        content.add(grid);
        return guideStep("configuration", "find-configuration-reference",
                "Set defaults and override individual services",
                "Use `@ServiceRegistryOptions` for shared settings. Set service-specific addresses and health paths on each `@RegisteredService`.", content);
    }

    private WaStack<?> buildResolution() {
        var content = new WaStack<>();
        content.add(sourceExample("Resolve the registered website and its aliases", """
                // Internal URL (auto-constructed or explicit)
                String url = ServiceRegistry.url("jwebmp-website");
                // → https://jwebmp-website.whitegrass-2e17714c.ukwest.azurecontainerapps.io

                // Alias resolution
                String alias = ServiceRegistry.url("jwebmp");  // same result

                // External/public URL (custom domains)
                String ext = ServiceRegistry.externalUrl("jwebmp-website");
                // → https://jwebmp.com

                // Multiple external URLs
                List<String> exts = ServiceRegistry.externalUrls("jwebmp-website");
                // → [https://jwebmp.com, https://jwebswing.com]

                // Kubernetes internal cluster URL
                String k8s = ServiceRegistry.kubernetesUrl("jwebmp-website");
                // → http://jwebmp-website.default.svc.cluster.local

                // Health-aware resolution (empty if service is DOWN)
                Optional<String> healthy = ServiceRegistry.healthyUrl("jwebmp-website");

                // registry: prefix for programmatic resolution
                String resolved = ServiceRegistry.resolve("registry:jwebmp-website");""", """
                // Internal URL (auto-constructed or explicit)
                val url = ServiceRegistry.url("jwebmp-website")
                // → https://jwebmp-website.whitegrass-2e17714c.ukwest.azurecontainerapps.io

                // Alias resolution
                val alias = ServiceRegistry.url("jwebmp")  // same result

                // External/public URL (custom domains)
                val ext = ServiceRegistry.externalUrl("jwebmp-website")
                // → https://jwebmp.com

                // Multiple external URLs
                val exts = ServiceRegistry.externalUrls("jwebmp-website")
                // → [https://jwebmp.com, https://jwebswing.com]

                // Kubernetes internal cluster URL
                val k8s = ServiceRegistry.kubernetesUrl("jwebmp-website")
                // → http://jwebmp-website.default.svc.cluster.local

                // Health-aware resolution (empty if service is DOWN)
                val healthy = ServiceRegistry.healthyUrl("jwebmp-website")

                // registry: prefix for programmatic resolution
                val resolved = ServiceRegistry.resolve("registry:jwebmp-website")"""));
        return guideStep("resolution", "find-url-resolution",
                "Resolve a service by name",
                "Choose the internal, public or Kubernetes URL for the caller. The public and Kubernetes lookups fall back to the internal URL when no override is set.", content);
    }

    private WaStack<?> buildRestClient() {
        var content = new WaStack<>();
        content.add(sourceExample("Compare the three endpoint formats", """
                // 1. Explicit registry: prefix
                @Endpoint(url = "registry:jwebmp-website")
                @Named("registry-api")
                private RestClient<Void, Response> registryClient;

                // 2. Bare service name (auto-detected)
                @Endpoint(url = "jwebmp-website")
                @Named("jwebmp-api")
                private RestClient<Void, Response> namedClient;

                // 3. Full URL (passes through unchanged)
                @Endpoint(url = "https://api.example.com/v1")
                @Named("example-api")
                private RestClient<Void, Response> externalClient;""", """
                // 1. Explicit registry: prefix
                @Endpoint(url = "registry:jwebmp-website")
                @Named("registry-api")
                lateinit var registryClient: RestClient<Void, Response>

                // 2. Bare service name (auto-detected)
                @Endpoint(url = "jwebmp-website")
                @Named("jwebmp-api")
                lateinit var namedClient: RestClient<Void, Response>

                // 3. Full URL (passes through unchanged)
                @Endpoint(url = "https://api.example.com/v1")
                @Named("example-api")
                lateinit var externalClient: RestClient<Void, Response>"""));
        content.add(richText("The client checks for the registry at runtime. Without it, supply a complete URL.", "m"));
        return guideStep("rest-client", "find-rest-client-integration",
                "Call a peer through the REST client",
                "With `service-registry` available, `@Endpoint` accepts a `registry:` prefix or a bare service name. A full URL passes through unchanged.", content);
    }

    private WaStack<?> buildSpi() {
        var content = new WaStack<>();
        content.add(sourceExample("Implement a catalog provider", """
                public class AzureCatalogProvider implements IServiceRegistryProvider<AzureCatalogProvider> {
                    @Override
                    public List<ServiceEntry> discover() {
                        // Example catalog entry
                        return List.of(new ServiceEntry("my-api", "https://my-api.azurecontainerapps.io",
                            "/health/ready", ServiceStatus.UNKNOWN, Instant.now(), Map.of()));
                    }

                    @Override
                    public String providerId() { return "azure-catalog"; }
                }""", """
                class AzureCatalogProvider : IServiceRegistryProvider<AzureCatalogProvider> {
                    override fun discover(): List<ServiceEntry> {
                        // Example catalog entry
                        return listOf(ServiceEntry("my-api", "https://my-api.azurecontainerapps.io",
                            "/health/ready", ServiceStatus.UNKNOWN, Instant.now(), emptyMap()))
                    }

                    override fun providerId(): String { return "azure-catalog" }
                }"""));
        content.add(codeBlockWithTitle("Register the provider in module-info.java", """
                provides IServiceRegistryProvider with AzureCatalogProvider;""", "jpms"));
        return guideStep("spi", "find-spi-extension-points",
                "Load a catalog through the provider SPI",
                "Implement `IServiceRegistryProvider` to supply entries from an external catalog at startup. Replace the sample entry with data from your catalog.", content);
    }

    private WaStack<?> buildConsul() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Configure the agent and resolver in package-info.java", """
                @ConsulOptions(host = "consul.internal", port = 8500,
                    token = "${CONSUL_TOKEN}", registerService = true,
                    serviceName = "my-api", servicePort = 8080,
                    healthPath = "/health/ready", healthInterval = "10s",
                    deregisterAfter = "1m")
                @ServiceResolverOptions(value = "my-resolver", type = "consul")
                package com.myapp;""", "java"));
        content.add(moduleExample("module-info.java", """
                module my.app {
                    requires com.guicedee.consul;
                    requires com.guicedee.consul.resolver;
                }"""));
        var grid = grid(2);
        grid.add(cloudCard("Auto-Registration",
                "Set " + brandCode("registerService = true") + " to register on startup. The Consul integration deregisters the instance during shutdown.",
                "Choose the service port and health endpoint reachable from the Consul agent.",
                fixedUsage("@ConsulOptions(registerService = true, serviceName = \"orders\",\n    servicePort = 8080, healthPath = \"/health/ready\")\npackage com.example.gateway;", "package"),
                "com.guicedee:consul"));
        grid.add(cloudCard("ACL Token Support",
                "Read the Consul ACL token from " + brandCode("CONSUL_TOKEN") + " through the " + brandCode("token") + " setting.",
                "Inject the secret through the deployment environment. Keep the placeholder in source control.",
                fixedUsage("@ConsulOptions(token = \"${CONSUL_TOKEN}\")\npackage com.example.gateway;", "package"),
                "com.guicedee:consul"));
        grid.add(cloudCard("Address Resolution",
                "The " + brandCode("consul-service-resolver") + " implementation of " + brandCode("IServiceResolverProvider") + " selects healthy instances from Consul.",
                "Select the Consul backend for the named resolver.",
                fixedUsage("@ServiceResolverOptions(value = \"orders\", type = \"consul\")\npackage com.example.gateway;", "package"),
                "com.guicedee:service-discovery", "com.guicedee:consul-service-resolver"));
        grid.add(cloudCard("Environment Override",
                "Override " + brandCode("@ConsulOptions") + " with " + brandCode("CONSUL_{NAME}_{PROPERTY}") + " or use " + brandCode("CONSUL_{PROPERTY}") + " for shared defaults.",
                "Use the shared host for all connections and override it for the orders connection.",
                fixedUsage("CONSUL_HOST=consul.internal\nCONSUL_PORT=8500\nCONSUL_ORDERS_HOST=orders-consul.internal", "properties"),
                "com.guicedee:consul"));
        content.add(grid);
        return guideStep("consul", "find-consul-integration",
                "Publish services to Consul",
                "Use `@ConsulOptions` to register this process with a Consul agent. Add a resolver when clients need to select a healthy instance.", content);
    }

    private WaStack<?> buildOpenapi() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Advertise the specification in package-info.java", """
                @RegisteredService(name = "order-service",
                    openApiPath = "/openapi.json",
                    openApiEnvironments = {"dev", "int", "prod"})
                @RegisteredService(name = "payment-service",
                    openApiPath = "/openapi.json",
                    openApiEnvironments = {"dev", "int"})
                package com.myapp;""", "java"));
        content.add(sourceExample("List OpenAPI URLs for development", """
                // Programmatic access to all OpenAPI endpoints for current environment
                Map<String, String> specs = ServiceRegistry.allOpenApiUrls("dev");
                // → {order-service=https://order-service.../openapi.json,
                //    payment-service=https://payment-service.../openapi.json}""", """
                // Programmatic access to all OpenAPI endpoints for current environment
                val specs = ServiceRegistry.allOpenApiUrls("dev")
                // → {order-service=https://order-service.../openapi.json,
                //    payment-service=https://payment-service.../openapi.json}"""));
        content.add(richText("Check `ServiceRegistry.healthyUrl(name)` when the gateway should skip unavailable peers. The environment filter alone selects advertised documents.", "m"));
        return guideStep("openapi", "find-openapi-spec-merge",
                "Collect OpenAPI documents",
                "Advertise `openApiPath` on each peer and restrict publication with `openApiEnvironments`. Resolve the document URLs for the target environment before merging the specifications.", content);
    }

    private WaStack<?> buildGraphqlGateway() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Declare remote schemas in package-info.java", """
                // Declare a service with a GraphQL endpoint
                @RegisteredService(name = "order-service",
                    graphqlPath = "/graphql",
                    graphqlEnvironments = {"dev", "int", "prod"})
                @RegisteredService(name = "inventory-service",
                    graphqlPath = "/graphql",
                    graphqlEnvironments = {"dev", "int"})
                package com.myapp;""", "java"));
        content.add(codeBlockWithTitle("Enable the development gateway", """
                GRAPHQL_GATEWAY_ENABLED=true
                GRAPHQL_GATEWAY_ENVIRONMENT=dev
                GRAPHQL_GATEWAY_TIMEOUT_MS=10000""", "properties"));
        var grid = grid(2);
        grid.add(cloudCard("Schema Stitching",
                "The gateway introspects remote " + brandCode("/graphql") + " endpoints and merges their schema definitions with the local schema.",
                "List the endpoints advertised for development before starting introspection.",
                sourceUsage("var result = ServiceRegistry.allGraphQLUrls(\"dev\");",
                        "val result = ServiceRegistry.allGraphQLUrls(\"dev\")"),
                "com.guicedee:graphql", "com.guicedee:service-registry"));
        grid.add(cloudCard("Proxy Data Fetchers",
                "The gateway uses " + brandCode("WebClient") + " to forward remote fields to the service that owns them.",
                "Query the gateway from a terminal. Substitute a field exposed by your remote service.",
                fixedUsage("curl --fail http://localhost:8080/graphql \\\n  -H \"Content-Type: application/json\" \\\n  -d '{\"query\":\"{ orders { id } }\"}'", "bash"),
                "com.guicedee:graphql", "com.guicedee:service-registry"));
        grid.add(cloudCard("Environment Filtering",
                "Limit a schema to " + brandCode("dev") + " and " + brandCode("int") + " with " + brandCode("graphqlEnvironments") + ". Set " + brandCode("GRAPHQL_GATEWAY_ENVIRONMENT") + " on the aggregator.",
                "Advertise this service only in development and integration.",
                fixedUsage("@RegisteredService(name = \"inventory-service\",\n    graphqlPath = \"/graphql\", graphqlEnvironments = {\"dev\", \"int\"})\npackage com.example.gateway;", "package"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Health-Aware",
                "A remote schema is eligible when " + brandCode("ServiceEntry.isHealthy()") + " reports " + brandCode("UP") + " or " + brandCode("DEGRADED") + ".",
                "Check the service before using its advertised schema URL.",
                sourceUsage("var result = ServiceRegistry.healthyUrl(\"inventory-service\");",
                        "val result = ServiceRegistry.healthyUrl(\"inventory-service\")"),
                "com.guicedee:service-registry"));
        content.add(grid);
        var flow = richText("""
                1. **Discover schemas.** Query the `/graphql` endpoints advertised by the order and inventory services.
                2. **Merge types.** Combine the remote definitions with the gateway’s local schema and expose one `/graphql` endpoint.
                3. **Route a query.** The gateway resolves local fields itself and forwards remote fields to their owning service.
                """, "m");
        flow.addClass("cloud-flow");
        content.add(flow);
        return guideStep("graphql-gateway", "find-graphql-schema-stitching",
                "Combine GraphQL schemas",
                "Enable the gateway on the aggregator with `service-registry` and `vertx-web-client` available. Local schema providers take priority over remote definitions.", content);
    }

    private WaStack<?> buildHealth() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Configure health checks in package-info.java", """
                @ServiceRegistryOptions(
                    healthCheckInterval = 30,     // seconds (0 = disabled)
                    healthPath = "/health/ready",  // default for services without their own
                    healthCheckTimeout = 5000      // ms
                )

                // Per-service health path override:
                @RegisteredService(name = "legacy-app", healthPath = "/status")
                @RegisteredService(name = "k8s-service", healthPath = "/healthz")
                @RegisteredService(name = "standard-service")  // uses default /health/ready
                package com.myapp;""", "java"));
        var grid = grid(3);
        grid.add(cloudCard("Per-Service Health Paths",
                "Set " + brandCode("healthPath") + " to override " + brandCode("/health/ready") + " for an individual peer. Use " + brandCode("healthUrl") + " for a separate listener.",
                "Keep the normal service URL for requests and send probes to a dedicated management port.",
                fixedUsage("@RegisteredService(name = \"orders\", url = \"https://orders.internal\",\n    healthUrl = \"https://orders.internal:9443/health/ready\")\npackage com.example.gateway;", "package"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Status States",
                "Inspect " + brandCode("UP") + ", " + brandCode("DOWN") + ", " + brandCode("DEGRADED") + " or " + brandCode("UNKNOWN") + " alongside the last probe time in " + brandCode("lastChecked()") + ".",
                "Read the current status and timestamp together from the same registry entry.",
                sourceUsage("ServiceRegistry.get(\"orders\").ifPresent(entry ->\n    System.out.println(entry.status() + \" at \" + entry.lastChecked()));",
                        "ServiceRegistry.get(\"orders\").ifPresent { entry ->\n    println(\"${entry.status()} at ${entry.lastChecked()}\")\n}"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Health-Aware Resolution",
                "Use " + brandCode("ServiceRegistry.healthyUrl()") + " to skip missing peers and entries marked " + brandCode("DOWN") + " or " + brandCode("UNKNOWN") + ".",
                "Resolve the payment endpoint only when it is healthy enough to accept calls.",
                sourceUsage("var result = ServiceRegistry.healthyUrl(\"payment-service\");",
                        "val result = ServiceRegistry.healthyUrl(\"payment-service\")"),
                "com.guicedee:service-registry"));
        content.add(grid);
        return guideStep("health", "find-health-monitoring",
                "Set health endpoints and timeouts",
                "The registry checks each peer with an HTTP GET and skips local self entries. The interval uses seconds and the timeout uses milliseconds.", content);
    }

    private WaStack<?> buildBackoff() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Probe delays for a 30-second base interval", """
                # Consecutive failures → next probe delay
                # 1 → 30 s      2 → 60 s      3 → 120 s
                # 4 → 240 s     5 → 480 s     6 or more → 960 s""", "properties"));
        var grid = grid(2);
        grid.add(cloudCard("Reduced Load",
                "Repeated failures reduce the polling rate for " + brandCode("DOWN") + " peers. Set the base interval with " + brandCode("healthCheckInterval") + ".",
                "With a 15-second base, the first retry waits 15 seconds and the second waits 30 seconds.",
                fixedUsage("@ServiceRegistryOptions(healthCheckInterval = 15)\npackage com.example.gateway;", "package"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Instant Recovery",
                "The next successful probe clears backoff. Check " + brandCode("healthyUrl()") + " before resuming calls.",
                "Route to the peer again when its health permits it.",
                sourceUsage("ServiceRegistry.healthyUrl(\"orders\").ifPresent(this::resumeCalls);",
                        "ServiceRegistry.healthyUrl(\"orders\").ifPresent { resumeCalls(it) }"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Bounded Maximum",
                "The maximum delay is " + brandCode("32 × healthCheckInterval") + ". At the default interval this is " + brandCode("960") + " seconds.",
                "Calculate the maximum delay in seconds for a 30-second base interval.",
                sourceUsage("int baseSeconds = 30;\nint maxDelaySeconds = 32 * baseSeconds;",
                        "val baseSeconds = 30\nval maxDelaySeconds = 32 * baseSeconds"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Per-Service Tracking",
                "Each peer has its own retry counter. Compare " + brandCode("lastChecked()") + " timestamps to see when each service was probed.",
                "Print the last probe time for each registered peer.",
                sourceUsage("ServiceRegistry.all().forEach((name, entry) ->\n    System.out.println(name + \": \" + entry.lastChecked()));",
                        "ServiceRegistry.all().forEach { (name, entry) ->\n    println(\"$name: ${entry.lastChecked()}\")\n}"),
                "com.guicedee:service-registry"));
        content.add(grid);
        return guideStep("backoff", "find-exponential-backoff",
                "Understand health check backoff",
                "After the first failure, the next probe runs at the normal interval. Each further consecutive failure doubles the delay until it reaches 32 intervals.", content);
    }

    private WaStack<?> buildDownstreamHealth() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Enable the downstream check", """
                HEALTH_DOWNSTREAM_ENABLED=true""", "properties"));
        var grid = grid(2);
        grid.add(cloudCard("Readiness Only",
                "Use " + brandCode("/health/ready") + " for traffic routing. Keep " + brandCode("/health/live") + " independent of downstream availability.",
                "Compare readiness and liveness after a peer becomes unavailable.",
                fixedUsage("curl -i http://localhost:8080/health/ready\ncurl -i http://localhost:8080/health/live", "bash"),
                "com.guicedee:health", "com.guicedee:service-registry"));
        grid.add(cloudCard("Optional Activation",
                "The check defaults to enabled. Set " + brandCode("HEALTH_DOWNSTREAM_ENABLED=false") + " to disable downstream aggregation.",
                "Disable the optional check in a deployment that manages peer health separately.",
                fixedUsage("HEALTH_DOWNSTREAM_ENABLED=false", "properties"),
                "com.guicedee:health", "com.guicedee:service-registry"));
        grid.add(cloudCard("Per-Service Detail",
                "The " + brandCode("downstream-services") + " check includes peer statuses and aggregate " + brandCode("total") + ", " + brandCode("up") + " and " + brandCode("down") + " counts.",
                "Extract the downstream check from the JSON response using jq.",
                fixedUsage("curl -sS http://localhost:8080/health/ready | \\\n  jq '.checks[] | select(.name == \"downstream-services\")'", "bash"),
                "com.guicedee:health", "com.guicedee:service-registry"));
        grid.add(cloudCard("DEGRADED = Healthy",
                "The aggregate counts " + brandCode("DEGRADED") + " and " + brandCode("UP") + " as healthy. A peer marked " + brandCode("DOWN") + " or " + brandCode("UNKNOWN") + " fails readiness.",
                "If an operation requires strictly UP, filter its registry entry explicitly.",
                sourceUsage("var ready = ServiceRegistry.get(\"orders\")\n    .filter(entry -> entry.status() == ServiceStatus.UP);",
                        "val ready = ServiceRegistry.get(\"orders\")\n    .filter { it.status() == ServiceStatus.UP }"),
                "com.guicedee:service-registry"));
        content.add(grid);
        var response = pageDetails("Inspect a sample readiness response");
        response.addClass("code-details");
        response.setOpen(false);
        response.add(codeBlock("""
                {
                    "status": "UP",
                    "checks": [
                        {
                            "name": "downstream-services",
                            "status": "UP",
                            "data": {
                                "order-service": "UP",
                                "payment-service": "UP",
                                "inventory-service": "DEGRADED",
                                "total": "3",
                                "up": "3",
                                "down": "0"
                            }
                        }
                    ]
                }""", "json"));
        content.add(response);
        return guideStep("downstream-health", "find-downstream-health-aggregation",
                "Include peers in readiness checks",
                "With `com.guicedee:health` and `com.guicedee:service-registry` present, the readiness endpoint can report each downstream service. An empty registry reports success, so check separately for required peers.", content);
    }

    private WaStack<?> buildStatusEvents() {
        var content = new WaStack<>();
        content.add(sourceExample("Handle a status transition", """
                public class MyStatusListener implements IServiceStatusChangeListener<MyStatusListener> {
                    @Override
                    public void onStatusChange(String name, ServiceStatus before,
                                               ServiceStatus after, ServiceEntry entry) {
                        System.out.println(name + ": " + before + " → " + after);
                    }
                }""", """
                class MyStatusListener : IServiceStatusChangeListener<MyStatusListener> {
                    override fun onStatusChange(name: String, before: ServiceStatus,
                                                after: ServiceStatus, entry: ServiceEntry) {
                        println("$name: $before → $after")
                    }
                }"""));
        content.add(sourceExample("Attach and remove a listener at runtime", """
                var listener = new MyStatusListener();
                ServiceRegistry.addStatusChangeListener(listener);
                // When the component stops:
                ServiceRegistry.removeStatusChangeListener(listener);""", """
                val listener = MyStatusListener()
                ServiceRegistry.addStatusChangeListener(listener)
                // When the component stops:
                ServiceRegistry.removeStatusChangeListener(listener)"""));
        var grid = grid(2);
        grid.add(cloudCard("Deduplication",
                "Repeated " + brandCode("UP") + " results do not trigger duplicate " + brandCode("onStatusChange()") + " callbacks.",
                "In a local test registry, update one peer twice. Only the transition from UNKNOWN to UP should notify listeners.",
                sourceUsage("ServiceRegistry.register(\"demo\", \"http://localhost:8080\");\nServiceRegistry.updateStatus(\"demo\", ServiceStatus.UP);\nServiceRegistry.updateStatus(\"demo\", ServiceStatus.UP);",
                        "ServiceRegistry.register(\"demo\", \"http://localhost:8080\")\nServiceRegistry.updateStatus(\"demo\", ServiceStatus.UP)\nServiceRegistry.updateStatus(\"demo\", ServiceStatus.UP)"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Fault Isolation",
                "The registry invokes each " + brandCode("IServiceStatusChangeListener") + " independently. A failed callback leaves the other listeners available.",
                "Register independent listeners for alerts and metrics.",
                sourceUsage("ServiceRegistry.addStatusChangeListener(alerts);\nServiceRegistry.addStatusChangeListener(metrics);",
                        "ServiceRegistry.addStatusChangeListener(alerts)\nServiceRegistry.addStatusChangeListener(metrics)"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Dual Registration",
                "Choose " + brandCode("ServiceLoader") + " discovery in " + brandCode("module-info.java") + " or register a listener with " + brandCode("addStatusChangeListener()") + ".",
                "Use this directive inside your module declaration for automatic listener discovery.",
                fixedUsage("provides IServiceStatusChangeListener with MyStatusListener;", "jpms"),
                "com.guicedee:service-registry"));
        grid.add(cloudCard("Full Context",
                "The callback includes the service name, old and new " + brandCode("ServiceStatus") + " values and the complete " + brandCode("ServiceEntry") + ".",
                "Log the endpoint associated with a transition inside the callback.",
                sourceUsage("System.out.println(entry.url() + \": \" + before + \" → \" + after);",
                        "println(\"${entry.url()}: $before → $after\")"),
                "com.guicedee:service-registry"));
        content.add(grid);
        return guideStep("status-events", "find-status-change-notifications",
                "React to status changes",
                "Implement `IServiceStatusChangeListener` to receive changes within this registry. Keep callbacks short and register each listener once.", content);
    }

    private WaStack<?> buildShutdown() {
        var content = new WaStack<>();
        content.add(sourceExample("Shut down a standalone application context", """
                IGuiceContext.instance().destroy();""", """
                IGuiceContext.instance().destroy()"""));
        var sequence = mermaidDiagram("""
                sequenceDiagram
                    participant App as Application
                    participant Reg as ServiceRegistry
                    participant Listeners as Status Listeners
                    participant Timer as Health Timer

                    App->>Reg: IGuiceContext.destroy()
                    Reg->>Reg: Mark self as DOWN
                    Reg->>Listeners: onStatusChange(self, UP→DOWN)
                    Reg->>Timer: Cancel periodic timer
                    Reg->>Reg: Close WebClient
                """);
        sequence.addAttribute("tabindex", "0");
        sequence.addAttribute("role", "region");
        sequence.addAttribute("aria-label", "Service registry shutdown sequence");
        content.add(sequence);
        return guideStep("shutdown", "find-graceful-shutdown",
                "Close the registry cleanly",
                "During shutdown, `ServiceRegistryPreDestroy` marks local self entries as `DOWN` and notifies local listeners. It stops the timer and closes the health client. Remote processes use their own probes or catalog updates.", content);
    }

    private WaStack<?> buildReadyToBuild() {
        var content = new WaStack<>();
        var actions = new WaCluster<>();
        actions.setGap(PageSize.Small);
        actions.add(buildCta("Get Started", "/getting-started", Variant.Brand, Appearance.Outlined));
        actions.add(buildCta("Capabilities", "/capabilities", Variant.Neutral, Appearance.Outlined));
        var github = new WaButton<>("View on GitHub", Variant.Neutral);
        github.setAppearance(Appearance.Outlined);
        github.setAsLink("https://github.com/GuicedEE/", "_blank", null);
        actions.add(github);
        content.add(actions);
        return guideStep("ready-to-build", "find-ready-to-build",
                "Build and test a service",
                "Start a project, explore the supported capabilities or review the source on GitHub.", content);
    }
}
