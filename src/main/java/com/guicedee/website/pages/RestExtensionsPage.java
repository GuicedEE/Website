package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;


@NgComponent("guicedee-rest-extensions")
@NgRoutable(path = "platform/rest-extensions")
public class RestExtensionsPage extends WebsitePage<RestExtensionsPage> implements INgComponent<RestExtensionsPage> {
    public RestExtensionsPage() {
        add(buildRestExtensionsSection());
    }

    private WaStack<?> buildRestExtensionsSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        content.add(headingText("h2", "l", "Choose a REST extension"));
        content.add(richText("Start with the route and its parameters. Use a reactive return when the service completes asynchronously.", "m"));
        var routes = new WaGrid<>();
        routes.setMinColumnSize("14rem");
        routes.setGap(PageSize.Small);
        routes.add(usageCardHtml(
                "Zero-config routes",
                brandCode("@Path") + ", " + brandCode("@GET") + ", " + brandCode("@POST") + ", " + brandCode("@PUT")
                        + ", " + brandCode("@DELETE") + ", " + brandCode("@PATCH") + " — "
                        + brandCode("OperationRegistry") + " scans " + brandCode("ClassGraph") + " results "
                        + "and maps them to " + brandCode("Vert.x") + " routes at startup. No registration code.",
                null,
                "Request /hello/Ada on this resource to receive Hello Ada. The class supplies the base path and the method captures the last segment.",
                sourceUsage("@Path(\"/hello\")\npublic class GreetingResource {\n    @GET @Path(\"/{name}\")\n    public String greet(@PathParam(\"name\") String name) {\n        return \"Hello \" + name;\n    }\n}",
                        "@Path(\"/hello\")\nclass GreetingResource {\n    @GET @Path(\"/{name}\")\n    fun greet(@PathParam(\"name\") name: String): String = \"Hello $name\"\n}")));

        routes.add(usageCardHtml(
                "Full parameter binding",
                brandCode("@PathParam") + ", " + brandCode("@QueryParam") + ", " + brandCode("@HeaderParam") + ", "
                        + brandCode("@CookieParam") + ", " + brandCode("@FormParam") + ", " + brandCode("@MatrixParam")
                        + ", " + brandCode("@BeanParam") + " — "
                        + "all Jakarta REST parameter annotations are supported.",
                null,
                "On an orders resource, GET /orders/42?expand=true binds 42 to id and true to expand. Omit the query to use the default.",
                sourceUsage("@GET @Path(\"/{id}\")\npublic Order find(@PathParam(\"id\") long id,\n                  @DefaultValue(\"false\") @QueryParam(\"expand\") boolean expand) {\n    return orders.find(id, expand);\n}",
                        "@GET @Path(\"/{id}\")\nfun find(\n    @PathParam(\"id\") id: Long,\n    @DefaultValue(\"false\") @QueryParam(\"expand\") expand: Boolean\n): Order = orders.find(id, expand)")));

        routes.add(usageCardHtml(
                "Reactive returns",
                "Return " + brandCode("Uni&lt;T&gt;") + ", " + brandCode("Future&lt;T&gt;")
                        + ", or plain values. Reactive types run on the event loop; "
                        + "blocking methods are dispatched to a worker pool automatically.",
                null,
                "Transform the service’s Uni without waiting on the request thread. The client receives the status when the lookup completes.",
                sourceUsage("@GET @Path(\"/{id}\")\npublic Uni<String> status(@PathParam(\"id\") long id) {\n    return orders.findAsync(id).map(Order::status);\n}",
                        "@GET @Path(\"/{id}\")\nfun status(@PathParam(\"id\") id: Long): Uni<String> =\n    orders.findAsync(id).map { it.status() }")));

        content.add(routes);
        content.add(headingText("h2", "l", "Apply policies across requests"));
        content.add(richText("Use [CORS](/platform/rest-cors) to control browser access, an interceptor for work around a request and a mapper for a shared error response.", "m"));
        var policies = new WaGrid<>();
        policies.setMinColumnSize("14rem");
        policies.setGap(PageSize.Small);
        policies.add(usageCardHtml(
                "@Cors annotation",
                "Apply CORS at class or method level. Configures allowed origins, methods, headers, "
                        + "credentials, and max age. Override any value with " + brandCode("REST_CORS_*")
                        + " env vars.",
                null,
                "Allow the storefront to read orders. Send an OPTIONS preflight with the storefront origin and check the allow-origin header.",
                sourceUsage("@Path(\"/orders\")\n@Cors(allowedOrigins = {\"https://app.example.com\"},\n      allowedMethods = {\"GET\"})\npublic class Orders { /* GET methods */ }",
                        "@Path(\"/orders\")\n@Cors(allowedOrigins = [\"https://app.example.com\"],\n      allowedMethods = [\"GET\"])\nclass Orders { /* GET methods */ }")));

        policies.add(usageCardHtml(
                "RestInterceptor SPI",
                "Hook into request start/end for logging, metrics, or cross-cutting concerns. " + "Implement "
                        + brandCode("onStart()") + " and " + brandCode("onEnd()") + " — both return "
                        + brandCode("Future&lt;Boolean&gt;") + ".",
                null,
                "Implement RestInterceptor and register the provider in your module. Complete both hooks so request processing can continue.",
                sourceUsage("public Future<Boolean> onStart() {\n    log.debug(\"Request started\");\n    return Future.succeededFuture(true);\n}\npublic Future<Boolean> onEnd() {\n    log.debug(\"Request finished\");\n    return Future.succeededFuture(true);\n}",
                        "override fun onStart(): Future<Boolean> {\n    log.debug(\"Request started\")\n    return Future.succeededFuture(true)\n}\n\noverride fun onEnd(): Future<Boolean> {\n    log.debug(\"Request finished\")\n    return Future.succeededFuture(true)\n}")));

        policies.add(usageCardHtml(
                "ExceptionMapper",
                "Standard " + brandCode("ExceptionMapper") + " SPI with cause-chain traversal. "
                        + "Map exceptions to HTTP status codes and error response bodies.",
                null,
                "Translate an application exception into a stable HTTP result. Request an unknown order and check for 404.",
                sourceUsage("@Provider\npublic class MissingOrderMapper implements ExceptionMapper<MissingOrder> {\n    public Response toResponse(MissingOrder error) {\n        return Response.status(404).entity(\"Order not found\").build();\n    }\n}",
                        "@Provider\nclass MissingOrderMapper : ExceptionMapper<MissingOrder> {\n    override fun toResponse(error: MissingOrder): Response =\n        Response.status(404).entity(\"Order not found\").build()\n}")));

        content.add(policies);
        content.add(headingText("h2", "l", "Control execution and responses"));
        content.add(richText("Choose a worker pool for blocking work. When the caller needs a status or a header specific to one operation, build a response in the resource.", "m"));
        var responses = new WaGrid<>();
        responses.setMinColumnSize("14rem");
        responses.setGap(PageSize.Small);
        responses.add(usageCardHtml(
                "@Verticle worker pools",
                "Resources in " + brandCode("@Verticle")
                        + "-annotated packages automatically use their named worker pool. "
                        + "Isolate API groups with different threading and pool sizes.",
                null,
                "Place this in package-info.java alongside blocking report resources. Size the pool against the capacity of the downstream service.",
                fixedUsage("@Verticle(value = \"reports\", threadingModel = ThreadingModel.WORKER,\n          workerPoolSize = 4, capabilities = {Capabilities.Rest})\npackage example.reports;", "package")));

        responses.add(usageCardHtml(
                "JAX-RS Response",
                "Return " + brandCode("Response") + " for full control over status codes, "
                        + "headers, and entity bodies. Works alongside reactive returns.",
                null,
                "After saving an order, return 201 with a Location header. The client can follow that URI to retrieve the order.",
                sourceUsage("@POST\npublic Response create(Order input) {\n    Order saved = orders.save(input);\n    URI location = URI.create(\"/orders/\" + saved.id());\n    return Response.created(location).entity(saved).build();\n}",
                        "@POST\nfun create(input: Order): Response {\n    val saved = orders.save(input)\n    val location = URI.create(\"/orders/\" + saved.id())\n    return Response.created(location).entity(saved).build()\n}")));

        content.add(responses);
        return platformPage(PlatformTopic.REST_EXTENSIONS,
                "Choose a REST extension",
                "Open a card to compare Java and Kotlin implementations and see how to test each one.",
                content);
    }
}
