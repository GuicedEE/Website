package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-guide-event-bus")
@NgRoutable(path = "guides/event-bus")
public class EventBusGuidePage extends ConnectionGuide<EventBusGuidePage> implements INgComponent<EventBusGuidePage> {
    public EventBusGuidePage() {
        var content = new WaStack<>();
        content.add(headingText("h2", "l", "Register an address"));
        content.add(richText("Add `com.guicedee:vertx` and declare `requires com.guicedee.vertx;`. Put the consumer in a package Guiced scans at startup. Start with a fixed order so you can verify delivery independently of the database.", "m"));
        content.add(sourceExample("OrderLookup · one handler for orders.lookup", """
                import com.guicedee.vertx.VertxEventDefinition;

                public class OrderLookup {
                    @VertxEventDefinition("orders.lookup")
                    public String lookup(String id) {
                        return "A42".equals(id) ? "PACKED" : "UNKNOWN";
                    }
                }""", """
                import com.guicedee.vertx.VertxEventDefinition

                class OrderLookup {
                    @VertxEventDefinition("orders.lookup")
                    fun lookup(id: String) = if (id == "A42") "PACKED" else "UNKNOWN"
                }"""));

        content.add(headingText("h2", "l", "Request a reply"));
        content.add(richText("Use the same address on the injected publisher. Return its Future to the caller. The 1500 ms deadline bounds the wait for a reply. A timeout leaves the outcome of any remote write uncertain.", "m"));
        content.add(sourceExample("Order client · request with a deadline", """
                import com.guicedee.vertx.VertxEventPublisher;
                import io.vertx.core.Future;
                import jakarta.inject.Inject;
                import jakarta.inject.Named;

                public class OrderClient {
                    @Inject @Named("orders.lookup")
                    VertxEventPublisher<String> orders;

                    public Future<String> status(String id) {
                        return orders.request(id, 1500L);
                    }
                }""", """
                import com.guicedee.vertx.VertxEventPublisher
                import io.vertx.core.Future
                import jakarta.inject.Inject
                import jakarta.inject.Named

                class OrderClient {
                    @field:Inject @field:Named("orders.lookup")
                    lateinit var orders: VertxEventPublisher<String>

                    fun status(id: String): Future<String> = orders.request(id, 1500L)
                }"""));

        content.add(headingText("h2", "l", "Choose send or publish"));
        content.add(richText("Use `request` when the API needs an answer. Use `send` to dispatch to one available consumer without waiting for a result. Use `publish` to notify all current subscribers, for example to invalidate local caches. For events that must survive a restart, use durable storage or a broker.", "m"));

        content.add(headingText("h2", "l", "Check delivery failures"));
        content.add(richText("Call `status(A42)` for PACKED and try another ID for UNKNOWN. Stop the consumer and repeat. A failed future means the lookup failed. Keep that failure distinct from a successful UNKNOWN reply. Check the address, discovery and deployment logs before increasing the timeout.", "m"));
        renderGuide(content);
    }
}
