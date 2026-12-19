package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;


@NgComponent("guicedee-rest-services")
@NgRoutable(path = "platform/rest-services")
public class RestServicesPage extends WebsitePage<RestServicesPage> implements INgComponent<RestServicesPage> {
    public RestServicesPage() {
        add(buildRestServicesSection());
    }

    private WaStack<?> buildRestServicesSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        content.add(richText("Write a method, annotate it with `@GET` and return the value you want the caller to receive. Guiced discovers Jakarta REST resources at startup, creates them through Guice and routes requests through Vert.x 5.", "m"));
        content.add(richText("Continue with the [orders resource](/platform/rest-orders) and [retry handling](/platform/rest-retries), or look up [REST extensions](/platform/rest-extensions), [outbound calls](/platform/rest-client) and [browser access](/platform/rest-cors).", "m"));

        content.add(headingText("h2", "l", "Run a first request"));
        content.add(richText("Start with the [REST project](/platform/code-examples?example=Rest%2FBasic). Choose **Browse Project** to inspect the module descriptor and resource, or download the ZIP and run the Java class `HelloWorld` from your IDE. With the default HTTP port, this request exercises both route discovery and path binding.", "m"));
        content.add(codeBlockWithTitle("Check the route before adding business logic", """
                curl -i http://localhost:8080/hello/Sam
                # Expect HTTP 200 and the body Hello! Sam""", "bash"));

        content.add(headingText("h2", "l", "Choose a return type"));
        content.add(richText("For a simple lookup, return the result directly. These two methods expose the same order status as plain text and as part of a JSON object.", "m"));
        content.add(sourceExample("Return text or an object", """
                @Path("/orders")
                public class Orders {
                    public record Order(String id, String status) {}

                    @GET @Path("/42/status")
                    @Produces(MediaType.TEXT_PLAIN)
                    public String status() {
                        return "packed";
                    }

                    @GET @Path("/42")
                    @Produces(MediaType.APPLICATION_JSON)
                    public Order order() {
                        return new Order("42", status());
                    }
                }""", """
                @Path("/orders")
                class Orders {
                    data class Order(val id: String, val status: String)

                    @GET @Path("/42/status")
                    @Produces(MediaType.TEXT_PLAIN)
                    fun status(): String = "packed"

                    @GET @Path("/42")
                    @Produces(MediaType.APPLICATION_JSON)
                    fun order(): Order = Order("42", status())
                }"""));
        addGuideSubheading(content, "Inspect the response headers");
        content.add(richText("After adding the resource, call both paths with `curl -i`. Check the media type as well as the body. A client expecting a JSON object cannot read the plain status as an order.", "m"));
        content.add(codeBlockWithTitle("What the caller receives", """
                GET /orders/42/status
                200 OK
                Content-Type: text/plain

                packed

                GET /orders/42
                200 OK
                Content-Type: application/json

                {"id":"42","status":"packed"}""", "http"));
        addGuideSubheading(content, "Match the result to the HTTP contract");
        content.add(richText("""
                - **Text** — Return a `String` with `@Produces(MediaType.TEXT_PLAIN)` for raw UTF-8 text. With JSON, the same string includes quotes.
                - **JSON** — Return a record, DTO or map for an object, or a `List<Order>` for an array. JSON is the default. An empty list gives `200 OK` with `[]`.
                - **Files** — Return `byte[]` (Kotlin `ByteArray`) to send the bytes unchanged. Set `@Produces("application/pdf")` for a PDF. The default for bytes is `application/octet-stream`.
                - **No body** — A `void` method or a `null` result gives `204 No Content`. For a missing order, choose `404` explicitly.
                - **Custom status or headers** — Return a Jakarta REST `Response`. For example, `Response.created(uri).entity(order).build()` sends `201 Created`, a `Location` header and the order as the body.
                - **Asynchronous work** — Return a Mutiny `Uni<T>` or Vert.x `Future<T>`. Guiced subscribes to the Uni or waits for the Future to complete, then handles the value using the same rules. Use `Uni<Response>` or `Future<Response>` when the result also determines the status or headers.
                """, "m"));

        content.add(headingText("h2", "l", "Send an error body"));
        content.add(richText("Keep the success type as `Order` and throw a `WebApplicationException` with a response when the lookup fails. Replace the fixed `order()` method above with this version. A request for `/orders/99` now returns `404 Not Found` with a JSON error object.", "m"));
        content.add(sourceExample("Return an order or throw a 404 with a body", """
                @GET @Path("/{id}")
                @Produces(MediaType.APPLICATION_JSON)
                public Order order(@PathParam("id") String id) {
                    if (!"42".equals(id)) {
                        throw new WebApplicationException(Response.status(404)
                            .type(MediaType.APPLICATION_JSON)
                            .entity(Map.of("code", "order_not_found"))
                            .build());
                    }
                    return new Order(id, status());
                }""", """
                @GET @Path("/{id}")
                @Produces(MediaType.APPLICATION_JSON)
                fun order(@PathParam("id") id: String): Order {
                    if (id != "42") {
                        throw WebApplicationException(Response.status(404)
                            .type(MediaType.APPLICATION_JSON)
                            .entity(mapOf("code" to "order_not_found"))
                            .build())
                    }
                    return Order(id, status())
                }"""));
        content.add(codeBlockWithTitle("Missing order", """
                HTTP/1.1 404 Not Found
                Content-Type: application/json

                {"code":"order_not_found"}""", "http"));
        content.add(richText("For a text body, use `.type(MediaType.TEXT_PLAIN).entity(\"Order not found\")`. For a typed JSON body, pass an error DTO to `entity()`. If the method already returns `Response`, you can return the built response directly.", "m"));
        return platformPage(PlatformTopic.REST_SERVICES,
                "Build a REST API with Jakarta REST",
                "Run a first request, compare text and JSON responses and give a missing order an explicit error body.",
                content);
    }
}
