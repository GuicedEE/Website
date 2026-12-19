package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;

@NgComponent("guicedee-for-developers")
@NgRoutable(path = "platform/for-developers")
public class ForDevelopersPage extends WebsitePage<ForDevelopersPage> implements INgComponent<ForDevelopersPage> {
    public ForDevelopersPage() {
        add(buildDeveloperSection());
    }

    private WaStack<?> buildDeveloperSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);
        grid.add(usageCard("Get help as you type",
                "Type-safe code powers suggestions in your IDE. IntelliSense can show you that the trial’s expiry check needs a date and time. If you pass text instead, the compiler flags it.",
                null,
                "Type a dot after trial to see its methods. Choose expired and your editor shows the Instant parameter. Parse the date once to give it the right type.",
                sourceUsage("var deadline = Instant.parse(\"2030-01-01T00:00:00Z\");\nboolean ended = trial.expired(deadline);",
                        "val deadline = Instant.parse(\"2030-01-01T00:00:00Z\")\nval ended = trial.expired(deadline)")));
        grid.add(usageCard("Work with an AI assistant",
                "Clear types and explicit rules help AI assistants follow your code. Ask for a test that checks whether a free trial is still active one second before midnight, then review and run it.",
                null,
                "Try asking your assistant, “Write a JUnit test that sets the clock one second before the deadline and checks that the trial is still active.”",
                sourceUsage("var midnight = Instant.parse(\"2030-01-01T00:00:00Z\");\nvar before = Clock.fixed(midnight.minusSeconds(1), ZoneOffset.UTC);\nassertFalse(new Trial(before).expired(midnight));",
                        "val midnight = Instant.parse(\"2030-01-01T00:00:00Z\")\nval before = Clock.fixed(midnight.minusSeconds(1), ZoneOffset.UTC)\nassertFalse(Trial(before).expired(midnight))")));
        grid.add(usageCard("Choose what runs",
                "Use the real clock in your app and freeze time in a test. You can switch clocks without changing the trial rule or starting a server.",
                null,
                "This line tells Guice which clock to supply. Set a breakpoint in configure() to see that choice when the app starts.",
                sourceUsage("bind(Clock.class).toInstance(Clock.systemUTC());",
                        "bind(Clock::class.java).toInstance(Clock.systemUTC())")));
        content.add(grid);

        content.add(headingText("h2", "l", "Try it at midnight"));
        content.add(richText("A free trial ends at midnight UTC. How do you test that exact second without staying up late? Give `Trial` a `Clock` and check the same rule twice, just before midnight and exactly at midnight.", "m"));
        content.add(sourceExample("Trial.java · Keep the rule in plain Java", """
                package my.app;

                import com.google.inject.Inject;
                import java.time.Clock;
                import java.time.Instant;

                public final class Trial {
                    private final Clock clock;

                    @Inject
                    public Trial(Clock clock) {
                        this.clock = clock;
                    }

                    public boolean expired(Instant deadline) {
                        return !clock.instant().isBefore(deadline);
                    }
                }""", """
                package my.app

                import com.google.inject.Inject
                import java.time.Clock
                import java.time.Instant

                class Trial @Inject constructor(private val clock: Clock) {
                    fun expired(deadline: Instant) = !clock.instant().isBefore(deadline)
                }"""));
        content.add(sourceExample("TrialTest.java · Check both sides of midnight with JUnit", """
                package my.app;

                import java.time.Clock;
                import java.time.Instant;
                import java.time.ZoneOffset;
                import org.junit.jupiter.api.Test;
                import static org.junit.jupiter.api.Assertions.*;

                class TrialTest {
                    @Test
                    void expiresAtMidnight() {
                        var midnight = Instant.parse("2030-01-01T00:00:00Z");
                        var before = Clock.fixed(midnight.minusSeconds(1), ZoneOffset.UTC);
                        var at = Clock.fixed(midnight, ZoneOffset.UTC);

                        assertFalse(new Trial(before).expired(midnight));
                        assertTrue(new Trial(at).expired(midnight));
                    }
                }""", """
                package my.app

                import java.time.Clock
                import java.time.Instant
                import java.time.ZoneOffset
                import org.junit.jupiter.api.Test
                import org.junit.jupiter.api.Assertions.*

                class TrialTest {
                    @Test
                    fun expiresAtMidnight() {
                        val midnight = Instant.parse("2030-01-01T00:00:00Z")
                        val before = Clock.fixed(midnight.minusSeconds(1), ZoneOffset.UTC)
                        val at = Clock.fixed(midnight, ZoneOffset.UTC)

                        assertFalse(Trial(before).expired(midnight))
                        assertTrue(Trial(at).expired(midnight))
                    }
                }"""));
        content.add(headingText("h2", "l", "Follow the binding from startup to constructor"));
        content.add(richText("Register `AppModule` in `module-info.java`. When a consumer requests `Trial`, Guice passes the UTC clock to its constructor.", "m"));
        content.add(infoNote("On the JVM, GuicedEE finds `AppModule` through Java’s `ServiceLoader` at startup. You can step through `configure()` in your debugger. Guice builds the injector at runtime without an annotation processor."));
        content.add(sourceExample("AppModule.java · Bind the production clock", """
                package my.app;

                import com.google.inject.AbstractModule;
                import com.guicedee.client.services.lifecycle.IGuiceModule;
                import java.time.Clock;

                public final class AppModule extends AbstractModule
                        implements IGuiceModule<AppModule> {
                    @Override
                    protected void configure() {
                        bind(Clock.class).toInstance(Clock.systemUTC());
                    }
                }""", """
                package my.app

                import com.google.inject.AbstractModule
                import com.guicedee.client.services.lifecycle.IGuiceModule
                import java.time.Clock

                class AppModule : AbstractModule(), IGuiceModule<AppModule> {
                    override fun configure() {
                        bind(Clock::class.java).toInstance(Clock.systemUTC())
                    }
                }"""));
        content.add(moduleExample("module-info.java · Register the module", """
                module my.app {
                    requires com.guicedee.guicedinjection;
                    opens my.app to com.google.guice;

                    provides com.guicedee.client.services.lifecycle.IGuiceModule
                        with my.app.AppModule;
                }"""));
        content.add(richText("For classpath launches, also put `my.app.AppModule` in `META-INF/services/com.guicedee.client.services.lifecycle.IGuiceModule`.", "m"));

        content.add(headingText("h2", "l", "Build your first endpoint"));
        content.add(richText("Run a [REST service](/platform/rest-services), follow a request through [OpenTelemetry](/platform/telemetry) or bring the same patterns into your editor with [AI skills](/platform/ai-skills).", "m"));
        var actions = new WaCluster<>();
        actions.setGap(PageSize.Small);
        actions.add(buildCta("Get started", "/getting-started", Variant.Brand, Appearance.Filled));
        actions.add(browseExamplesButton());
        content.add(actions);

        return platformPage(PlatformTopic.FOR_DEVELOPERS,
                "Keep development simple. Stay in control.",
                "Write your rules in plain Java or Kotlin and choose the services they use. Your choices are explicit in the code. GuicedEE connects the pieces at startup without a special compilation step.",
                content);
    }
}
