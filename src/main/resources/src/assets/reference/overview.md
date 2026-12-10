# Guiced developer reference

> Guiced is a Guice-first, JPMS modular platform for reactive Java and Kotlin services on Vert.x. Select the integrations your application needs; the runtime discovers their lifecycle hooks and bindings.

## Scope and versions

The [component inventory](https://guicedee.com/reference/inventory.json) records the source version, Maven coordinates and JPMS names. Use one Guiced BOM version across an application. Check the [release notes](https://guicedee.com/releases.md) for repository availability and migration guidance before choosing a version.

The linked module documents contain source README instructions, dependencies, module descriptors, and declared API signatures. Source READMEs can include historical examples and validation notes: use the inventory for coordinates, and check the particular version's source for behavior. The API index covers source declarations, not inherited or Lombok-generated members. SDK wrappers expose upstream APIs; their POMs identify the upstream artifacts instead of inventing Guiced facade functions.

## Artifact repositories

Use `https://maven.guiced.net/releases/` for release versions and `https://maven.guiced.net/snapshots/` for versions ending in `-SNAPSHOT`. Both endpoints are public. Use the version listed in the component inventory for the development checkout and confirm package availability before targeting a remote build.

Add these entries to the Maven project's `<repositories>`:

```xml
<repository>
    <id>guicednet-releases</id>
    <url>https://maven.guiced.net/releases/</url>
    <snapshots><enabled>false</enabled></snapshots>
</repository>
<repository>
    <id>guicednet-snapshots</id>
    <url>https://maven.guiced.net/snapshots/</url>
    <releases><enabled>false</enabled></releases>
    <snapshots><enabled>true</enabled></snapshots>
</repository>
```

In Gradle Kotlin DSL, keep Maven Central for upstream dependencies and add both public repositories for `guiced.net` groups:

```kotlin
repositories {
    mavenCentral()
    maven {
        url = uri("https://maven.guiced.net/releases/")
        mavenContent { releasesOnly() }
        content { includeGroupByRegex("guiced[.]net([.].*)?") }
    }
    maven {
        url = uri("https://maven.guiced.net/snapshots/")
        mavenContent { snapshotsOnly() }
        content { includeGroupByRegex("guiced[.]net([.].*)?") }
    }
}
```

## Start an application

Use JDK 25. The [App Builder](https://guicedee.com/builder) and [IntelliJ plugin](https://plugins.jetbrains.com/plugin/31112) generate Java or Kotlin applications with Maven or Gradle, module descriptors, selected integrations, and packaging configuration. Choose JVM, application jlink, or GraalVM Native Image according to the deployment target. The [end-to-end guide](https://guicedee.com/guides/end-to-end.md) and [integration examples](https://github.com/GuicedEE/Examples) show how to wire the modules into an application.

Import `guiced.net:bom` in Maven dependency management or as a Gradle platform. Add the modules you directly use, such as `guiced.net:inject`, `guiced.net:telemetry`, `guiced.net:mail-client` or `guiced.net:web-services`. An unpublished checkout can also be installed into a local Maven repository. Keep the application on the module path. A `module-info.java` declares the required modules and opens application packages to the actual reflection consumers; opening to Guice does not transfer access to Hibernate or other modules.

```java
import com.guicedee.guicedinjection.GuiceApplication;

public final class Boot {
    public static void main(String[] args) {
        GuiceApplication.run(Boot.class);
    }
}
```

The class-based runner reads application annotation defaults, registers the JPMS module containing `Boot`, waits for asynchronous startup and handles cleanup on failure. Use `GuiceApplication.run(Boot.class, preparation)` to add setup before injection. Prefer constructor injection in application services. Use `IGuiceContext.get(Class)` or `get(Key)` for explicit lookup.

## Dependency injection and lifecycle

`client` defines context, lifecycle and discovery contracts; `inject` implements bootstrap and Guice integration. Module installers, startup/shutdown hooks, scanners and other services are discoverable via SPI. JPMS `provides ... with ...` and classpath `META-INF/services` declarations have different packaging roles; preserve both where required. SPI discovery can avoid classpath scanning when the application supplies the necessary registrations. Do not assume that turning off scanning automatically registers application resources or entities.

### Restart in the same process

Use the context API when the application owns startup, shutdown and retry. Start on an application-owned thread, await readiness and resolve fresh application bindings for each generation. Quiesce callers and finish or cancel their work before destroying the active generation. After `destroy()` returns, apply the next settings and call `inject()` explicitly on the same context.

```java
import com.guicedee.client.IGuiceContext;
import java.util.concurrent.TimeUnit;

static void runCycle(String profile) throws Exception {
    var context = IGuiceContext.instance();
    String previous = System.setProperty("MY_APP_PROFILE", profile);
    try {
        IGuiceContext.registerModule(Boot.class);
        var injector = context.inject();
        context.getLoadingFinished().toCompletionStage().toCompletableFuture()
                .get(30, TimeUnit.SECONDS);
        injector.getInstance(MyService.class).runToCompletion();
    } finally {
        try {
            context.destroy();
        } finally {
            if (previous == null) {
                System.clearProperty("MY_APP_PROFILE");
            } else {
                System.setProperty("MY_APP_PROFILE", previous);
            }
        }
    }
}

// MyService reads MY_APP_PROFILE through Environment when the module binds it.
// Call these in sequence from the same process.
// runCycle("A");
// runCycle("B");
```

Keep the restart sequence serialized. During teardown, cleanup hooks can still resolve dependencies from the outgoing injector. Repeated destroys are idempotent and concurrent destroy callers wait for cleanup. Close framework-owned resources before restart and keep caller-owned resources and durable data under the caller's control. Discard bindings and handles from the outgoing injector.

Reapply per-cycle settings and scan registrations before each explicit start. Treat the process environment, JVM options and the supported discovery mode of the packaged application as process-level inputs. When readiness fails, destroy the failed generation before retrying. `GuiceApplication.run(...)` owns process exit on startup failure, so use the context API for controlled retries.

Guarantees and limits for in-process restarts, as tested in the owning modules:

- One generation is active per JVM. `destroy()` has no timeout: a cleanup hook that never returns blocks every concurrent `destroy()` caller and the JVM shutdown hook. `destroy()` takes no generation token, so a stale holder that calls it tears down the current generation.
- Setup is not queued behind teardown. While a started generation is being destroyed, `inject()` and `IGuiceContext.get` return the outgoing injector, so wait for `destroy()` to return before starting again. Do not call `destroy()` or `inject()` from inside a startup hook or module.
- Modules registered through `IGuiceContext.registerModule` and scan modules belong to the caller and survive `destroy()`. Re-register anything that must change between cycles.
- Lifecycle reset is not a data reset. Destroy closes pools, session factories, consumers, listeners, timers and executors that GuicedEE created and leaves application data, caller-supplied pools, Vert.x instances, connections and clients untouched. No module truncates or drops data on destroy; schema creation or cleanup settings such as `hbm2ddl` stay an application decision.
- Hooks that reset static state discard values an application set once before startup (for example the exception status mappings and the web service base URL), so set them again for each cycle. A `.env` file is read once per JVM.
- Optional modules that were not verified against a vendor fixture or a live endpoint are listed in the ownership inventory as gaps and are not claimed as supported.

The packaged acceptance fixture runs this sequence with an owned Vert.x consumer and verifies A and B in one process, including cleanup after a startup failure. The tested discovery modes are JVM scan, JVM SPI and Linux Native Image SPI. Browser-only targets have a separate runtime lifecycle. [Packaged reset acceptance](https://github.com/GuicedEE/DevelopmentSuite/issues/63)

The CDI module bridges supported Jakarta CDI annotations and scopes into Guice. It is an optional compatibility integration. The runtime is not a Servlet container, and applications do not need a CDI XML deployment model. See the CDI module for producers, qualifiers, events, scopes, and BeanManager support and limitations.

For JVM scanning, register application and companion module anchors with `IGuiceContext.registerModule(MyApp.class)` before injection. In SPI discovery mode, list concrete REST resources and model classes in `IGuiceDiscovery`. Register the provider in JPMS and in the classpath service file for applications supporting both launch modes. [Scan scope](https://github.com/GuicedEE/GuicedInjection/blob/master/SCAN_SCOPE.md)

Guiced CDI discovers priority-enabled `@AroundConstruct` interceptors using the Guiced module scan or `IGuiceDiscovery`. Direct constructor bindings override matching class bindings. The Guice type-encounter hook runs the callback chain with resolved constructor parameters before member injection. [CDI module guide](https://github.com/GuicedEE/GuicedCDI#constructor-interception)

Guiced CDI resolves interceptor bindings from bean stereotypes and composed binding annotations. `BeanContainer.resolveInterceptors()` returns the enabled interceptors in the same priority order used by Guice invocation. [Interceptor binding resolution](https://github.com/GuicedEE/GuicedCDI#resolving-interceptor-bindings)

Guiced CDI supplies constructor arguments from discovered `@Produces` methods and their declared Guice keys. It registers priority-enabled `@AroundInvoke` callbacks through Guice AOP. Each managed target keeps its interceptor instance across construction and later business-method calls. A managed bean can also declare its own `@AroundInvoke` callback. Target callbacks run on the bean, superclass first, after any matching external interceptors. [Producer methods and interception](https://github.com/GuicedEE/GuicedCDI#producer-methods)

Guiced CDI runs managed-bean initialization after member injection. The same per-bean interceptor can wrap initialization, business methods and destruction. Explicit CDI destruction and Guiced shutdown consume the same pre-destroy registration. [Bean lifecycle callbacks](https://github.com/GuicedEE/GuicedCDI#bean-lifecycle-callbacks)

Guiced CDI gives each injector its own application context. A held `@ApplicationScoped` proxy shares the current Guice singleton target across threads. Explicit destruction releases that target, and the next call creates a replacement. Guiced shutdown closes the context. [Application scope](https://github.com/GuicedEE/GuicedCDI#application-scope)

Guiced CDI maps `@RequestScoped` to the existing Guiced call. A longer-lived bean can hold the injected client proxy. Each method call resolves the target from the active request. Explicit destruction or outermost call exit runs the target’s callbacks, and the same proxy resolves a fresh target on its next call in an active request. [Request scope](https://github.com/GuicedEE/GuicedCDI#request-scope)

## HTTP, REST and event-driven code

`vertx` owns the reactive runtime and event-bus integration. `web` configures HTTP/HTTPS routing and server lifecycle. `rest` binds Jakarta REST resources and parameters. `rest-client` supplies typed outbound clients, endpoint configuration and authentication strategies. `websockets` integrates socket receivers, actions and connection lifecycle. `web-services` provides SOAP through Apache CXF. GraphQL includes schema providers, data loaders, HTTP/WebSocket endpoints and optional registry-based schema composition.

Return the async types supported by the relevant adapter, including Vert.x `Future` and Mutiny APIs. Do not perform blocking SDK or database calls on an event-loop thread. Use the integration's worker or coroutine boundary where needed. See each module's examples for context propagation, cancellation, errors and shutdown.

## Configuration, security and observability

MicroProfile Config integrates SmallRye configuration with Guice. Supported fields can use `@ConfigProperty` without an extra `@Inject`. Environment variables and system properties provide deployment overrides; the [environment reference](https://guicedee.com/environment-variables) documents names and defaults. Consult individual module configuration tables for additional integration-specific settings.

JWT maps Vert.x authentication to MicroProfile JWT and call-scoped claims. Consult the JWT and REST client guides for authentication, authorization and outbound credentials; never put service account keys or client secrets into source examples. The compile-only Keycloak API service is for building provider extensions and must not be deployed inside Keycloak.

Health supplies liveness, readiness and startup checks. Metrics supports instrumented operations and scrape/reporting endpoints. Telemetry supplies tracing and reactive context propagation. OpenAPI and Swagger UI expose API documentation. Fault tolerance adds retries, timeouts, circuit breakers, fallbacks and bulkheads. Configure authentication and endpoint exposure deliberately in deployed applications.

## Persistence and representations

Persistence integrates Hibernate Reactive and Vert.x SQL clients, plus MongoDB, Cassandra and Redis integrations. Supported SQL paths include PostgreSQL, MySQL, SQL Server, Oracle and DB2; availability and configuration depend on the selected driver. Configure a database module and persistence unit, entity scanning/registration, and the reactive session factory. Use explicit transactions for writes. Stateless sessions require explicit insert/update/delete operations; they do not provide stateful dirty checking or automatic cascade behavior.

JSON, XML and Excel representations are separate artifacts. EntityAssist is a related project for entities and a reactive query DSL; it is not a replacement name for the persistence module. See the module docs for exact session, query and serialization APIs.

Use EntityAssist `exists()` for a filtered yes/no check before pagination, `getCount()` for a total, and `getOrNull()` for an optional row. A grouped count returns the number of result groups. For a typed optional projection use `getOrNull(Value.class)`. Database errors propagate. [EntityAssist query guide](https://github.com/Entity-Assist/EntityAssistReactive#optional-single-row-lookups)

## Messaging, caching and service discovery

Kafka, RabbitMQ and IBM MQ integrations provide connection/topic/queue declarations and managed consumer/publisher lifecycles. Mail Client provides SMTP sending. Cerial supplies serial-port connections, framing/reconnect behavior and monitoring.

Hazelcast clustering and caching require explicit activation. Merely adding a dependency must not start a cluster. Distinguish a cache-only member from a Vert.x clustered event bus, and configure member and advertised event-bus addresses independently. WebSocket private replies and connection ownership are process-local concerns; cluster-wide fan-out is a separate operation.

Service Registry manages named services, resolution and health. Service Discovery supplies Vert.x resolvers such as DNS SRV and Kubernetes. Consul and its resolver are separate modules. Runtime Autoconfigure detects deployment platforms and supplies runtime defaults. Consult each module for activation, priority and override behavior.

## Kotlin

`guiced.net:kotlin` provides coroutine integration over the normal Guiced lifecycle. `GuicedCoroutines.future { ... }` bridges suspending code to Vert.x `Future`; optional Kotlin/Mutiny adapters are separate artifacts. Java and Kotlin share the same Guice injector, REST annotations, JPMS model and integrations. A `suspend` function is not automatically a registered REST endpoint: use the documented adapter boundary. The Kotlin sources list public extension functions and coroutine helpers.

## Firebase, Commercetools and modular library services

`guiced.net.services:firebase-admin` exposes `firebase.admin`: Firebase Auth, Messaging and Firestore APIs in a grouped JPMS module. `guiced.net.services:commercetools` exposes `commercetools.sdk.java.api`: commerce API and GraphQL models, RMF and HTTP integration. Use upstream client APIs with externalized credentials and documented lifecycle cleanup.

The Commercetools path uses Jackson 3 core/databind; do not add Jackson 2 core/databind to fix resolution. Zstd JNI and Okio services provide corrected modular dependencies. Services also cover Guice extensions, Apache Commons/CXF/POI, database drivers, Hibernate, caching, JNI, Jakarta, security, messaging, MicroProfile, and Vert.x adapters. The library-service inventory lists every selected reactor artifact and its upstream dependencies.

Preserve upstream module names where supplied. A wrapper's artifact name is not necessarily its JPMS name. Native resources, service providers and reflection metadata are part of runtime compatibility; compilation alone does not verify them.

## WebAssembly in 2.7.0-SNAPSHOT

The browser fixture loads a TeaVM Wasm GC module and its JavaScript runtime. Chrome for Testing 159.0.8154.6 and Firefox 159.0 on Linux x86-64 passed synchronous Guice scopes, typed Fetch, WebSocket reconnection, Bootstrap badge and collapse, and a Wasm-backed Angular button. Database, broker, SMTP, cluster and inbound-server operations run on the JVM.

Standalone Wasmtime passed five Guice compiler probes, including constructor injection, scope isolation and interception of the build-time registered `GuiceProbe.Service.value()` method. The standalone workflow passed all 11 jobs. [Website guide](https://guicedee.com/capabilities#webassembly) · [Component support matrix and hosted results](https://github.com/GuicedEE/guicedee-wasi-experiment/blob/ea18359fd4eb58022d9a5d63fa78efd53e081605/docs/browser-candidate-2.7.0-snapshot.md)

## JVM, jlink and Native-Image

Clean compile and normal JVM packaging describe the developer edit/build cycle. Application jlink packages the application and its complete named-module dependency graph with a trimmed Java runtime. It remains a JVM application. Native-Image creates a native executable and needs the relevant reachability metadata, resources and service registrations.

Validate the generated application's entire module path. For jlink, run the linked application and exercise ServiceLoader providers and selected integrations. For Native-Image, execute the compiled application and make representative integration calls; a successful image build alone does not prove network or SDK behavior. Emulator/fixture tests and real cloud-service tests have different coverage and credential requirements.

Inside a native executable, Guiced Persistence defaults `hibernate.accessor.strategy` to `reflection` and honors explicit overrides. The packaged ORM and Reactive service modules supply provider metadata. For changes to those modules, verify the built executable against PostgreSQL. The published evidence records a committed insert and readback from a separate SQL connection. [Native provider workloads](https://github.com/GuicedEE/DevelopmentSuite/blob/master/docs/native-image/metadata-ownership.md)

## Benchmarks

The [public benchmark repository](https://github.com/GuicedEE/benchmarks) contains methodology, results and machine-readable chart inputs. Compare equivalent scenarios and packaging modes, record the commit/date, and retain limitations. Quarkus is a useful comparison because it also uses Vert.x; the website also compares Micronaut. Keep normal JVM compile/package, application jlink, and native build/runtime measurements distinct. Persistence and CDI results measure their documented workload and setup, not every possible application.

The intended message is keeping up with leading frameworks. Avoid universal faster/slower claims, invented figures, or treating a snapshot as a continuously verified production guarantee.

## Finding exact APIs

Start with the module README and its declared API index. The generated inventory links the real repository and source files, includes direct dependency declarations and the JPMS descriptor, and identifies source inputs by SHA-256. Follow upstream artifact coordinates for SDK APIs. For a version-specific answer, verify against that version's source or published source/Javadoc artifact. The full reference is a convenience concatenation of the same individual documents.
