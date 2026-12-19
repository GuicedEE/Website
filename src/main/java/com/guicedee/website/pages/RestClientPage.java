package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;


@NgComponent("guicedee-rest-client")
@NgRoutable(path = "platform/rest-client")
public class RestClientPage extends WebsitePage<RestClientPage> implements INgComponent<RestClientPage> {
    public RestClientPage() {
        add(buildRestClientSection());
    }

    private WaStack<?> buildRestClientSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        content.add(headingText("h2", "l", "Call an inventory service"));
        content.add(richText("Add `com.guicedee:rest-client` to check stock before confirming an order. This example forwards a request ID for tracing and returns a `Uni` that the caller can compose with the next step. Replace the example URL and payload types with your inventory contract.", "m"));
        addGuideSubheading(content, "Bind the inventory endpoint");
        content.add(richText("Use the same binding name wherever you inject this client. The first type parameter describes the outgoing query and the second describes the expected response. Set the endpoint URL to your inventory service before sending a request.", "m"));
        content.add(sourceExample("Forward a request ID to a typed REST client", """
                public class InventoryService {
                    @Inject @Named("inventory-check")
                    @Endpoint(url = "https://inventory.example.com/availability",
                              method = "POST", options = @EndpointOptions(connectTimeout = 3000))
                    private RestClient<StockQuery, Availability> inventory;

                    public Uni<Availability> check(StockQuery query, String requestId) {
                        return inventory.send(query, Map.of("X-Request-Id", requestId), Map.of());
                    }
                }""", """
                class InventoryService {
                    @Inject @Named("inventory-check")
                    @field:Endpoint(url = "https://inventory.example.com/availability",
                        method = "POST", options = EndpointOptions(connectTimeout = 3000))
                    lateinit var inventory: RestClient<StockQuery, Availability>

                    fun check(query: StockQuery, requestId: String): Uni<Availability> =
                        inventory.send(query, mapOf("X-Request-Id" to requestId), emptyMap())
                }"""));

        content.add(headingText("h2", "l", "Compose the stock check"));
        content.add(richText("In the checkout service, chain the next asynchronous operation from the returned `Uni`. Here `reserve` and `outOfStock` are application methods that both return `Uni<CheckoutResult>`.", "m"));
        content.add(sourceExample("Reserve only available stock", """
                return inventoryService.check(query, requestId)
                    .chain(stock -> stock.available() ? reserve(query) : outOfStock(query));""", """
                return inventoryService.check(query, requestId)
                    .chain { stock -> if (stock.available()) reserve(query) else outOfStock(query) }"""));
        content.add(headingText("h2", "l", "Verify request forwarding and failures"));
        content.add(richText("Point the client at a test endpoint. Capture the POST body and compare its `X-Request-Id` with the incoming request. Return an unavailable item and verify that no reservation occurs. Then stop the endpoint and check the failure path separately.", "m"));
        content.add(richText("A stock count of zero is a valid business result. If the lookup times out, surface the temporary failure separately so the user can retry. Explore the [REST client project](/platform/code-examples?example=RestClient%2FBasic) for the full client setup.", "m"));
        return platformPage(PlatformTopic.REST_CLIENT,
                "Check inventory before checkout",
                "Call another service from the orders API and keep the request ID visible across both calls.",
                content);
    }
}
