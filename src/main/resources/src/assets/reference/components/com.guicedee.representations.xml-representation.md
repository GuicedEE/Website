# com.guicedee.representations:xml-representation

XML Representation

- Version line: `2.7.0`.
- Packaging: `jar`.
- JPMS module: `com.guicedee.xmlrepresentation`.
- [Source POM](https://github.com/GuicedEE/XMLRepresentation/blob/master/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Direct dependency declarations

Versions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.

- `com.guicedee:client`; scope `compile`.
- `jakarta.xml.bind:jakarta.xml.bind-api`; scope `compile`.
- `org.glassfish.jaxb:jaxb-runtime`; scope `compile`.
- `jakarta.validation:jakarta.validation-api`; scope `compile`.
- `org.projectlombok:lombok`; scope `compile`.
- `org.junit.jupiter:junit-jupiter`; scope `test`.

## JPMS descriptor

```java
module com.guicedee.xmlrepresentation {
    exports com.guicedee.modules.services.xmlrepresentation;

    requires transitive org.glassfish.jaxb.runtime;
    requires transitive com.guicedee.client;
    requires static lombok;
    requires java.logging;
    requires java.xml;
    requires jakarta.xml.bind;
    requires jakarta.validation;

    provides com.guicedee.client.services.lifecycle.IGuicePreDestroy with
            com.guicedee.modules.services.xmlrepresentation.XmlContextShutdown;
}
```

## Module guide

Source: [README.md](https://github.com/GuicedEE/XMLRepresentation/blob/master/README.md). Historical version examples retain their original context.

# XMLRepresentation

Represents objects as XML using JAXB.

## Native Image

This module depends on GlassFish JAXB Runtime and Core **4.0.9**, as pinned by
the Guiced Jakarta BOM. Its JAR contains the reachability metadata under
`META-INF/native-image/com.guicedee.modules.representations/xml-representation/`.
The JAXB JARs retain their upstream JPMS descriptors and service providers.

The navigator entry matches the [GraalVM metadata tested against JAXB 4.0.9](https://github.com/oracle/graalvm-reachability-metadata/blob/master/metadata/org.glassfish.jaxb/jaxb-runtime/3.0.2/reachability-metadata.json).
The registrations here cover the observed JAXB method and constructor lookups
and model diagnostics. JAXB 4.0.9 constructs its property implementations directly.
The Hibernate Core wrapper owns metadata for its persistence XML model.

## Declared API reference

Java public/protected declarations and public interface methods are parsed with the JDK compiler. This includes implementation types; package exports determine JPMS accessibility. Inherited and generated members are not expanded. Kotlin adapters retain their source and comments.

## IXmlRepresentation

[Java source](https://github.com/GuicedEE/XMLRepresentation/blob/master/src/main/java/com/guicedee/modules/services/xmlrepresentation/IXmlRepresentation.java)

### IXmlRepresentation

```java
default J fromXml(String xml, Class<J> type);
@SuppressWarnings("unchecked") default String toXml();
default boolean isResolveExternalEntities();
default boolean isSupportDTD();
default boolean isFormattedOutput();
default boolean isFragment();
```

## XmlContextShutdown

[Java source](https://github.com/GuicedEE/XMLRepresentation/blob/master/src/main/java/com/guicedee/modules/services/xmlrepresentation/XmlContextShutdown.java)

### XmlContextShutdown

```java
@Override public void onDestroy();
@Override public Integer shutdownSortOrder();
```

## XmlRenderException

[Java source](https://github.com/GuicedEE/XMLRepresentation/blob/master/src/main/java/com/guicedee/modules/services/xmlrepresentation/XmlRenderException.java)

### XmlRenderException

```java
public XmlRenderException();
public XmlRenderException(String message);
public XmlRenderException(String message, Throwable cause);
public XmlRenderException(Throwable cause);
public XmlRenderException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace);
```
