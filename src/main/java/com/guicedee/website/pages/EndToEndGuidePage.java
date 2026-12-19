package com.guicedee.website.pages;

import com.guicedee.website.builder.ProjectRepositories;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;
import com.jwebmp.webawesome.components.PageSize;

import java.util.ArrayList;
import java.util.List;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.dialog.WaDialog;
import com.jwebmp.plugins.markdown.Markdown;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.tooltip.TooltipPlacement;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;

@NgComponent("guicedee-end-to-end")
@NgRoutable(path = "guides/end-to-end")
public class EndToEndGuidePage extends WebsitePage<EndToEndGuidePage> implements INgComponent<EndToEndGuidePage> {

    public EndToEndGuidePage() {
        buildPage();
    }

    private void buildPage() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.Large);
        layout.addClass("platform-guide indexed-guide chapter-guide");
        getMain().add(layout);

        layout.add(buildIntro());
        layout.add(chapter("Build the service", null, chapterLink("Expose an API →", "rest-endpoints"),
                buildProjectSetup(), buildModuleDescriptor(), buildGuiceModuleAndBootstrap()));
        layout.add(chapter("Expose an API", chapterLink("← Build the service", "project-setup"),
                ConnectionGuide.link(0, false),
                buildRestEndpoints(), buildSecuritySection(), buildCorsSection(), buildRestClientSection()));
        layout.add(chapter("Run and deploy", ConnectionGuide.link(ConnectionGuide.TOPICS.size() - 1, true),
                chapterLink("Module deep-dives →", "module-deep-dives"),
                buildVerticleSection(), buildCloudLogging(), buildJLinkDeployment(), buildLifecycleAndEnvVars()));
        layout.add(chapter("Module deep-dives", chapterLink("← Run and deploy", "verticle-isolation"),
                null, buildModulePages()));

        // Module README dialog
        var dialog = new WaDialog<>("module-readme-dialog");
        dialog.addClass("home-dialog");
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

        var actions = new WaCluster<>();
        actions.setGap(PageSize.ExtraSmall);

        // GitHub repo link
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
        actions.add(repoBtn);
        actions.add(new WaTooltip<>(repoBtn).setText("View Repository").setPlacement(TooltipPlacement.Top));

        // Star repo link
        var starIcon = new WaIcon<>("star");
        starIcon.addStyle("font-size", "var(--wa-font-size-l)");
        var starBtn = new WaButton<>();
        starBtn.setVariant(Variant.Brand);
        starBtn.setAppearance(Appearance.Plain);
        starBtn.setSize(com.jwebmp.webawesome.components.Size.Small);
        starBtn.addAttribute("href", "{{currentRepoUrl}}");
        starBtn.addAttribute("target", "_blank");
        starBtn.add(starIcon);
        actions.add(starBtn);
        actions.add(new WaTooltip<>(starBtn).setText("Star Repository").setPlacement(TooltipPlacement.Top));

        // Issues link
        var issuesLink = new com.jwebmp.core.base.html.Link<>("{{currentRepoUrl + '/issues'}}", "_blank");
        var issuesIcon = new WaIcon<>("bug");
        issuesIcon.addStyle("cursor", "pointer");
        issuesIcon.addStyle("font-size", "var(--wa-font-size-l)");
        issuesLink.add(issuesIcon);
        issuesLink.add(new WaTooltip<>(issuesIcon).setText("Log an Issue").setPlacement(TooltipPlacement.Top));
        actions.add(issuesLink);

        headerCluster.add(actions);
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

    // ── Intro ─────────────────────────────────────────

    private WaCard<?> buildIntro() {
        var content = new WaStack<>();
        content.setGap(PageSize.Small);

        content.add(homeHeading("End-to-End Guide", FontAwesomeSharpDuotoneIcons.book_sparkles));
        content.add(headingText("h2", "l", "Build a reactive order service"));

        var intro = bodyTextHtml(
                "Start with the project dependencies, expose an orders API, connect a database and package the service. "
                        + "Choose a chapter in the menu or follow the links at the end of each chapter.",
                "l");
        intro.setWaColorText("quiet");
        content.add(intro);

        var card = new WaCard<>();
        card.setAppearance(Appearance.Filled);
        card.addClass("page-intro-banner");
        card.add(content);
        return card;
    }

    // ── Project setup ─────────────────────────────────

    // Keep the original section and search bookmarks when changing the visible title.
    private WaStack<?> buildProjectSetup() {
        var content = new WaStack<>();

        String maven = """
                        <dependencyManagement>
                            <dependencies>
                                <dependency>
                                    <groupId>com.guicedee</groupId>
                                    <artifactId>bom</artifactId>
                                    <version>2.7.0</version>
                                    <type>pom</type>
                                    <scope>import</scope>
                                </dependency>
                            </dependencies>
                        </dependencyManagement>

                        <dependencies>
                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>rest</artifactId>
                            </dependency>
                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>health</artifactId>
                            </dependency>
                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>rest-client</artifactId>
                            </dependency>
                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>persistence</artifactId>
                            </dependency>
                        </dependencies>""";
        String gradle = """
                        @GRADLE_REPOSITORIES@

                        dependencies {
                            implementation(platform("com.guicedee:bom:2.7.0"))

                            implementation("com.guicedee:rest")
                            implementation("com.guicedee:health")
                            implementation("com.guicedee:rest-client")
                            implementation("com.guicedee:persistence")
                        }""".replace("@GRADLE_REPOSITORIES@", ProjectRepositories.GRADLE.stripTrailing());
        String kotlinMaven = maven.substring(0, maven.lastIndexOf("</dependencies>")) + """
                    <dependency>
                        <groupId>com.guicedee</groupId>
                        <artifactId>kotlin</artifactId>
                        <version>2.7.0</version>
                    </dependency>
                </dependencies>""";
        String kotlinGradle = gradle.substring(0, gradle.lastIndexOf('}'))
                + "    implementation(\"com.guicedee:kotlin:2.7.0\")\n}";
        content.add(usageCard("Add the service dependencies",
                "REST, health, REST client and persistence use the same GuicedEE BOM.",
                null,
                "Add the BOM and dependencies to your build file. Reload the project before editing the module descriptor.",
                buildUsage(maven, gradle, kotlinMaven, kotlinGradle)));
        content.add(kotlinNote("Enable the Kotlin JVM compiler in your build. Keep the module descriptor in `src/main/java`."));

        return guideStep("project-setup", "find-bom-only-what-you-need",
                "Add the project dependencies",
                "Import the GuicedEE BOM once. Choose **View example** for the dependency list that matches your language and build tool.", content);
    }

    // ── Module descriptor ─────────────────────────────

    private WaStack<?> buildModuleDescriptor() {
        var content = new WaStack<>();

        content.add(moduleExample("src/main/java/module-info.java", """
                        module my.service {
                            requires transitive com.guicedee.guicedinjection;
                            opens com.example.myservice to com.google.guice;

                            provides com.guicedee.client.services.lifecycle.IGuiceModule
                                with com.example.myservice.AppModule;
                        }"""));

        return guideStep("module-descriptor", "find-jpms-level-3-explicit-safe-jlink-ready",
                "Declare the application module",
                "Add `module-info.java` under `src/main/java`. Use `requires` for dependencies, `opens` for Guice injection and `provides` to register the application module.", content);
    }

    // ── Guice module & bootstrap ──────────────────────

    private WaStack<?> buildGuiceModuleAndBootstrap() {
        var content = new WaStack<>();

        content.add(sourceExample("AppModule.java", """
                        public class AppModule extends AbstractModule
                                implements IGuiceModule<AppModule> {
                            @Override
                            protected void configure() {
                                bind(OrderService.class).to(DefaultOrderService.class);
                                bind(UserService.class).to(DefaultUserService.class);
                            }
                        }""", """
                        class AppModule : AbstractModule(), IGuiceModule<AppModule> {
                            override fun configure() {
                                bind(OrderService::class.java).to(DefaultOrderService::class.java)
                                bind(UserService::class.java).to(DefaultUserService::class.java)
                            }
                        }"""));

        content.add(sourceExample("Boot.java", """
                        import com.guicedee.client.IGuiceContext;
                        import com.guicedee.guicedinjection.GuiceApplication;

                        public class Boot {
                            public static void main(String[] args) {
                                GuiceApplication.run(() -> {
                                    IGuiceContext.registerModule("my.service");
                                });
                            }
                        }""", """
                        import com.guicedee.client.IGuiceContext
                        import com.guicedee.guicedinjection.GuiceApplication

                        object Boot {
                            @JvmStatic
                            fun main(args: Array<String>) {
                                GuiceApplication.run {
                                    IGuiceContext.registerModule("my.service")
                                }
                            }
                        }"""));

        return guideStep("guice-module-bootstrap", "find-bindings-one-line-startup",
                "Bind services and start the application",
                "Bind each service to its implementation in `AppModule`. Call `GuiceApplication.run` from your entry point to start the servers and register routes. If startup fails, GuicedEE cleans up and exits with an error.", content);
    }

    // ── REST endpoints ────────────────────────────────

    private WaStack<?> buildRestEndpoints() {
        var content = new WaStack<>();

        content.add(sourceExample("OrderResource.java — full REST resource", """
                        @Path("/api/orders")
                        @Produces(MediaType.APPLICATION_JSON)
                        public class OrderResource {

                            @Inject private OrderService orders;

                            @GET
                            public Uni<List<Order>> list(
                                    @QueryParam("status") String status,
                                    @QueryParam("page") @DefaultValue("1") int page) {
                                return orders.findByStatus(status, page);
                            }

                            @POST @Consumes(MediaType.APPLICATION_JSON)
                            @RolesAllowed("order:write")
                            public Uni<Response> create(OrderRequest request) {
                                return orders.create(request)
                                    .onItem().transform(order ->
                                        Response.status(201).entity(order).build());
                            }

                            @GET @Path("/{id}")
                            public Uni<Order> get(@PathParam("id") String id) {
                                return orders.findById(id);
                            }

                            @DELETE @Path("/{id}")
                            @RolesAllowed("admin")
                            public Uni<Void> delete(@PathParam("id") String id) {
                                return orders.delete(id);
                            }
                        }""", """
                        @Path("/api/orders")
                        @Produces(MediaType.APPLICATION_JSON)
                        class OrderResource {

                            @Inject lateinit var orders: OrderService

                            @GET
                            fun list(
                                    @QueryParam("status") status: String?,
                                    @QueryParam("page") @DefaultValue("1") page: Int): Uni<List<Order>> {
                                return orders.findByStatus(status, page)
                            }

                            @POST @Consumes(MediaType.APPLICATION_JSON)
                            @RolesAllowed("order:write")
                            fun create(request: OrderRequest): Uni<Response> {
                                return orders.create(request)
                                    .onItem().transform { order ->
                                        Response.status(201).entity(order).build() }
                            }

                            @GET @Path("/{id}")
                            fun get(@PathParam("id") id: String): Uni<Order> {
                                return orders.findById(id)
                            }

                            @DELETE @Path("/{id}")
                            @RolesAllowed("admin")
                            fun delete(@PathParam("id") id: String): Uni<Void> {
                                return orders.delete(id)
                            }
                        }"""));

        var features = new WaGrid<>();
        features.setMinColumnSize("12rem");
        features.setGap(PageSize.Small);
        features.add(usageCardHtml(
                "Reactive returns",
                brandCode("Uni&lt;T&gt;") + ", " + brandCode("Future&lt;T&gt;")
                        + ", or plain values. Non-blocking on the event loop.",
                null,
                "Return the asynchronous result directly. The response completes when the lookup finishes.",
                sourceUsage("@GET @Path(\"/{id}\")\npublic Uni<Order> find(@PathParam(\"id\") String id) {\n    return orders.findById(id);\n}",
                        "@GET @Path(\"/{id}\")\nfun find(@PathParam(\"id\") id: String): Uni<Order> = orders.findById(id)")));
        features.add(usageCardHtml(
                "Guice-injected", brandCode("@Inject") + " works in every resource. Full DI lifecycle.", null,
                "Inject the service through the constructor. A unit test can pass a fake implementation.",
                sourceUsage("@Inject\npublic OrderResource(OrderService orders) {\n    this.orders = orders;\n}",
                        "class OrderResource @Inject constructor(private val orders: OrderService)")));
        features.add(usageCardHtml(
                "Auto-discovered",
                brandCode("ClassGraph") + " finds " + brandCode("@Path") + " classes. No registration.",
                null,
                "Put this resource in the registered application module. Request /ping and check for pong.",
                sourceUsage("@Path(\"/ping\")\npublic class Ping {\n    @GET public String ping() { return \"pong\"; }\n}",
                        "@Path(\"/ping\")\nclass Ping {\n    @GET fun ping(): String = \"pong\"\n}")));
        features.add(
                usageCard("Jackson serialization", "Request/response bodies (de)serialized automatically.", null,
                "Return a typed response. Check the JSON contains a status field with the value received.",
                sourceUsage("record Receipt(String status) {}\n@GET @Produces(MediaType.APPLICATION_JSON)\npublic Receipt receipt() { return new Receipt(\"received\"); }",
                        "data class Receipt(val status: String)\n@GET @Produces(MediaType.APPLICATION_JSON)\nfun receipt() = Receipt(\"received\")")));
        content.add(features);

        return guideStep("rest-endpoints", "find-jakarta-rest-on-vert-x-5",
                "Expose the orders API",
                "Use `@Path` to map the resource and inject the order service. The [REST guide](/platform/rest-services) covers request parameters, reactive responses and error handling.", content);
    }

    // ── Security ──────────────────────────────────────

    private WaStack<?> buildSecuritySection() {
        var content = new WaStack<>();

        content.add(sourceExample("Plug in JWT authentication", """
                        public class SecuritySetup implements IGuicePostStartup<SecuritySetup> {
                            @Override
                            public List<Uni<Boolean>> postLoad() {
                                var jwtAuth = JWTAuth.create(vertx, new JWTAuthOptions()
                                    .addPubSecKey(new PubSecKeyOptions()
                                        .setAlgorithm("RS256")
                                        .setBuffer(publicKey)));

                                SecurityHandler.setDefaultAuthenticationHandler(
                                    JWTAuthHandler.create(jwtAuth));

                                return List.of(Uni.createFrom().item(true));
                            }
                        }""", """
                        class SecuritySetup : IGuicePostStartup<SecuritySetup> {
                            override fun postLoad(): List<Uni<Boolean>> {
                                var jwtAuth = JWTAuth.create(vertx, JWTAuthOptions()
                                    .addPubSecKey(PubSecKeyOptions()
                                        .setAlgorithm("RS256")
                                        .setBuffer(publicKey)))

                                SecurityHandler.setDefaultAuthenticationHandler(
                                    JWTAuthHandler.create(jwtAuth))

                                return listOf(Uni.createFrom().item(true))
                            }
                        }"""));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCardHtml(
                "@RolesAllowed",
                "Class or method level. Checked against the authenticated " + brandCode("Vert.x User") + ".",
                null,
                "Check the same POST with an authenticated reader and a writer. Only the writer should create an order.",
                sourceUsage("@POST @RolesAllowed(\"order:write\")\npublic Order create(Order input) { return orders.save(input); }",
                        "@POST @RolesAllowed(\"order:write\")\nfun create(input: Order): Order = orders.save(input)")));
        grid.add(usageCard(
                "@PermitAll / @DenyAll", "Method-level overrides class-level. Standard Jakarta annotations.", null,
                "Allow a public status route and deny requests to the maintenance route.",
                sourceUsage("@GET @Path(\"/status\") @PermitAll\npublic String status() { return \"up\"; }\n@POST @Path(\"/reset\") @DenyAll\npublic void reset() {}",
                        "@GET @Path(\"/status\") @PermitAll\nfun status() = \"up\"\n@POST @Path(\"/reset\") @DenyAll\nfun reset() {}")));
        grid.add(usageCardHtml(
                "HTTPS / TLS", brandCode("HTTPS_ENABLED=true") + ", auto-detected JKS or PKCS#12 keystores.", null,
                "Mount the keystore and provide HTTPS_KEYSTORE_PASSWORD through your secret store. Check the certificate against the service hostname.",
                fixedUsage("HTTPS_ENABLED=true\nHTTPS_KEYSTORE=/run/secrets/orders.p12", "properties")));
        grid.add(usageCardHtml(
                "Call-scoped isolation",
                "Each request gets its own " + brandCode("Guice CallScope") + " with user context.",
                null,
                "Inject the current request properties. Verify two concurrent users see only their own context.",
                sourceUsage("@Inject\nprivate CallScopeProperties requestProperties;",
                        "@field:Inject\nprivate lateinit var requestProperties: CallScopeProperties")));
        content.add(grid);

        return guideStep("security", "find-rolesallowed-pluggable-vert-x-auth",
                "Protect the orders API",
                "Apply `@RolesAllowed` to protected operations. Connect a Vert.x authentication handler for JWT, OAuth2, Basic authentication or your own provider. See the [security guide](/platform/security) for examples.", content);
    }

    // ── CORS ──────────────────────────────────────────

    private WaStack<?> buildCorsSection() {
        var content = new WaStack<>();

        content.add(sourceExample("@Cors annotation on a resource", """
                        @Path("/api/data")
                        @Cors(allowedOrigins = {"https://app.example.com"},
                              allowedMethods = {"GET", "POST", "PUT"},
                              allowCredentials = true,
                              maxAgeSeconds = 3600)
                        public class DataResource { /* ... */ }""", """
                        @Path("/api/data")
                        @Cors(allowedOrigins = ["https://app.example.com"],
                              allowedMethods = ["GET", "POST", "PUT"],
                              allowCredentials = true,
                              maxAgeSeconds = 3600)
                        class DataResource { /* ... */ }"""));

        content.add(codeBlockWithTitle("Or via environment variables", """
                        REST_CORS_ENABLED=true
                        REST_CORS_ALLOWED_ORIGINS=https://app.example.com
                        REST_CORS_ALLOWED_METHODS=GET,POST,PUT,DELETE
                        REST_CORS_ALLOW_CREDENTIALS=true""", "properties"));

        return guideStep("cors", "find-annotation-or-env-var-driven",
                "Allow browser requests",
                "Apply `@Cors` to a resource or method. Override its settings at deployment with `REST_CORS_*` environment variables.", content);
    }

    // ── REST client ───────────────────────────────────

    private WaStack<?> buildRestClientSection() {
        var content = new WaStack<>();

        content.add(sourceExample("Declare a typed REST client", """
                        public class PaymentService {

                            @Endpoint(url = "https://api.stripe.com/v1/charges",
                                      method = "POST",
                                      security = @EndpointSecurity(
                                          value = SecurityType.Bearer,
                                          token = "${STRIPE_SECRET_KEY}"),
                                      options = @EndpointOptions(
                                          connectTimeout = 5000, readTimeout = 10000))
                            @Named("stripe-charge")
                            private RestClient<ChargeRequest, ChargeResponse> chargeClient;

                            public Uni<ChargeResponse> charge(ChargeRequest req) {
                                return chargeClient.send(req);
                            }
                        }

                        // Inject by name anywhere else — no @Endpoint needed:
                        class CheckoutService {
                            @Inject @Named("stripe-charge")
                            private RestClient<ChargeRequest, ChargeResponse> client;
                        }""", """
                        class PaymentService {

                            @Endpoint(url = "https://api.stripe.com/v1/charges",
                                      method = "POST",
                                      security = EndpointSecurity(
                                          value = SecurityType.Bearer,
                                          token = "\\${STRIPE_SECRET_KEY}"),
                                      options = EndpointOptions(
                                          connectTimeout = 5000, readTimeout = 10000))
                            @Named("stripe-charge")
                            lateinit var chargeClient: RestClient<ChargeRequest, ChargeResponse>

                            fun charge(req: ChargeRequest): Uni<ChargeResponse> {
                                return chargeClient.send(req)
                            }
                        }

                        // Inject by name anywhere else — no @Endpoint needed:
                        @Inject @Named("stripe-charge")
                        lateinit var client: RestClient<ChargeRequest, ChargeResponse>"""));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("12rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard("Bearer / JWT", "Token from ${ENV_VAR}", null,
                "Set the security argument on the outbound endpoint. Supply the token through a deployment secret.",
                sourceUsage("security = @EndpointSecurity(value = SecurityType.Bearer,\n    token = \"${API_TOKEN}\")",
                        "security = EndpointSecurity(value = SecurityType.Bearer,\n    token = \"\\${API_TOKEN}\")")));
        grid.add(usageCard("Basic auth", "Username + password from env vars", null,
                "Use Basic authentication over HTTPS. Supply the two credentials separately at deployment.",
                sourceUsage("security = @EndpointSecurity(value = SecurityType.Basic,\n    username = \"${API_USER}\", password = \"${API_PASSWORD}\")",
                        "security = EndpointSecurity(value = SecurityType.Basic,\n    username = \"\\${API_USER}\", password = \"\\${API_PASSWORD}\")")));
        grid.add(usageCard("API Key", "Custom header with key", null,
                "Set the header required by the remote service. Keep the API key out of source control.",
                sourceUsage("security = @EndpointSecurity(value = SecurityType.ApiKey,\n    apiKey = \"${API_KEY}\", apiKeyHeader = \"X-API-Key\")",
                        "security = EndpointSecurity(value = SecurityType.ApiKey,\n    apiKey = \"\\${API_KEY}\", apiKeyHeader = \"X-API-Key\")")));
        grid.add(usageCard("Path params", "{userId} placeholders, URL-encoded", null,
                "Given an endpoint ending in /users/{userId}, this request targets /users/42.",
                sourceUsage("return userClient.pathParam(\"userId\", \"42\").send();",
                        "return userClient.pathParam(\"userId\", \"42\").send()")));
        content.add(grid);

        return guideStep("rest-client", "find-typed-reactive-annotation-driven-outbound-calls",
                "Call the payment service",
                "Declare a typed REST client and supply credentials through the environment. Use the [REST client project](/platform/code-examples?example=RestClient%2FBasic) to explore the setup.", content);
    }

    // ── Verticle isolation ────────────────────────────

    private WaStack<?> buildVerticleSection() {
        var content = new WaStack<>();

        content.add(codeBlockWithTitle("package-info.java — isolate the payments API", """
                        @Verticle(value = "payments-pool",
                                  workerPoolSize = 16,
                                  maxWorkerExecuteTime = 30,
                                  maxWorkerExecuteTimeUnit = TimeUnit.SECONDS,
                                  capabilities = {Capabilities.Rest,
                                                  Capabilities.Persistence})
                        package com.example.payments;"""));

        content.add(sourceExample("Server customization via SPI", """
                        public class MyServerOptions
                                implements VertxHttpServerOptionsConfigurator {
                            @Override
                            public HttpServerOptions builder(HttpServerOptions opts) {
                                opts.setIdleTimeout(60);
                                return opts;
                            }
                        }""", """
                        class MyServerOptions : VertxHttpServerOptionsConfigurator {
                            override fun builder(opts: HttpServerOptions): HttpServerOptions {
                                opts.setIdleTimeout(60)
                                return opts
                            }
                        }"""));

        var hooks = new WaGrid<>();
        hooks.setMinColumnSize("14rem");
        hooks.setGap(PageSize.Small);
        hooks.add(usageCardHtml(
                "VertxHttpServerOptionsConfigurator", "Before server creation — ports, TLS, buffers.", null,
                "Set the connection idle timeout in the options provider before the listener starts.",
                sourceUsage("public HttpServerOptions builder(HttpServerOptions opts) {\n    return opts.setIdleTimeout(60);\n}",
                        "override fun builder(opts: HttpServerOptions): HttpServerOptions =\n    opts.setIdleTimeout(60)")));
        hooks.add(usageCardHtml(
                "VertxHttpServerConfigurator", "After creation — connection handlers, WebSocket upgrade.", null,
                "Count new connections on the configured server. Multiple requests can share a connection.",
                sourceUsage("server.connectionHandler(conn -> connections.incrementAndGet());",
                        "server.connectionHandler { connections.incrementAndGet() }")));
        hooks.add(usageCardHtml(
                "VertxRouterConfigurator",
                "Add routes and middleware. " + brandCode("sortOrder()") + " for execution order.",
                null,
                "Register a diagnostic route in the router provider and request /ping.",
                sourceUsage("router.get(\"/ping\").handler(ctx -> ctx.end(\"pong\"));",
                        "router.get(\"/ping\").handler { ctx -> ctx.end(\"pong\") }")));
        content.add(hooks);

        return guideStep("verticle-isolation", "find-verticle-packages-with-dedicated-worker-pools",
                "Isolate work in a verticle",
                "Use `@Verticle` in `package-info.java` to give the payments API a dedicated worker pool. Java and Kotlin resources in the package share that pool.", content);
    }

    // ── Cloud-aware logging ───────────────────────────

    private WaStack<?> buildCloudLogging() {
        var content = new WaStack<>();

        content.add(codeBlockWithTitle("One env var switches to JSON", """
                        # Local: colorized, human-readable
                        [2026-03-06 14:23:01] [c.e.OrderService] [INFO ] - Order 42 placed

                        # Cloud: CLOUD=true → structured JSON
                        {"level":"INFO","loggerName":"c.e.OrderService",
                         "message":"Order 42 placed","traceId":"abc123"}""", "text"));

        content.add(codeBlockWithTitle("Logging environment variables", """
                        CLOUD=true              # JSON logging
                        LOG_LEVEL=INFO           # Root log level
                        DEBUG=true               # Quick toggle""", "properties"));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCardHtml(
                "No log4j2.xml required",
                "Programmatic config in the static initializer. Existing log4j2.xml files are still honoured if present.",
                null,
                "Enable cloud logging for this process. Check that the collector parses the console records as JSON.",
                fixedUsage("CLOUD=true java -jar orders.jar", "bash")));
        grid.add(usageCard("Stdout/Stderr split", "INFO→stdout, ERROR→stderr. No sidecar.", null,
                "Capture each stream separately and compare the destination of a normal message and a test error.",
                fixedUsage("java -jar orders.jar >orders.log 2>errors.log", "bash")));
        grid.add(usageCardHtml("@InjectLogger", "Named loggers via injection. No static fields.", null,
                "Inject a named logger into a managed service. Filter by orders in the log viewer.",
                sourceUsage("@InjectLogger(\"orders\")\nprivate Logger log;",
                        "@field:InjectLogger(\"orders\")\nprivate lateinit var log: Logger")));
        grid.add(usageCard("Runtime switching", "Switch to JSON at runtime. No restart.", null,
                "Change the console layout and verify the next message is JSON.",
                sourceUsage("GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON);",
                        "GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON)")));
        content.add(grid);

        return guideStep("cloud-aware-logging", "find-cloud-true-that-s-it",
                "Send JSON logs to the cloud",
                "Set `CLOUD=true` to emit JSON in deployment. Keep coloured output locally or reuse an existing `log4j2.xml` configuration.", content);
    }

    // ── JLink deployment ──────────────────────────────

    private UsageSample linkedCommand(String command) {
        return new UsageSample("app.useGradle() ? 'Shell · Gradle' : 'Shell · Maven'",
                buildToolSamples(command.replace("DIR/", "target/"), command.replace("DIR/", "build/"), "bash", "bash"));
    }

    private WaStack<?> buildJLinkDeployment() {
        var content = new WaStack<>();

        content.add(mavenJlinkBundle("com.example.myservice.Boot"));
        content.add(mavenGradleCodeBlock("Moditect JLink → Distroless Docker", """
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
                                            <module>my.service/com.example.myservice.Boot</module>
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
                                    module = 'my.service/com.example.myservice.Boot'
                                }
                                noHeaderFiles = true
                                noManPages = true
                                stripDebug = true
                                outputDirectory = file("${buildDir}/jlink-image")
                            }
                        }"""));
        String dockerfile = """
                FROM gcr.io/distroless/base-nossl-debian12
                COPY %s/jlink-image /app/jrt
                ENV CLOUD=true
                ENTRYPOINT ["/app/jrt/bin/myservice"]""";
        content.add(mavenGradleCodeBlock("Dockerfile", dockerfile.formatted("target"),
                dockerfile.formatted("build"), "dockerfile", "dockerfile"));
        content.add(mavenGradleCodeBlock("Build the image",
                "mvn clean package\ndocker build -t my-service:latest .",
                "gradle build\ndocker build -t my-service:latest .", "bash", "bash"));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);
        grid.add(usageCard("~40-60 MB images", "Distroless + JLink. No JDK, no shell.", null,
                "Measure your own container image after building. Runtime libraries and application dependencies affect its size.",
                fixedUsage("docker image inspect my-service:latest --format '{{.Size}}'", "bash")));
        grid.add(usageCard("~300 ms cold start", "JRT skips JDK module scanning.", null,
                "Start the container first. Measure time to readiness with a bounded probe and repeat on a cold instance.",
                fixedUsage("time curl --retry 20 --retry-connrefused --retry-delay 1 --fail http://localhost:8080/health/ready", "bash")));
        grid.add(usageCard("JPackage installers", "MSI, DEB, RPM, DMG. No JDK for end users.", null,
                "On a Debian packaging host, point jpackage at the linked runtime and choose the application entry point.",
                linkedCommand("jpackage --type deb --name Orders --runtime-image DIR/jlink-image --module my.service/com.example.myservice.Boot")));
        grid.add(usageCard("Module graph verified", "Moditect validates the SPI graph at build time.", null,
                "Validate the linked modules before publishing the runtime. Treat conflicts as build failures.",
                linkedCommand("DIR/jlink-image/bin/java --validate-modules")));
        content.add(grid);

        return guideStep("jlink-deployment", "find-custom-runtimes-in-minimal-docker-containers",
                "Package the service with JLink",
                "Build a runtime containing the application and its dependencies. Copy the linked runtime into the container image and verify its modules before deployment.", content);
    }

    // ── Lifecycle & env vars ──────────────────────────

    private WaStack<?> buildLifecycleAndEnvVars() {
        var content = new WaStack<>();

        content.add(mermaidDiagramWithTitle("Startup lifecycle", """
                        graph LR
                            subgraph init ["Initialization"]
                                A["GuiceApplication.run(Runnable)"] --> B["IGuiceConfigurator"]
                                B --> C["IGuicePreStartup"]
                            end
                            subgraph discovery ["Discovery & Binding"]
                                C --> D["ClassGraph Scan"]
                                D --> E["IGuiceModule"]
                            end
                            subgraph runtime ["Runtime"]
                                E --> F["Injector Creation"]
                                F --> G["IGuicePostStartup"]
                                G --> H["IGuicePreDestroy"]
                            end

                            style init fill:#29202a,stroke:#a94f78,color:#f5edf2
                            style discovery fill:#202434,stroke:#777bc1,color:#f1f1f8
                            style runtime fill:#192b27,stroke:#459e85,color:#eaf7f2"""));

        content.add(codeBlockWithTitle("Common environment variables", """
                        # HTTP server
                        HTTP_ENABLED=true       HTTP_PORT=8080
                        HTTPS_ENABLED=false     HTTPS_PORT=8443
                        HTTPS_KEYSTORE=/path    HTTPS_KEYSTORE_PASSWORD=changeit
                        VERTX_MAX_BODY_SIZE=524288000

                        # Logging
                        CLOUD=true    LOG_LEVEL=INFO    DEBUG=true

                        # CORS
                        REST_CORS_ENABLED=true
                        REST_CORS_ALLOWED_ORIGINS=https://app.example.com

                        # Telemetry
                        TELEMETRY_SERVICE_NAME=my-service
                        TELEMETRY_OTLP_ENDPOINT=http://tempo:4318

                        # Database
                        DB_URL=jdbc:postgresql://db:5432/mydb
                        DB_USER=postgres    DB_PASSWORD=secret""", "properties"));

        var tiers = new WaGrid<>();
        tiers.setMinColumnSize("14rem");
        tiers.setGap(PageSize.Small);
        tiers.add(usageCardHtml(
                "1. Annotations",
                "Sensible defaults in code — " + brandCode("@HealthOptions") + ", " + brandCode("@TelemetryOptions")
                        + ".",
                null,
                "Define the development port on the application class. Start without overrides to check the default.",
                sourceUsage("@HttpServerOptions(port = 9000)\npublic class Main {}",
                        "@HttpServerOptions(port = 9000)\nclass Main")));
        tiers.add(usageCard("2. Environment vars", "Override any annotation value at deploy time.", null,
                "Set the listener port for one process. Point the health probe at the same port.",
                fixedUsage("HTTP_PORT=8081 java -jar orders.jar", "bash")));
        tiers.add(usageCardHtml(
                "3. SPI hooks",
                "Programmatic control — " + brandCode("VertxConfigurator") + ", " + brandCode("RestClientConfigurator")
                        + ".",
                null,
                "Apply an idle timeout in your server options provider. Register the provider in module-info.java.",
                sourceUsage("public HttpServerOptions builder(HttpServerOptions options) {\n    return options.setIdleTimeout(30);\n}",
                        "override fun builder(options: HttpServerOptions): HttpServerOptions =\n    options.setIdleTimeout(30)")));
        content.add(tiers);

        return guideStep("lifecycle-environment", "find-three-tier-configuration-annotations-env-vars-spi",
                "Choose where to configure the service",
                "Start with annotation defaults, override settings in the deployment environment and use SPI hooks for programmatic changes.", content);
    }

    // ── Module pages ──────────────────────────────────

    private WaGrid<?> moduleGroup(WaStack<?> content, String id, String title) {
        var group = pageDetails(title).setOpen(false);
        group.setID(id);
        group.addClass("guide-module-group");
        var grid = new WaGrid<>();
        grid.setMinColumnSize("min(16rem, 100%)");
        grid.setGap(PageSize.Small);
        group.add(grid);
        content.add(group);
        return grid;
    }

    private WaStack<?> buildModulePages() {
        var content = new WaStack<>();

        var filter = pageFilter("Filter modules", ".module-choice");
        filter.addAttribute("(wa-input)", "filterGuideModules($event)");
        filter.addAttribute("(wa-clear)", "filterGuideModules($event)");
        content.add(filter);
        var grid = moduleGroup(content, "service-modules", "Service essentials");
        grid.add(guideModuleCard(
                "REST services",
                brandCode("@Path") + ", " + brandCode("@GET") + ", CORS, security, " + brandCode("ExceptionMapper")
                        + ", " + brandCode("RestInterceptor") + ".",
                "rest",
                "Rest/Basic"));
        grid.add(guideModuleCard(
                "REST client",
                brandCode("@Endpoint") + ", " + brandCode("RestClient&lt;S,R&gt;") + ", auth strategies, path params.",
                "rest-client",
                "RestClient/Basic"));
        grid.add(guideModuleCard(
                "Persistence",
                brandCode("Hibernate Reactive 5.1 CR3 and ORM 8 CR2") + ", " + brandCode("Mutiny") + ", "
                        + brandCode("DatabaseModule") + ", multi-db.",
                "persistence",
                "Persistence/Basic"));
        grid.add(guideModuleCard(
                "Health",
                brandCode("@Liveness") + ", " + brandCode("@Readiness") + ", " + brandCode("@Startup")
                        + ", env-var paths.",
                "health",
                "Health/Basic"));
        grid.add(guideModuleCard(
                "Config",
                brandCode("@ConfigProperty") + ", source priority, env-var overrides.",
                "config",
                "Config/Basic"));
        grid = moduleGroup(content, "network-modules", "HTTP & messaging");
        grid.add(guideModuleCard(
                "Vert.x core", brandCode("EventBus") + ", Verticles, Codecs, deployment.", "vertx", "Vertx/Basic"));
        grid.add(guideModuleCard(
                "Web server",
                "HTTP/HTTPS, " + brandCode("Router") + ", " + brandCode("BodyHandler") + ", 3 SPI hooks.",
                "web",
                "Web/Basic"));
        grid.add(guideModuleCard(
                "WebSockets", "RFC 6455, action routing, group broadcast.", "websockets", "WebSockets/Basic"));
        grid.add(guideModuleCard(
                "RabbitMQ", "Annotation-driven queues, exchanges, consumers.", "rabbitmq", "RabbitMQ/Basic"));
        grid.add(guideModuleCard(
                "Kafka",
                "Annotation-driven topics, consumers, publishers with Vert.x Kafka Client.",
                "kafka",
                "Kafka/Basic"));
        grid.add(guideModuleCard(
                "IBM MQ", "Annotation-driven queues, consumers, publishers with IBM MQ JMS.", "ibmmq", "IBMMQ/Basic"));
        grid = moduleGroup(content, "operations-modules", "Operations & APIs");
        grid.add(guideModuleCard(
                "Telemetry",
                brandCode("@Trace") + ", OTLP export, Log4j2 correlation.",
                "telemetry",
                "Telemetry/Basic"));
        grid.add(guideModuleCard(
                "Metrics",
                brandCode("@Counted") + ", " + brandCode("@Timed") + ", Prometheus endpoint.",
                "metrics",
                "Metrics/Basic"));
        grid.add(guideModuleCard(
                "OpenAPI + Swagger", "Auto-generated spec + browsable UI.", "openapi", "OpenAPI/Basic"));
        grid.add(guideModuleCard(
                "GraphQL", "SPI-driven HTTP + WebSocket + GraphiQL endpoints.", "graphql", "GraphQL/Basic"));
        grid.add(guideModuleCard(
                "Fault Tolerance",
                brandCode("@Retry") + ", " + brandCode("@CircuitBreaker") + ", " + brandCode("@Timeout") + ", "
                        + brandCode("@Bulkhead") + ".",
                "fault-tolerance",
                "FaultTolerance/Basic"));
        grid = moduleGroup(content, "injection-modules", "Injection & CDI");
        grid.add(guideModuleCard(
                "Inject (core)",
                brandCode("GuiceContext") + ", " + brandCode("ClassGraph") + ", lifecycle SPI, "
                        + brandCode("JobService") + ".",
                "inject",
                "Inject/Basic"));
        grid.add(guideModuleCard(
                "CDI bridge for migration and portability",
                "The optional bridge supports " + brandCode("@ApplicationScoped") + ", " + brandCode("@RequestScoped") + ", "
                        + "and selected " + brandCode("BeanManager") + " operations for shared components.",
                "cdi",
                "CDI/Basic"));

        var ctas = new WaCluster<>();
        ctas.setGap(PageSize.Small);
        ctas.add(buildCta("Explore capabilities", "capabilities", Variant.Brand, Appearance.Outlined));
        ctas.add(buildCta("Open the app builder", "builder", Variant.Neutral, Appearance.Outlined));
        ctas.add(browseExamplesButton());
        content.add(ctas);

        return guideStep("module-deep-dives", "find-find-a-module",
                "Find a module",
                "Filter by module or API name. Open a card for documentation or follow its example link.", content);
    }

    private WaCard<?> guideModuleCard(String title, String bodyHtml, String moduleId, String examplePath) {
        var card = new WaCard<>();
        card.setAppearance(Appearance.Outlined);
        card.addClass("feature-card module-choice");
        card.addAttribute("(click)", "!$any($event.target).closest('a, button, wa-button, wa-icon-button') && openReadme('"
                + moduleId + "', '" + escapeAngular(title) + "')");

        var header = new DivSimple<>();
        var headerCluster = new WaCluster<>();
        headerCluster.setGap(PageSize.Small);
        headerCluster.split();
        headerCluster.add(headingText("h3", "m", title));
        if (examplePath != null) {
            headerCluster.add(exampleHeaderIcon(examplePath));
        }
        header.add(headerCluster);
        card.withHeader(header);

        var stack = new WaStack<>();
        stack.setGap(PageSize.Small);

        var bodyCopy = bodyTextHtml(bodyHtml, "m");
        bodyCopy.setWaColorText("quiet");
        stack.add(bodyCopy);

        card.add(stack);

        var footer = new WaStack<>();
        footer.setGap(PageSize.Small);

        var cta = new WaButton<>();
        cta.setText(escapeAngular("View documentation →"));
        cta.setVariant(Variant.Brand);
        cta.setAppearance(Appearance.Outlined);
        cta.addAttribute("(click)", "openReadme('" + moduleId + "', '" + escapeAngular(title) + "')");
        footer.add(cta);
        card.withFooter(footer);

        return card;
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
                    'mail-client': 'https://raw.githubusercontent.com/GuicedEE/MailClient/refs/heads/master/README.md',
                    'hazelcast': 'https://raw.githubusercontent.com/GuicedEE/Hazelcast/refs/heads/master/README.md',
                    'graphql': 'https://raw.githubusercontent.com/GuicedEE/GraphQL/refs/heads/master/README.md'
                };
                """);
        return f;
    }

    @Override
    public List<String> methods() {
        var m = new ArrayList<>(super.methods());
        m.add("""
                filterGuideModules(event: any) {
                    this.filterPageContent(event, '.module-choice');
                    const query = event.type !== 'wa-clear' && !!event.target.value?.trim();
                    event.target.closest('.content-section').querySelectorAll('.guide-module-group')
                        .forEach((group: any) => {
                            group.open = query && !!group.querySelector('.module-choice:not([data-page-filter-hidden])');
                        });
                }
                """);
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
