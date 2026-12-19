package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-guide-configuration")
@NgRoutable(path = "guides/configuration")
public class OrderConfigurationGuidePage extends ConnectionGuide<OrderConfigurationGuidePage> implements INgComponent<OrderConfigurationGuidePage> {
    public OrderConfigurationGuidePage() {
        var content = new WaStack<>();
        content.add(headingText("h2", "l", "Read the order limit"));
        content.add(richText("Use `com.guicedee.client.Environment` in your Guice module. Look up the exact key `ORDER_MAX_ITEMS` and default to 100 only when it is absent. The client API is enough for this setting. No CDI bridge or extra config module is required.", "m"));
        content.add(sourceExample("AppModule.configure · validate before binding", """
                String raw = Environment.getSystemPropertyOrEnvironment("ORDER_MAX_ITEMS", "100");
                int limit = Integer.parseInt(raw);
                if (limit < 1 || limit > 1000) {
                    throw new IllegalArgumentException("ORDER_MAX_ITEMS must be 1 to 1000");
                }
                bind(OrderLimits.class).toInstance(new OrderLimits(limit));""", """
                val raw = Environment.getSystemPropertyOrEnvironment("ORDER_MAX_ITEMS", "100")
                val limit = raw.toInt()
                require(limit in 1..1000) { "ORDER_MAX_ITEMS must be 1 to 1000" }
                bind(OrderLimits::class.java).toInstance(OrderLimits(limit))"""));

        content.add(headingText("h2", "l", "Inject a typed policy"));
        content.add(richText("Keep the range check in one place. Give the order handler a constructor parameter and reject oversized requests before opening a transaction. For a unit test, pass an OrderLimits instance directly.", "m"));
        content.add(sourceExample("OrderLimits and OrderValidator", """
                record OrderLimits(int maxItems) {}

                final class OrderValidator {
                    private final OrderLimits limits;

                    @jakarta.inject.Inject
                    OrderValidator(OrderLimits limits) {
                        this.limits = limits;
                    }

                    boolean accepts(int count) {
                        return count > 0 && count <= limits.maxItems();
                    }
                }""", """
                data class OrderLimits(val maxItems: Int)

                class OrderValidator @jakarta.inject.Inject constructor(
                    private val limits: OrderLimits
                ) {
                    fun accepts(count: Int) = count in 1..limits.maxItems
                }"""));

        content.add(headingText("h2", "l", "Override a deployment"));
        content.add(richText("Set `ORDER_MAX_ITEMS=500` in the service environment and restart. A JVM argument such as `-DORDER_MAX_ITEMS=25` takes precedence over the environment. Check local .env files when a missing variable still resolves. This binding keeps the value captured at startup.", "m"));

        content.add(headingText("h2", "l", "Verify the boundaries"));
        content.add(richText("With a limit of 500, submit 500 items and then 501. Only the first should reach storage. Try starting with zero and with a nonnumeric value. Both should stop startup. Log the key when diagnosing configuration failures and keep secret values out of logs.", "m"));

        content.add(headingText("h2", "l", "When to add MicroProfile Config"));
        content.add(richText("Add `com.guicedee:config` for shared configuration sources, converters or `@ConfigProperty` bindings. Keep one source of truth for each setting. See [Configuration](/platform/configuration) for file precedence and server options.", "m"));
        renderGuide(content);
    }
}
