package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-vertx-deployment")
@NgRoutable(path = "platform/vertx-deployment")
public class VertxDeploymentPage extends WebsitePage<VertxDeploymentPage> implements INgComponent<VertxDeploymentPage> {
    public VertxDeploymentPage() {
        add(buildVertxDeploymentSection());
    }

    private WaStack<?> buildVertxDeploymentSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        var intro = bodyTextHtml(
                "The " + brandCode("Vert.x 5")
                        + " HTTP server, router, and verticle infrastructure are fully managed by Guiced. "
                        + "Three SPI extension points let you customize every layer. Per-verticle isolation means you can run "
                        + "different API groups on separate worker pools with their own threading models.",
                "m");
        intro.setWaColorText("quiet");
        content.add(intro);

        content.add(headingText("h2", "l", "Start one HTTP listener"));
        content.add(richText("The [REST example](/platform/code-examples?example=Rest%2FBasic) already pulls in the Web module. Run `HelloWorld` with the settings below and let GuicedEE start the listener. For a service that only consumes events, you can disable both HTTP and HTTPS when using the Web module.", "m"));
        content.add(codeBlockWithTitle("Local listener · .env.local", """
                HTTP_ENABLED=true
                HTTP_HOST=127.0.0.1
                HTTP_PORT=9000
                HTTPS_ENABLED=false""", "properties"));
        content.add(codeBlockWithTitle("Verify the listener and route", """
                curl -i http://127.0.0.1:9000/hello/Sam
                # HTTP 200 with Hello! Sam""", "bash"));

        content.add(richText("If the connection is refused, check startup, address and port. For a `404`, check the path and resource package scanning.", "m"));
        content.add(infoNote("In containers, bind to an interface the ingress can reach and match its target port to `HTTP_PORT`."));
        content.add(headingText("h2", "l", "Isolate blocking work"));
        content.add(richText("Imagine the payments endpoint calls a blocking bank SDK. Give it a named worker pool and keep non-blocking routes on their event loops. Start with a pool sized to the downstream connection limit and measure queue time under load.", "m"));
        content.add(kotlinNote("Keep the package annotation in `src/main/java/com/example/payments/package-info.java`. Kotlin resources in `src/main/kotlin/com/example/payments` share the same worker pool."));
        content.add(codeBlockWithTitle("Isolating APIs with @Verticle worker pools", """
                        // package-info.java — isolate the payments API
                        @Verticle(value = "payments-pool",
                                  threadingModel = ThreadingModel.WORKER,
                                  defaultInstances = 2,
                                  workerPoolSize = 16,
                                  maxWorkerExecuteTime = 30,
                                  maxWorkerExecuteTimeUnit = TimeUnit.SECONDS,
                                  capabilities = {Capabilities.Rest, Capabilities.Persistence})
                        package com.example.payments;

                        import com.guicedee.vertx.spi.Verticle;
                        import com.guicedee.vertx.spi.Verticle.Capabilities;
                        import io.vertx.core.ThreadingModel;
                        import java.util.concurrent.TimeUnit;

                        // Any @Path resource in com.example.payments gets its own
                        // worker pool and sub-router — isolated from other API groups."""));

        content.add(richText("The two instances share the named pool. `maxWorkerExecuteTime` controls blocked-thread diagnostics. Give the bank client its own request timeout, then test a slow response while polling an unrelated endpoint. Inspect both latency and pool saturation before adjusting `VERTX_VERTICLE_WORKER_POOL_SIZE`.", "m"));
        content.add(headingText("h2", "l", "Send work over the event bus"));
        content.add(richText("Use a request when the caller needs an answer. These two classes share the address `order.status` and exchange strings. The example uses a local lookup so you can check the wiring before connecting a database.", "m"));
        content.add(sourceExample("Ask for the status of an order", """
                public class OrderLookup {
                    @Inject @Named("order.status")
                    private VertxEventPublisher<String> status;

                    public Future<String> find(String id) {
                        return status.<String>request(id);
                    }
                }

                public class StatusConsumer {
                    @VertxEventDefinition("order.status")
                    public String lookup(Message<String> message) {
                        return "A42".equals(message.body()) ? "shipped" : "unknown";
                    }
                }""", """
                class OrderLookup {
                    @Inject @Named("order.status")
                    lateinit var status: VertxEventPublisher<String>

                    fun find(id: String): Future<String> = status.request<String>(id)
                }

                class StatusConsumer {
                    @VertxEventDefinition("order.status")
                    fun lookup(message: Message<String>): String =
                        if (message.body() == "A42") "shipped" else "unknown"
                }"""));

        content.add(richText("Call `find(\"A42\")` after startup and expect the Vert.x `Future` to complete with `shipped`. A failed request means the lookup could not complete. Keep that distinct from the normal `unknown` reply. The [event bus project](/platform/code-examples?example=Vertx%2FBasic) also shows `send` for one receiving consumer and `publish` for all current subscribers.", "m"));
        content.add(headingText("h2", "l", "Choose an extension point"));
        // Deployment features grid
        var features = new WaGrid<>();
        features.setMinColumnSize("14rem");
        features.setGap(PageSize.Small);

        features.add(usageCardHtml(
                "Auto-start HTTP/HTTPS",
                brandCode("VertxWebServerPostStartup") + " runs as " + brandCode("IGuicePostStartup")
                        + ". Creates HTTP and HTTPS servers "
                        + "from environment config. Compression level 9, TCP keepalive, and configurable limits.",
                null,
                "Set the port before startup. Check the bound address in the logs and call an existing route on 8081.",
                fixedUsage("HTTP_PORT=8081 java -jar orders.jar", "bash")));

        features.add(usageCardHtml(
                "VertxHttpServerOptionsConfigurator",
                "SPI to customize " + brandCode("HttpServerOptions") + " before servers are created. "
                        + "Set idle timeouts, buffer sizes, ALPN, or any " + brandCode("Vert.x") + " option.",
                null,
                "Set an idle timeout before the listener binds. Return the modified options from your configurator.",
                sourceUsage("public HttpServerOptions builder(HttpServerOptions opts) {\n    return opts.setIdleTimeout(60);\n}",
                        "override fun builder(opts: HttpServerOptions): HttpServerOptions =\n    opts.setIdleTimeout(60)")));

        features.add(usageCardHtml(
                "VertxHttpServerConfigurator",
                "SPI to configure " + brandCode("HttpServer") + " instances after creation. "
                        + "Add connection handlers, WebSocket upgrade logic, or metrics hooks.",
                null,
                "Attach a connection counter to the server. Open a new connection to check the counter independently of request volume.",
                sourceUsage("server.connectionHandler(connection -> connections.incrementAndGet());",
                        "server.connectionHandler { connections.incrementAndGet() }")));

        features.add(usageCardHtml(
                "VertxRouterConfigurator",
                "SPI to add routes and middleware to the " + brandCode("Router") + ". Sorted by "
                        + brandCode("sortOrder()") + " — " + "infrastructure runs first, application routes later.",
                null,
                "Add a lightweight route in the router provider and test it with GET /ping.",
                sourceUsage("public Router builder(Router router) {\n    router.get(\"/ping\").handler(ctx -> ctx.end(\"pong\"));\n    return router;\n}",
                        "override fun builder(router: Router): Router {\n    router.get(\"/ping\").handler { ctx -> ctx.end(\"pong\") }\n    return router\n}")));

        features.add(usageCardHtml(
                "@Verticle annotation",
                "Annotate a package to create an isolated verticle with its own worker pool, "
                        + "threading model, instance count, and HA settings.",
                null,
                "Declare a worker verticle in package-info.java. Keep blocking payment handlers in that package.",
                fixedUsage("@Verticle(value = \"payments\", threadingModel = ThreadingModel.WORKER,\n          workerPoolSize = 8)\npackage example.payments;", "package")));

        features.add(usageCardHtml(
                "Per-verticle sub-routers",
                brandCode("VertxRouterConfigurator") + " implementations in " + brandCode("@Verticle")
                        + " packages get their own " + brandCode("Router") + ", "
                        + "mounted as a sub-router on the main " + brandCode("Router") + ".",
                null,
                "Register a route on the router supplied to the payments package. Request it relative to the sub-router’s mount path.",
                sourceUsage("router.get(\"/status\").handler(ctx -> ctx.end(\"ready\"));",
                        "router.get(\"/status\").handler { ctx -> ctx.end(\"ready\") }")));

        features.add(usageCard(
                "Capabilities enum",
                "@Verticle can declare capabilities: Rest, RabbitMQ, Kafka, IBM MQ, Web, Telemetry, Persistence, "
                        + "Sockets, OpenAPI, Swagger, and more. Each maps to its module package.",
                null,
                "Declare the features used by the orders package and include both corresponding modules in the build.",
                fixedUsage("@Verticle(value = \"orders\", capabilities = {Capabilities.Rest, Capabilities.Persistence})\npackage example.orders;", "package")));

        features.add(usageCardHtml(
                "Startup flow control",
                brandCode("IGuicePostStartup") + " hooks use " + brandCode("sortOrder()")
                        + " for deterministic startup. "
                        + "Web server starts early (MIN_VALUE + 500), your routes register after.",
                null,
                "Give a post-startup provider a later order than the listener. Check the startup log to verify the sequence.",
                sourceUsage("@Override\npublic Integer sortOrder() { return 1000; }",
                        "override fun sortOrder(): Int = 1000")));

        var extensions = pageDetails("Server lifecycle, routing and verticle capabilities");
        extensions.setOpen(false);
        extensions.add(features);
        content.add(extensions);

        content.add(richText("To change connection defaults before the listener binds, implement `VertxHttpServerOptionsConfigurator`. To intercept a request or serve a file, implement `VertxRouterConfigurator`. Register each provider you use in the application module.", "m"));
        // SPI example
        content.add(optionalSourceExample("Customizing the HTTP server via SPI", """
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

        content.add(headingText("h2", "l", "Add middleware and static files"));
        content.add(richText("Here the middleware tags API responses and calls `next()` to continue to the resource. The static route serves files packaged under `src/main/resources/webroot`.", "m"));
        // Router SPI
        content.add(optionalSourceExample("Adding middleware with VertxRouterConfigurator", """
                        public class ApiMiddleware
                                implements VertxRouterConfigurator<ApiMiddleware> {

                            @Override
                            public Router builder(Router router) {
                                // Add a response header before routing
                                router.route("/api/*").handler(ctx -> {
                                    ctx.response().putHeader("X-Service", "orders");
                                    ctx.next();
                                });

                                // Static files
                                router.route("/static/*")
                                    .handler(StaticHandler.create("webroot"));

                                return router;
                            }

                            @Override
                            public Integer sortOrder() {
                                return 100;  // infrastructure runs early
                            }
                        }""", """
                        class ApiMiddleware : VertxRouterConfigurator<ApiMiddleware> {

                            override fun builder(router: Router): Router {
                                // Add a response header before routing
                                router.route("/api/*").handler { ctx ->
                                    ctx.response().putHeader("X-Service", "orders")
                                    ctx.next()
                                }

                                // Static files
                                router.route("/static/*")
                                    .handler(StaticHandler.create("webroot"))

                                return router
                            }

                            override fun sortOrder(): Int {
                                return 100  // infrastructure runs early
                            }
                        }"""));

        content.add(moduleExample("module-info.java · Register both providers", """
                module com.example.web {
                    requires com.guicedee.guicedinjection;
                    requires com.guicedee.vertx.web;
                    opens com.example.web to com.google.guice;

                    provides com.guicedee.vertx.web.spi.VertxHttpServerOptionsConfigurator
                        with com.example.web.MyServerOptions;
                    provides com.guicedee.vertx.web.spi.VertxRouterConfigurator
                        with com.example.web.ApiMiddleware;
                }"""));
        content.add(richText("Place a file called `version.txt` in the webroot. Request `/static/version.txt`, then call `/api/orders` with `curl -i` and look for `X-Service: orders`. If the header is missing, check the provider declaration and the order in which handlers run.", "m"));
        content.add(headingText("h2", "l", "Release and verify"));
        content.add(richText("When your service terminates TLS, configure the HTTPS listener and mount the keystore where the service can read it. Supply its password through your [secret provider](/platform/configuration#find-keep-secrets-secure). If a gateway terminates TLS, point it at the internal listener instead.", "m"));
        // Environment variables table
        content.add(codeBlockWithTitle("HTTPS listener with a 1 MiB request limit", """
                        # HTTP server
                        HTTP_ENABLED=false

                        # HTTPS server
                        HTTPS_ENABLED=true
                        HTTPS_PORT=8443
                        HTTPS_KEYSTORE=/etc/ssl/keystore.p12

                        # Body handler
                        VERTX_MAX_BODY_SIZE=1048576""", "properties"));

        content.add(richText("Before shifting traffic, verify the certificate and the route from the ingress, send a request larger than the configured body limit, then confirm that a normal request still works. During a rolling update, drain in-flight requests before shutting down the instance. Compare error rates and latency with the previous version in [Telemetry](/platform/telemetry).", "m"));
        content.add(richText("For a gateway or a binary service contract, explore the [HTTP proxy](/platform/code-examples?example=Vertx%2FHttpProxy) and [gRPC](/platform/code-examples?example=Vertx%2FGrpc) projects.", "m"));
        return platformPage(PlatformTopic.VERTX_DEPLOYMENT,
                "HTTP/HTTPS servers, verticles, and SPI extension points",
                "Three SPI hooks to customize the server, per-verticle isolation for API groups, and environment-driven configuration.",
                content);
    }
}
