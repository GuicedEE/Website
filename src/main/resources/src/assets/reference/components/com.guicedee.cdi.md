# com.guicedee:cdi

Optional Jakarta CDI compatibility bridge for the Guice runtime.

- Version line: `2.7.0`.
- Packaging: `jar`.
- JPMS module: `com.guicedee.cdi`.
- [Source POM](https://github.com/GuicedEE/GuicedCDI/blob/master/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Direct dependency declarations

Versions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.

- `org.projectlombok:lombok`; scope `provided`.
- `jakarta.enterprise:jakarta.enterprise.cdi-api`; scope `compile`.
- `com.guicedee:inject`; scope `compile`.
- `org.junit.jupiter:junit-jupiter-api`; scope `test`.

## JPMS descriptor

```java
import com.google.inject.gee.BindScopeProvider;
import com.google.inject.gee.InjectionPointProvider;
import com.guicedee.cdi.GuiceCDIModule;
import com.guicedee.cdi.GuiceCDIProviderImpl;
import com.guicedee.cdi.ICDIProvider;
import com.guicedee.cdi.implementations.*;
import com.guicedee.client.services.lifecycle.IGuiceModule;

module com.guicedee.cdi {
    exports com.guicedee.cdi;

    requires transitive com.guicedee.client;
    requires io.smallrye.mutiny;
    requires jakarta.cdi;
    requires jakarta.el;
    requires java.xml;

    provides com.guicedee.client.services.lifecycle.IOnCallScopeExit with com.guicedee.cdi.CdiRequestContext.OnExit;
    provides com.guicedee.client.services.lifecycle.IGuicePostStartup with com.guicedee.cdi.CdiPostStartup;
    provides ICDIProvider with
            GuiceCDIProviderImpl;
    provides com.guicedee.client.services.lifecycle.IGuiceConfigurator with GuiceCDIModule;
    provides com.guicedee.client.services.lifecycle.IGuicePreDestroy with com.guicedee.cdi.CdiPreDestroy;
    provides IGuiceModule with
            GuiceCDIModule;
    provides com.google.inject.gee.ProviderAdapter with
            JakartaProviderAdapter;
    provides BindScopeProvider with
            BindScopeProvision;
    provides InjectionPointProvider with
            InjectionPointProvision;
    provides com.google.inject.gee.BindingAnnotationProvider with
            BindingAnnotationsProvision;
    provides com.google.inject.gee.NamedAnnotationProvider with
            NamedAnnotationProvision;
    provides com.google.inject.gee.InjectorAnnotationsProvider with
            InjectorAnnotationsProvision;
    provides com.google.inject.gee.ScopeAnnotationProvider with
            ScopeAnnotationProvision;

    uses ICDIProvider;
    uses jakarta.enterprise.inject.build.compatible.spi.BuildCompatibleExtension;
    provides jakarta.enterprise.inject.build.compatible.spi.BuildServices with com.guicedee.cdi.BceAnnotations;
}
```

## Module guide

Source: [README.md](https://github.com/GuicedEE/GuicedCDI/blob/master/README.md). Historical version examples retain their original context.

# Guiced CDI

> **⚠️ Migration & Compatibility Module** — This module is **not** part of the Guiced foundation. It exists solely to assist projects migrating from Jakarta CDI-based frameworks to the native Guice-first model. New projects should use Google Guice annotations and APIs directly. Guiced's foundation is **Guice**, not CDI.

[![Build](https://github.com/GuicedEE/GuicedCDI/actions/workflows/build.yml/badge.svg)](https://github.com/GuicedEE/Guiced-CDI/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.guicedee/cdi)](https://central.sonatype.com/artifact/com.guicedee/cdi)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue)](https://www.apache.org/licenses/LICENSE-2.0)

![Java 25+](https://img.shields.io/badge/Java-25%2B-green)
![Guice 7](https://img.shields.io/badge/Guice-7%2B-green)

Lightweight **Jakarta CDI compatibility bridge** for [Guiced](https://github.com/GuicedEE) applications **migrating from CDI-based frameworks**.
Maps CDI annotations (`@Inject`, `@Named`, `@ApplicationScoped`, `@Qualifier`) to their Guice equivalents, provides a `BeanManager` adapter backed by the Guice injector, and registers itself as the Jakarta `CDIProvider` — so existing CDI-annotated code runs seamlessly inside a Guice-managed container during migration.

> **For new projects:** Use Google Guice annotations (`com.google.inject.Inject`, `@Singleton`, `@Provides`, etc.) directly. This module is intended as a transitional bridge, not a permanent dependency.

Built on [Google Guice](https://github.com/google/guice) · [Jakarta CDI](https://jakarta.ee/specifications/cdi/) · JPMS module `com.guicedee.cdi` · Java 25+

## 📦 Installation

```xml
<dependency>
  <groupId>com.guicedee</groupId>
  <artifactId>cdi</artifactId>
</dependency>
```

<details>
<summary>Gradle (Kotlin DSL)</summary>

```kotlin
implementation("com.guicedee:cdi:2.7.0")
```
</details>

## ✨ Features

- **CDI → Guice annotation mapping** — `jakarta.inject.Inject`, `jakarta.inject.Named`, `jakarta.inject.Singleton`, and `jakarta.inject.Qualifier` are mapped to their Guice counterparts automatically
- **Scope bridging** — `BindScopeProvision` binds Jakarta `@Singleton` to Guice's `SINGLETON`. CDI `@ApplicationScoped` uses Guice singleton providers for the client reference and its current target. The same provider maps `@Dependent` to `NO_SCOPE` for fresh instances and `@RequestScoped` to the active Guiced call
- **`BeanManager` adapter** — `GuiceCDIBeanManagerAdapter` implements `jakarta.enterprise.inject.spi.BeanManager` and delegates to `IGuiceContext` for bean resolution
- **`CDIProvider` registration** — `JakartaCDIProvider` is set as the Jakarta `CDI` provider on startup, so `CDI.current()` returns a Guice-backed `GuicedCDI` instance
- **`GuiceCDIBeanManager`** — simplified bean lookup API with support for type, `@Named` qualifier, and annotation qualifier
- **SPI-driven wiring** — Guiced CDI registers its annotation and provider adapters through JPMS and classpath services
- **Automatic module loading** — `GuiceCDIModule` is discovered via `ServiceLoader` / JPMS; no manual installation required
- **JPMS-first** — full `module-info.java` with proper `exports`, `requires`, `provides`, and `uses` directives

## Application scope

A Guice injection or CDI lookup of an `@ApplicationScoped` bean gives you a client proxy. Calls from different threads in the same injector share the active target. The first invocation creates it through Guice’s singleton scope. Qualified producers and unscoped Guice aliases use the binding that owns the target.

Use `BeanContainer.getContext(ApplicationScoped.class).get(bean)` to inspect an existing instance without creating one. Calling `AlterableContext.destroy(bean)` runs its destruction callback and releases that target’s singleton provider. The next method call on the held proxy creates a replacement. Destroying an absent target has no effect. `Instance.destroy(reference)` and `Instance.Handle.destroy()` use the same context.

During Guiced shutdown, a managed bean’s `@PreDestroy` callback can still call an existing application service. Guiced closes the application context after draining the managed callbacks. A later `inject()` starts a fresh application context. Invoking a proxy from the stopped injector raises `ContextNotActiveException`.

## Request scope

Guice injection, `BeanContainer.getReference` and `Instance<T>.get()` supply a client proxy for a request-scoped bean. You can hold the reference in a singleton. Each business call selects the target in the active Guiced call and runs that target's interceptors. Nested entries share the target until the outermost exit runs its destruction callbacks.

`AlterableContext.destroy(bean)` removes the current target. The next method call on the same proxy creates a fresh target, including across separate Guiced calls. Obtaining a reference is lazy. Invoking a business method outside an active request raises `ContextNotActiveException`. To inspect the actual contextual instance, use `BeanContainer.getContext(RequestScoped.class).get(bean)`. This lookup returns null until creation.

Class references require Guice bytecode generation and a non-private zero-argument constructor and overridable business methods. The enhancer calls that constructor to build the client reference. Keep initialization that needs injection in `@PostConstruct`. Access state through methods because Java field access bypasses the proxy. Interface references support interface-typed producers, including products with a final implementation. The runtime identifies its client references with `CdiClientProxy.isProxy(reference)`.

## Dependent scope

The dependent context is always active. Its one-argument `get(bean)` returns null. Supplying a creational context calls the bean's factory on every lookup.

Guice records which dependent instances it provisions while constructing and injecting each bean. Destroying the owner runs its `@PreDestroy` callback, then releases those dependents recursively. A dependent obtained later from an injected `Instance<T>` belongs to that lookup. Calling `Instance.destroy(child)` early consumes the same registration. Guiced shutdown drains the remaining registrations. Application and request targets keep their own context lifetimes.

For a managed `Bean.create(ctx)`, `ctx.release()` releases the bean’s dependents. For a dependent reference obtained with `BeanContainer.getReference(bean, type, ctx)`, releasing the context also destroys the reference’s target.

### Transient references

Annotate a constructor, initializer, or producer-method parameter with `@TransientReference` when the invocation is the last use of its dependent value. Guiced releases that argument as the call finishes, including on failure. Constructor cleanup runs before member injection resumes, and initializer cleanup runs before the next initializer or `@PostConstruct`. Ordinary dependent arguments stay with their owner. Application-scoped and singleton arguments retain their scope lifetime.

For example, a producer can use `@TransientReference DraftReader reader` to read its input and an ordinary `Formatter formatter` to build its result. If both dependencies are dependent-scoped, the reader’s `@PreDestroy` runs on return and the formatter lives until product destruction. [CDI 4.0, section 2.5.4.2](https://jakarta.ee/specifications/cdi/4.0/jakarta-cdi-spec-4.0.html)

## Producer methods

Guiced discovers `@Produces` methods and fields on managed beans in the selected application modules or in `IGuiceDiscovery.classes()`. The Guice key uses the declared return or field type, including concrete generic arguments, and supports a single binding qualifier. Open packages containing non-public producers to `com.guicedee.cdi`.

On lookup, Guice resolves the declaring bean, reads the field or injects the method arguments and calls the producer. A dependent declaring bean is destroyed when that operation finishes. Ordinary dependent method arguments belong to the produced instance. A scope on the producer controls reuse of the result. A custom scope is resolved on first use. Full CDI producer metadata remains open.

## Observer and disposer callbacks

Fire a synchronous event with `beanContainer.getEvent().select(OrderPlaced.class).fire(order)`. Guiced discovers `@Observes` parameters on managed beans in the selected modules or the SPI class index. It matches the event type and qualifiers and invokes observers in priority order. Each invocation obtains its receiver and ordinary parameters through the injector. Dependent arguments, including objects obtained from an injected `Instance<T>`, are released when the callback returns or throws.

Declare a disposer on the producer’s bean class and mark one parameter with `@Disposes` and the product’s qualifier. The disposed parameter can appear anywhere in the signature. Destroying the product invokes the matching method with the produced value. Guiced releases the disposer’s dependent receiver and arguments, then the dependents owned by that production. Explicit destruction and Guiced shutdown use the same registration. Open packages containing non-public callback methods to `com.guicedee.cdi`.

## Constructor interception

Apply an `@InterceptorBinding` annotation to a scoped bean class or its injectable constructor. Annotate the interceptor with that binding, `@jakarta.interceptor.Interceptor` and `@Priority`. Guiced discovers enabled interceptors in the selected application modules. With SPI-only discovery, list the interceptor and the bean in `IGuiceDiscovery.classes()`. On JPMS, open packages containing non-public callbacks and binding members to `com.guicedee.cdi`, and open non-public injection sites to `com.google.guice`.

```java
@InterceptorBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.CONSTRUCTOR})
public @interface Audited {}

@Interceptor
@Audited
@Priority(Interceptor.Priority.APPLICATION)
public class ConstructionAudit {
    @AroundConstruct
    void construct(InvocationContext context) throws Exception {
        var constructor = context.getConstructor();
        context.proceed();
        System.getLogger(constructor.getDeclaringClass().getName())
                .log(System.Logger.Level.DEBUG, "Constructed {0}", context.getTarget().getClass());
    }
}

@Dependent
public class OrderService {
    @Inject @Audited
    public OrderService(OrderRepository repository) { /* initialize the service */ }
}
```

Direct constructor bindings override the same binding type on the class. Matching ignores members marked `@Nonbinding`. Lower priority numbers run first. Inherited callbacks run from superclass to subclass, with overridden callbacks suppressed. Each construction has its own context data and obtains its interceptor instances through Guice. Use `getParameters()` and `setParameters(...)` to inspect and replace constructor arguments. `getTarget()` becomes available when the constructor returns. Member injection follows completion of the chain. Constructor arguments can come from discovered producer methods.

### Resolving interceptor bindings

A CDI stereotype can supply an interceptor binding, and that binding can carry further bindings. For example, a bean annotated with a stereotype that carries `@Audited` can trigger an interceptor requiring `@Logged` if `@Audited` is itself annotated with `@Logged`. Guiced expands these annotations on the classes supplied by module scanning or `IGuiceDiscovery`. A binding on the bean class takes precedence over the same binding supplied by a stereotype. Conflicting values that remain for a non-repeatable binding cause a deployment-time `DefinitionException`. Members marked `@Nonbinding` do not participate in that comparison.

Use `BeanContainer.resolveInterceptors(InterceptionType.AROUND_INVOKE, binding)` to inspect the enabled interceptors in invocation order. The returned CDI descriptors come from the same injector-local list used for constructors, business methods and lifecycle callbacks. [CDI 4.0, interceptor resolution](https://jakarta.ee/specifications/cdi/4.0/jakarta-cdi-spec-4.0.html)

## Business-method interception

Put an interceptor binding on a managed bean class or an overridable business method. Guiced registers matching priority-enabled `@AroundInvoke` callbacks with Guice AOP. Each target receives its own interceptor instances during construction. An interceptor with both callbacks can keep state from `@AroundConstruct` and use it on subsequent method calls, including calls from another thread. Each call has a fresh `InvocationContext`. Business-method interception requires Guice bytecode generation and a proxyable class and method. For explicit bean/interceptor pairs outside automatic discovery, use `CdiAroundInvoke.bind(binder, beanClass, interceptorClass)`.

A managed bean can also declare its own `@AroundInvoke` method. This works with just the bean registered for discovery. On a business call, matching external interceptors run first, followed by the target callbacks from superclass to subclass, then the business method. An override suppresses an inherited callback, including when the override is unannotated. Private callbacks on separate classes remain distinct. The discovered external and target callbacks share one `InvocationContext`, so argument replacements and context data reach the rest of the chain. If a callback catches an exception, calling `proceed()` again retries the remaining chain.

```java
@Dependent
public class Greeting {
    public String greet(String name) { return "Hello " + name; }

    @AroundInvoke
    private Object trimName(InvocationContext call) throws Exception {
        if (call.getMethod().getName().equals("greet")) {
            call.setParameters(new Object[]{((String) call.getParameters()[0]).strip()});
        }
        return call.proceed();
    }
}
```

For a non-public callback, open its declaring package to `com.guicedee.cdi` on JPMS.

## Bean lifecycle callbacks

A zero-argument `@PostConstruct` method is a Guice injection point. For discovered CDI beans the bridge runs these initializers after field and method injection. A priority-enabled interceptor can wrap initialization or destruction with a `@PostConstruct` or `@PreDestroy` method taking `InvocationContext`. Put the interceptor binding on the bean class to apply it to lifecycle events. Call `proceed()` to run the remaining interceptors and the target callbacks, superclass first. Open packages containing non-public callbacks to `com.guicedee.cdi`.

After successful initialization, the injector retains beans that need destruction. Destroying a dependent reference through CDI runs its pre-destroy chain and removes that registration. At Guiced shutdown, the registered `IGuicePreDestroy` service drains the remaining callbacks. A subsequent `inject()` gets a fresh registry.

## 🚀 Quick Start

**Step 1** — Add the dependency (see Installation above).

**Step 2** — Annotate your classes with standard Jakarta CDI annotations:

```java
@jakarta.enterprise.context.ApplicationScoped
public class GreetingService {

    public String greet(String name) {
        return "Hello, " + name + "!";
    }
}
```

**Step 3** — Inject anywhere via `@Inject`:

```java
public class WelcomeResource {

    @jakarta.inject.Inject
    private GreetingService greeter;

    public String hello(String name) {
        return greeter.greet(name);
    }
}
```

**Step 4** — Declare the dependency in your `module-info.java`:

```java
module my.app {
    requires com.guicedee.cdi;
}
```

**Step 5** — Bootstrap Guiced:

```java
IGuiceContext.registerModuleForScanning.add("my.app");
IGuiceContext.instance();

WelcomeResource resource = IGuiceContext.get(WelcomeResource.class);
resource.hello("World"); // "Hello, World!"
```

The CDI module itself is loaded automatically — no JPMS `provides` declaration is needed in your application module.

## 📐 Architecture

```mermaid
flowchart TD
    n1["Startup"]
    n2["IGuiceContext.instance()"]
    n1 --> n2
    n3["IGuiceModule hooks"]
    n2 --> n3
    n4["GuiceCDIModule.configure()"]
    n3 --> n4
    n5["bind(GuiceCDIBeanManager.class)           → Singleton"]
    n4 --> n5
    n6["bind(ICDIProvider.class)                  → GuiceCDIProvider<br/>Singleton"]
    n4 --> n6
    n7["bind(GuiceCDIBeanManagerAdapterImpl.class) → Singleton"]
    n4 --> n7
    n8["bind(BeanManager.class)                   → GuiceCDIBeanManagerAdapterImpl"]
    n4 --> n8
    n9["bind(JakartaCDIProvider.class)             → Singleton"]
    n4 --> n9
    n10["CDI.setCDIProvider(new JakartaCDIProvider())"]
    n4 --> n10
    n11["Guice SPI providers<br/>auto-registered via JPMS"]
    n2 --> n11
    n12["BindScopeProvision → Guice singleton and CDI normal contexts"]
    n11 --> n12
    n13["InjectionPointProvision    → @Inject, @Named, @PostConstruct detection"]
    n11 --> n13
    n14["BindingAnnotationsProvision → @Qualifier as binding annotation"]
    n11 --> n14
    n15["NamedAnnotationProvision   → jakarta.inject.Named → Guice Names.named()"]
    n11 --> n15
    n16["InjectorAnnotationsProvision → jakarta.inject.Inject recognition"]
    n11 --> n16
    n11 --> n17["JakartaProviderAdapter → jakarta.inject.Provider"]
    n11 --> n18["ScopeAnnotationProvision → Jakarta scope markers"]
```

### CDI Provider chain

```
CDI.current()
 → JakartaCDIProvider.getCDI()
   → GuicedCDI (singleton)
     → select(Class<T>)
       → Instance.get() resolves the selected CDI or explicit Guice binding
```

### BeanManager delegation

```
@Inject BeanManager beanManager
 → GuiceCDIBeanManagerAdapterImpl
   → getBeans(type, qualifiers)       → discovered managed beans
   → resolve(beans)                   → selected bean
   → getReference(bean, type, ctx)    → Guice lookup of the selected implementation
   → getInjectableReference(ip, ctx)   → IGuiceContext.get(ip.getType())
   → createCreationalContext(...)      → no-op implementation
```

## 🧩 SPI Providers

The CDI module registers Guice services for Jakarta annotations and provider injection.

| SPI Interface | Implementation | Purpose |
|---|---|---|
| `BindScopeProvider` | `BindScopeProvision` | Binds Jakarta singleton, the alterable application context backed by Guice singletons, dependent scope and the active Guiced call |
| `ProviderAdapter` | `JakartaProviderAdapter` | Injects `jakarta.inject.Provider<T>` for the qualified binding of `T` and resolves the instance on `get()` |
| `ScopeAnnotationProvider` | `ScopeAnnotationProvision` | Recognizes `@jakarta.inject.Scope` and `@NormalScope` |
| `InjectionPointProvider` | `InjectionPointProvision` | Detects `@Inject`, `@Named`, and `@PostConstruct` on annotated members |
| `BindingAnnotationProvider` | `BindingAnnotationsProvision` | Registers `@Qualifier` as a Guice binding annotation marker |
| `NamedAnnotationProvider` | `NamedAnnotationProvision` | Converts `jakarta.inject.Named` to `com.google.inject.name.Names.named()` |
| `InjectorAnnotationsProvider` | `InjectorAnnotationsProvision` | Identifies `jakarta.inject.Inject` as an injector annotation |

## 🫘 Core Classes

### `GuiceCDIBeanManager`

Simplified bean lookup API backed by `IGuiceContext`:

```java
@Inject
private GuiceCDIBeanManager beanManager;

// By type
MyService svc = beanManager.getBean(MyService.class);

// By type + @Named qualifier
MyService svc = beanManager.getBean(MyService.class, "primary");

// By type + annotation qualifier
MyService svc = beanManager.getBean(MyService.class, myQualifier);

// Check existence
boolean exists = beanManager.containsBean(MyService.class);
```

### `GuicedCDI`

Minimal `jakarta.enterprise.inject.spi.CDI<Object>` implementation. Returned by `CDI.current()` after the module sets the provider:

```java
CDI<Object> cdi = CDI.current();
MyService svc = cdi.select(MyService.class).get();
```

### `GuiceCDIModule`

The Guice module that wires everything together. Loaded automatically via `IGuiceModule` SPI — sort order `Integer.MAX_VALUE - 200` (loads after most modules).

## 🗺️ Module Graph

```mermaid
flowchart LR
    com_guicedee_cdi["com.guicedee.cdi"]
    com_guicedee_cdi --> com_guicedee_client["com.guicedee.client<br/>SPI contracts — IGuiceModule, IGuiceContext"]
    com_guicedee_cdi --> jakarta_cdi["jakarta.cdi<br/>Jakarta CDI API — BeanManager, CDI, CDIProvider"]
    com_guicedee_cdi --> jakarta_el["jakarta.el<br/>Expression Language — required by BeanManager interface"]
```

## 🤝 Contributing

Issues and pull requests are welcome — please add tests for new bridging behaviour or annotation support.

## 📄 License

[Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0)

## Declared API reference

Java public/protected declarations and public interface methods are parsed with the JDK compiler. This includes implementation types; package exports determine JPMS accessibility. Inherited and generated members are not expanded. Kotlin adapters retain their source and comments.

## BceAnnotations

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/BceAnnotations.java)

### BceAnnotations

```java
@Override public int getPriority();
@Override public AnnotationBuilderFactory annotationBuilderFactory();
@Override public AnnotationBuilder create(Class<? extends Annotation> type);
@Override public AnnotationBuilder create(ClassInfo type);
```

## CDI

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/CDI.java)

### CDI

```java
public static GuiceCDIBeanManager getBeanManager();
public static <T> T getBean(Class<T> beanType);
public static <T> T getBean(Class<T> beanType, String qualifier);
public static <T> boolean containsBean(Class<T> beanType);
```

## CdiApplicationContext

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/CdiApplicationContext.java)

### CdiApplicationContext

```java
public static void configure(Binder binder);
@Override public Class<? extends Annotation> getScope();
@Override public boolean isActive();
@Override @SuppressWarnings("unchecked") public <T> Provider<T> scope(Key<T> key, Provider<T> unscoped);
@Override @SuppressWarnings("unchecked") public synchronized <T> T get(Contextual<T> bean);
@Override @SuppressWarnings("unchecked") public <T> T get(Contextual<T> bean, CreationalContext<T> creation);
@Override public void destroy(Contextual<?> bean);
```

## CdiAroundInvoke

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/CdiAroundInvoke.java)

### CdiAroundInvoke

```java
public static void bind(Binder binder, Class<?> bean, Class<?> interceptor);
```

## CdiClientProxy

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/CdiClientProxy.java)

### CdiClientProxy

```java
public static boolean isProxy(Object reference);
```

## CdiPostStartup

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/CdiPostStartup.java)

### CdiPostStartup

```java
@Override public List<Uni<Boolean>> postLoad();
@Override public Integer sortOrder();
```

## CdiPreDestroy

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/CdiPreDestroy.java)

### CdiPreDestroy

```java
@Override public void onDestroy();
```

## CdiRequestContext

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/CdiRequestContext.java)

### CdiRequestContext

```java
public static void configure(Binder binder);
@Override public Class<? extends Annotation> getScope();
@Override public boolean isActive();
@Override public <T> Provider<T> scope(Key<T> key, Provider<T> unscoped);
@Override public <T> T get(Contextual<T> bean);
@Override @SuppressWarnings("unchecked") public <T> T get(Contextual<T> bean, CreationalContext<T> creation);
@Override public void destroy(Contextual<?> bean);
public void setActive(boolean active);
public void destroyInstances();
```

### OnExit

```java
@Override public void onScopeExit();
```

## GuiceCDIBeanManager

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/GuiceCDIBeanManager.java)

### GuiceCDIBeanManager

```java
public GuiceCDIBeanManager();
@com.google.inject.Inject public GuiceCDIBeanManager(Injector injector);
public <T> T getBean(Class<T> beanType);
public <T> T getBean(Class<T> beanType, String qualifier);
public <T> T getBean(Class<T> beanType, Annotation qualifier);
public <T> Set<T> getBeans(Class<T> beanType);
public <T> boolean containsBean(Class<T> beanType);
```

## GuiceCDIBeanManagerAdapter

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/GuiceCDIBeanManagerAdapter.java)

### GuiceCDIBeanManagerAdapter

```java
public GuiceCDIBeanManagerAdapter(GuiceCDIBeanManager beanManager);
@Override public <T> CreationalContext<T> createCreationalContext(Contextual<T> contextual);
@Override public Object getReference(Bean<?> bean, Type beanType, CreationalContext<?> ctx);
@Override public Object getInjectableReference(InjectionPoint injectionPoint, CreationalContext<?> ctx);
public <T> Bean<T> getBean(Class<T> beanType, Annotation... qualifiers);
public <T> Bean<T> getBean(TypeLiteral<T> beanType, Annotation... qualifiers);
@Override public Set<Bean<?>> getBeans(Type beanType, Annotation... qualifiers);
@Override public boolean isMatchingBean(Set<Type> types, Set<Annotation> qualifiers, Type required, Set<Annotation> bindings);
@Override public Set<Bean<?>> getBeans(String name);
@Override public <X> Bean<? extends X> resolve(Set<Bean<? extends X>> beans);
@Override public void validate(InjectionPoint injectionPoint);
public void fireEvent(Object event, Annotation... qualifiers);
@Override public Bean<?> getPassivationCapableBean(String id);
@Override public <T> Set<ObserverMethod<? super T>> resolveObserverMethods(T event, Annotation... qualifiers);
@Override public List<Decorator<?>> resolveDecorators(Set<Type> types, Annotation... qualifiers);
@Override public synchronized List<Interceptor<?>> resolveInterceptors(InterceptionType type, Annotation... interceptorBindings);
@Override public boolean isScope(Class<? extends Annotation> annotationType);
@Override public boolean isNormalScope(Class<? extends Annotation> annotationType);
@Override public boolean isPassivatingScope(Class<? extends Annotation> annotationType);
@Override public boolean isQualifier(Class<? extends Annotation> annotationType);
@Override public boolean areQualifiersEquivalent(Annotation qualifier1, Annotation qualifier2);
@Override public int getQualifierHashCode(Annotation qualifier);
@Override public boolean isStereotype(Class<? extends Annotation> annotationType);
@Override public Set<Annotation> getStereotypeDefinition(Class<? extends Annotation> stereotype);
@Override public boolean isInterceptorBinding(Class<? extends Annotation> annotationType);
@Override public Set<Annotation> getInterceptorBindingDefinition(Class<? extends Annotation> bindingType);
@Override public boolean areInterceptorBindingsEquivalent(Annotation binding1, Annotation binding2);
@Override public int getInterceptorBindingHashCode(Annotation binding);
@Override public Context getContext(Class<? extends Annotation> scopeType);
@Override public <T> InterceptionFactory<T> createInterceptionFactory(CreationalContext<T> ctx, Class<T> clazz);
@Override public <T> AnnotatedType<T> createAnnotatedType(Class<T> type);
@Override public <T> BeanAttributes<T> createBeanAttributes(AnnotatedType<T> annotatedType);
@Override public BeanAttributes<?> createBeanAttributes(AnnotatedMember<?> annotatedMember);
@Override public <T> InjectionTargetFactory<T> getInjectionTargetFactory(AnnotatedType<T> annotatedType);
@Override public <T> Bean<T> createBean(BeanAttributes<T> attributes, Class<T> beanClass, InjectionTargetFactory<T> injectionTargetFactory);
@Override public <T, X> Bean<T> createBean(BeanAttributes<T> attributes, Class<X> beanClass, ProducerFactory<X> producerFactory);
@Override public <X> ProducerFactory<X> getProducerFactory(AnnotatedField<? super X> field, Bean<X> declaringBean);
@Override public InjectionPoint createInjectionPoint(AnnotatedField<?> field);
@Override public InjectionPoint createInjectionPoint(AnnotatedParameter<?> parameter);
@Override public <X> ProducerFactory<X> getProducerFactory(AnnotatedMethod<? super X> method, Bean<X> declaringBean);
@Override public <T extends Extension> T getExtension(Class<T> extensionClass);
@Override public Collection<Context> getContexts(Class<? extends Annotation> scopeType);
@Override public Event<Object> getEvent();
@Override public Instance<Object> createInstance();
@Override @Deprecated(forRemoval = true) @SuppressWarnings("removal") public ELResolver getELResolver();
@Override @Deprecated(forRemoval = true) @SuppressWarnings("removal") public ExpressionFactory wrapExpressionFactory(ExpressionFactory expressionFactory);
```

## GuiceCDIBeanManagerAdapterImpl

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/GuiceCDIBeanManagerAdapterImpl.java)

### GuiceCDIBeanManagerAdapterImpl

```java
public GuiceCDIBeanManagerAdapterImpl();
@com.google.inject.Inject public GuiceCDIBeanManagerAdapterImpl(GuiceCDIBeanManager manager);
@Override public <T> Set<ObserverMethod<? super T>> resolveObserverMethods(T event, Annotation... qualifiers);
@Override public boolean isMatchingEvent(Type eventType, Set<Annotation> eventQualifiers, Type observedEventType, Set<Annotation> observedEventQualifiers);
```

## GuiceCDIModule

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/GuiceCDIModule.java)

### GuiceCDIModule

```java
@Override public IGuiceConfig<?> configure(IGuiceConfig<?> config);
@Override protected void configure();
@Override public Integer sortOrder();
```

## GuiceCDIProvider

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/GuiceCDIProvider.java)

### GuiceCDIProvider

```java
@Inject public GuiceCDIProvider(GuiceCDIBeanManager beanManager);
@Override public GuiceCDIBeanManager getBeanManager();
```

## GuiceCDIProviderImpl

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/GuiceCDIProviderImpl.java)

### GuiceCDIProviderImpl

```java
public GuiceCDIProviderImpl();
@Override public GuiceCDIBeanManager getBeanManager();
```

## GuicedCDI

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/GuicedCDI.java)

### GuicedCDI

```java
public static GuicedCDI getInstance();
@Override public BeanManager getBeanManager();
@Override public <U> Instance<U> select(Class<U> subtype, Annotation... qualifiers);
@Override public <U> Instance<U> select(TypeLiteral<U> subtype, Annotation... qualifiers);
@Override public Instance<Object> select(Annotation... qualifiers);
@Override public boolean isUnsatisfied();
@Override public boolean isAmbiguous();
@Override public void destroy(Object instance);
@Override public Handle<Object> getHandle();
@Override public Iterable<? extends Handle<Object>> handles();
@Override public Object get();
@Override public Iterator<Object> iterator();
```

## ICDIProvider

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/ICDIProvider.java)

### ICDIProvider

```java
GuiceCDIBeanManager getBeanManager();
```

## BindingAnnotationsProvision

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/implementations/BindingAnnotationsProvision.java)

### BindingAnnotationsProvision

```java
@Override public List<Class<? extends Annotation>> getBindingAnnotations();
@Override public Annotation bindingAtInjectionPoint(TypeLiteral<?> owner, TypeLiteral<?> type, AnnotatedElement point, List<Annotation> qualifiers);
@Override public Key<?> keyAtInjectionPoint(TypeLiteral<?> owner, TypeLiteral<?> type, AnnotatedElement point, List<Annotation> qualifiers);
@Override public Annotation atInjectionPoint(Annotation qualifier, AnnotatedElement point);
public static Set<Annotation> qualifiers(AnnotatedElement point);
@Override public Key<?> fallbackKeyAtInjectionPoint(Dependency<?> dependency);
public static Key<?> dependencyKey(TypeLiteral<?> owner, TypeLiteral<?> type, AnnotatedElement point);
@Override public boolean allowsNull(Key<?> key, AnnotatedElement point);
public static Key<Event<?>> eventKey(TypeLiteral<?> type, Class<?> owner, AnnotatedElement point);
public static Annotation eventSite(Class<?> owner, AnnotatedElement point);
```

## BindScopeProvision

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/implementations/BindScopeProvision.java)

### BindScopeProvision

```java
@Override public void bindScope(Binder binder);
```

## InjectionPointProvision

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/implementations/InjectionPointProvision.java)

### InjectionPointProvision

```java
@Override public Class<? extends Annotation> injectionPoint(AnnotatedElement member);
```

## InjectorAnnotationsProvision

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/implementations/InjectorAnnotationsProvision.java)

### InjectorAnnotationsProvision

```java
@Override public boolean isInjectorAnnotation(Class<? extends Annotation> annotationType);
```

## JakartaProviderAdapter

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/implementations/JakartaProviderAdapter.java)

### JakartaProviderAdapter

```java
@Override public Class<?> providerType();
@Override public <T> Provider<T> adapt(Provider<T> provider);
```

## NamedAnnotationProvision

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/implementations/NamedAnnotationProvision.java)

### NamedAnnotationProvision

```java
@Override public Named getNamedAnnotation(Annotation annotationType);
@Override public Named getNamedAnnotation(Class<? extends Annotation> annotationType);
```

## ScopeAnnotationProvision

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/implementations/ScopeAnnotationProvision.java)

### ScopeAnnotationProvision

```java
@Override public boolean allowsAbstractType(Class<? extends Annotation> scope);
@Override public boolean inheritsScope(Class<?> implementation, Class<? extends Annotation> scope);
@Override public List<Class<? extends Annotation>> getScopeAnnotations();
```

## JakartaCDIProvider

[Java source](https://github.com/GuicedEE/GuicedCDI/blob/master/src/main/java/com/guicedee/cdi/JakartaCDIProvider.java)

### JakartaCDIProvider

```java
@Override public CDI<Object> getCDI();
```
