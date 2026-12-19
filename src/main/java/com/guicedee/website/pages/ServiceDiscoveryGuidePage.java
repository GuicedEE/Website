package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-guide-service-discovery")
@NgRoutable(path = "guides/service-discovery")
public class ServiceDiscoveryGuidePage extends ConnectionGuide<ServiceDiscoveryGuidePage> implements INgComponent<ServiceDiscoveryGuidePage> {
    public ServiceDiscoveryGuidePage() {
        var content = new WaStack<>();
        content.add(headingText("h2", "l", "Register the payments API"));
        content.add(richText("Add `com.guicedee:service-registry` and declare `requires com.guicedee.service.registry;`. Set `PAYMENT_URL` to the base URL reachable from the orders process. Put the registration on a discovered class and point the health check at the payments readiness path.", "m"));
        content.add(sourceExample("PaymentTarget · deployment-specific URL", """
                import com.guicedee.service.registry.RegisteredService;

                @RegisteredService(name = "payments", url = "${PAYMENT_URL}",
                                   healthPath = "/health/ready")
                public class PaymentTarget {}""", """
                import com.guicedee.service.registry.RegisteredService

                @RegisteredService(name = "payments", url = "\\${PAYMENT_URL}",
                                   healthPath = "/health/ready")
                class PaymentTarget"""));

        content.add(headingText("h2", "l", "Resolve a healthy destination"));
        content.add(richText("Use `ServiceRegistry.get` to distinguish a missing registration from an unavailable target. Check the healthy URL at the point of use. When payments are unavailable, keep the order pending and return a temporary failure before attempting a charge.", "m"));
        content.add(sourceExample("Payment routing · check registration and availability", """
                import com.guicedee.service.registry.ServiceRegistry;
                import java.util.Optional;

                public class PaymentRouting {
                    public Optional<String> destination() {
                        if (ServiceRegistry.get("payments").isEmpty()) {
                            throw new IllegalStateException("Missing payments registration");
                        }
                        return ServiceRegistry.healthyUrl("payments");
                    }
                }""", """
                import com.guicedee.service.registry.ServiceRegistry

                class PaymentRouting {
                    fun destination(): String? {
                        check(ServiceRegistry.get("payments").isPresent) {
                            "Missing payments registration"
                        }
                        return ServiceRegistry.healthyUrl("payments").orElse(null)
                    }
                }"""));

        content.add(headingText("h2", "l", "Connect the REST client"));
        content.add(richText("With `com.guicedee:rest-client`, use `@Endpoint(url = \"registry:payments\")` on the payment client. Keep the logical name stable across environments. A successful probe only describes the last check. Set a request deadline and reuse the order’s idempotency key on any retry.", "m"));

        content.add(headingText("h2", "l", "Rehearse an outage"));
        content.add(richText("In a test deployment, call the readiness URL from the orders network. Make the payments probe fail and wait for the registry to update. Confirm that checkout leaves the order pending. Restore readiness, check that the destination returns and confirm that a retry produces only one charge.", "m"));
        renderGuide(content);
    }
}
