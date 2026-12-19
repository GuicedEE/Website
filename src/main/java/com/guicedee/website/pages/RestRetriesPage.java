package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;


@NgComponent("guicedee-rest-retries")
@NgRoutable(path = "platform/rest-retries")
public class RestRetriesPage extends WebsitePage<RestRetriesPage> implements INgComponent<RestRetriesPage> {
    public RestRetriesPage() {
        add(buildRestRetriesSection());
    }

    private WaStack<?> buildRestRetriesSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        content.add(headingText("h2", "l", "Handle retried orders"));
        content.add(richText("A checkout client can time out after the order has already been saved. Replace the create method in the [orders resource](/platform/rest-orders) with this version to pass an `Idempotency-Key` to the service. The client generates one key per checkout and reuses it on retries.", "m"));
        content.add(sourceExample("Return the saved order on a retry", """
                @POST
                @RolesAllowed("order:write")
                @Consumes(MediaType.APPLICATION_JSON)
                @Produces(MediaType.APPLICATION_JSON)
                public Uni<Response> create(@HeaderParam("Idempotency-Key") String key,
                                            OrderRequest request) {
                    if (key == null || key.isBlank() || key.length() > 128) {
                        return Uni.createFrom().item(Response.status(400).build());
                    }
                    return orderService.createOnce(key, request)
                        .map(result -> Response.status(result.created() ? 201 : 200)
                            .entity(result.order()).build());
                }""", """
                @POST
                @RolesAllowed("order:write")
                @Consumes(MediaType.APPLICATION_JSON)
                @Produces(MediaType.APPLICATION_JSON)
                fun create(@HeaderParam("Idempotency-Key") key: String?,
                           request: OrderRequest): Uni<Response> {
                    if (key.isNullOrBlank() || key.length > 128) {
                        return Uni.createFrom().item(Response.status(400).build())
                    }
                    return orderService.createOnce(key, request)
                        .map { result -> Response.status(if (result.created) 201 else 200)
                            .entity(result.order).build() }
                }"""));

        addGuideSubheading(content, "Store the key with the order");
        content.add(richText("Implement `createOnce` in your service. Scope the key to the authenticated customer, enforce a unique constraint on that pair and store the request fingerprint and order ID in the same transaction. A concurrent retry with the same payload should resolve to the same order. A changed payload under an existing key raises the application’s `OrderConflict` exception.", "m"));
        content.add(headingText("h2", "l", "Return consistent errors"));
        content.add(richText("Use an `ExceptionMapper<OrderConflict>` to turn the same service exception into a `409` across endpoints. This works for thrown exceptions, failed Uni results and failed Futures. A `WebApplicationException` that already carries a body takes precedence. Without a mapper or an explicit body, the default error text can expose the exception message.", "m"));
        content.add(sourceExample("Map a checkout conflict to JSON", """
                @Provider
                public class OrderConflictMapper implements ExceptionMapper<OrderConflict> {
                    @Override
                    public Response toResponse(OrderConflict failure) {
                        return Response.status(409).type(MediaType.APPLICATION_JSON)
                            .entity(Map.of("code", "order_key_conflict")).build();
                    }
                }""", """
                @Provider
                class OrderConflictMapper : ExceptionMapper<OrderConflict> {
                    override fun toResponse(failure: OrderConflict): Response =
                        Response.status(409).type(MediaType.APPLICATION_JSON)
                            .entity(mapOf("code" to "order_key_conflict")).build()
                }"""));

        content.add(richText("Guiced discovers `@Provider` classes alongside your resources. If your Jakarta REST application lists components explicitly, include the mapper in `getClasses()` or `getSingletons()`.", "m"));
        content.add(headingText("h2", "l", "Verify the replay and conflict paths"));
        content.add(richText("Test with an authorized checkout client. Send the same request twice and check for `201` then `200` with the same ID. Change the quantity and reuse the key to exercise the `409` response. The order count should stay at one.", "m"));
        content.add(richText("Then submit two identical requests concurrently with a fresh key. Check the database for a single order and compare both returned IDs. Repeat without a key and expect `400` before the service runs.", "m"));
        return platformPage(PlatformTopic.REST_RETRIES,
                "Prevent duplicate orders",
                "Extend the orders API so a checkout client can safely repeat a write after losing the first response.",
                content);
    }
}
