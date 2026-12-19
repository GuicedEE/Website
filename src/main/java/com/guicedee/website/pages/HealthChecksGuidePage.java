package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-guide-health-checks")
@NgRoutable(path = "guides/health-checks")
public class HealthChecksGuidePage extends ConnectionGuide<HealthChecksGuidePage> implements INgComponent<HealthChecksGuidePage> {
    public HealthChecksGuidePage() {
        var content = new WaStack<>();
        content.add(headingText("h2", "l", "Register a native health check"));
        content.add(richText("Add `com.guicedee:health` and declare `requires com.guicedee.health;`. Guiced binds the aggregate Vert.x `HealthChecks` instance. Create one eager singleton in your existing AppModule with `bind(OrderHealth.class).asEagerSingleton();` so the check is available before the first request. CDI is optional.", "m"));
        content.add(sourceExample("OrderHealth · register once at startup", """
                import com.guicedee.client.Environment;
                import io.vertx.ext.healthchecks.HealthChecks;
                import io.vertx.ext.healthchecks.Status;
                import jakarta.inject.Inject;

                public final class OrderHealth {
                    @Inject
                    public OrderHealth(HealthChecks checks) {
                        checks.register("orders/intake", 1000, promise -> {
                            boolean paused = Boolean.parseBoolean(
                                Environment.getSystemPropertyOrEnvironment("ORDERS_PAUSED", "false"));
                            promise.complete(paused ? Status.KO() : Status.OK());
                        });
                    }
                }""", """
                import com.guicedee.client.Environment
                import io.vertx.ext.healthchecks.HealthChecks
                import io.vertx.ext.healthchecks.Status
                import jakarta.inject.Inject

                class OrderHealth @Inject constructor(checks: HealthChecks) {
                    init {
                        checks.register("orders/intake", 1000) { promise ->
                            val paused = Environment.getSystemPropertyOrEnvironment(
                                "ORDERS_PAUSED", "false").toBoolean()
                            promise.complete(if (paused) Status.KO() else Status.OK())
                        }
                    }
                }"""));

        content.add(headingText("h2", "l", "Test the aggregate endpoint"));
        content.add(richText("Run `curl -i http://localhost:8080/health` and locate `orders/intake`. Restart with `ORDERS_PAUSED=true` and repeat. The check should now report DOWN. Clear the flag and restart to restore intake. This example reports the switch. Enforce it in the order handler too.", "m"));

        content.add(headingText("h2", "l", "Choose a probe for traffic"));
        content.add(richText("The injected registry feeds `/health`. To populate a dedicated probe, Guiced can also discover MicroProfile HealthCheck implementations. Use `@Startup` for initialization, `@Liveness` for local responsiveness and `@Readiness` for dependencies that must work before accepting orders.", "m"));
        content.add(sourceExample("IntakeReady · optional readiness probe", """
                import com.guicedee.client.Environment;
                import org.eclipse.microprofile.health.*;

                @Readiness
                public class IntakeReady implements HealthCheck {
                    public HealthCheckResponse call() {
                        boolean paused = Boolean.parseBoolean(
                            Environment.getSystemPropertyOrEnvironment("ORDERS_PAUSED", "false"));
                        return HealthCheckResponse.named("intake-ready").status(!paused).build();
                    }
                }""", """
                import com.guicedee.client.Environment
                import org.eclipse.microprofile.health.*

                @Readiness
                class IntakeReady : HealthCheck {
                    override fun call(): HealthCheckResponse {
                        val paused = Environment.getSystemPropertyOrEnvironment(
                            "ORDERS_PAUSED", "false").toBoolean()
                        return HealthCheckResponse.named("intake-ready").status(!paused).build()
                    }
                }"""));

        content.add(headingText("h2", "l", "Diagnose a failed probe"));
        content.add(richText("Compare `/health/started`, `/health/live` and `/health/ready` with the aggregate. With IntakeReady enabled, pausing orders should fail readiness while a healthy process stays live. If the check is absent, verify discovery of its package. If it times out, complete the promise on every asynchronous path and keep database calls off the event loop.", "m"));
        renderGuide(content);
    }
}
