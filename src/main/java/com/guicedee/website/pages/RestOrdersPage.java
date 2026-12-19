package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;


@NgComponent("guicedee-rest-orders")
@NgRoutable(path = "platform/rest-orders")
public class RestOrdersPage extends WebsitePage<RestOrdersPage> implements INgComponent<RestOrdersPage> {
    public RestOrdersPage() {
        add(buildRestOrdersSection());
    }

    private WaStack<?> buildRestOrdersSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        content.add(headingText("h2", "l", "Build an orders API"));
        content.add(richText("The following examples use an application-defined `OrderService` and order DTOs. The resource handles HTTP, while the service owns persistence and business rules. The [binding example](/platform/code-examples?example=Rest%2FBinding) shows how to supply a Guice implementation. The write route also needs a [security configuration](/platform/security) that supplies the `order:write` role.", "m"));
        content.add(sourceExample("Full REST resource with injection, CORS, and reactive returns", """
                        @Path("/api/orders")
                        @Cors(allowedOrigins = {"https://app.example.com"},
                              allowedMethods = {"GET", "POST"},
                              allowCredentials = true)
                        public class OrderResource {

                            @Inject
                            private OrderService orderService;

                            @GET
                            @Produces(MediaType.APPLICATION_JSON)
                            public Uni<List<Order>> listOrders(
                                    @QueryParam("status") String status,
                                    @QueryParam("page") @DefaultValue("1") int page) {
                                return orderService.findByStatus(status, page);
                            }

                            @POST
                            @Consumes(MediaType.APPLICATION_JSON)
                            @Produces(MediaType.APPLICATION_JSON)
                            @RolesAllowed("order:write")
                            public Uni<Response> createOrder(OrderRequest request) {
                                return orderService.create(request)
                                    .onItem().transform(order ->
                                        Response.status(201)
                                            .entity(order)
                                            .build());
                            }

                            @GET @Path("/{id}")
                            @Produces(MediaType.APPLICATION_JSON)
                            public Uni<Order> getOrder(@PathParam("id") String id) {
                                return orderService.findById(id);
                            }
                        }""", """
                        @Path("/api/orders")
                        @Cors(allowedOrigins = ["https://app.example.com"],
                              allowedMethods = ["GET", "POST"],
                              allowCredentials = true)
                        class OrderResource {

                            @Inject
                            lateinit var orderService: OrderService

                            @GET
                            @Produces(MediaType.APPLICATION_JSON)
                            fun listOrders(
                                    @QueryParam("status") status: String?,
                                    @QueryParam("page") @DefaultValue("1") page: Int): Uni<List<Order>> {
                                return orderService.findByStatus(status, page)
                            }

                            @POST
                            @Consumes(MediaType.APPLICATION_JSON)
                            @Produces(MediaType.APPLICATION_JSON)
                            @RolesAllowed("order:write")
                            fun createOrder(request: OrderRequest): Uni<Response> {
                                return orderService.create(request)
                                    .onItem().transform { order ->
                                        Response.status(201)
                                            .entity(order)
                                            .build() }
                            }

                            @GET @Path("/{id}")
                            @Produces(MediaType.APPLICATION_JSON)
                            fun getOrder(@PathParam("id") id: String): Uni<Order> {
                                return orderService.findById(id)
                            }
                        }"""));

        addGuideSubheading(content, "Trace a write through the service");
        content.add(richText("Send a JSON order that matches your `OrderRequest` with credentials for `order:write`. The resource transforms a successful result into a `201` response. Read the returned ID back through `GET /api/orders/{id}` and compare it with the saved order.", "m"));
        content.add(headingText("h2", "l", "Bound a search request"));
        content.add(richText("Replace the list method with this version to filter by status and limit pages to 100 orders. A negative page or oversized request returns `400` before the query runs.", "m"));
        content.add(infoNote("Use a stable sort order to keep results consistent across pages."));
        content.add(sourceExample("Validate pagination at the HTTP boundary", """
                @GET
                @Produces(MediaType.APPLICATION_JSON)
                public Uni<Response> list(@QueryParam("status") String status,
                        @DefaultValue("1") @QueryParam("page") int page,
                        @DefaultValue("25") @QueryParam("size") int size) {
                    if (page < 1 || size < 1 || size > 100) {
                        return Uni.createFrom().item(Response.status(400)
                            .entity(Map.of("code", "invalid_page")).build());
                    }
                    return orderService.search(status, page, size)
                        .map(orders -> Response.ok(orders).build());
                }""", """
                @GET
                @Produces(MediaType.APPLICATION_JSON)
                fun list(@QueryParam("status") status: String?,
                         @DefaultValue("1") @QueryParam("page") page: Int,
                         @DefaultValue("25") @QueryParam("size") size: Int): Uni<Response> {
                    if (page < 1 || size !in 1..100) {
                        return Uni.createFrom().item(Response.status(400)
                            .entity(mapOf("code" to "invalid_page")).build())
                    }
                    return orderService.search(status, page, size)
                        .map { orders -> Response.ok(orders).build() }
                }"""));

        addGuideSubheading(content, "Test the page boundaries");
        content.add(codeBlockWithTitle("Check both sides of the limit", """
                curl -i 'http://localhost:8080/api/orders?status=paid&page=1&size=100'
                # Expect 200 with a JSON array
                curl -i 'http://localhost:8080/api/orders?size=101'
                # Expect 400 with {"code":"invalid_page"}""", "bash"));

        content.add(richText("Also try `page=0` and `size=0`. Verify that neither calls the service. Omit both parameters to request the first 25 matches. For equal timestamps, sort by order ID as a second key so rows keep their relative order.", "m"));
        return platformPage(PlatformTopic.REST_ORDERS,
                "Build a reactive orders resource",
                "Bind incoming requests to a service, restrict writes and validate list queries before they reach storage.",
                content);
    }
}
