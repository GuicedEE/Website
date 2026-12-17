# com.guicedee.services:httpcore

Apache httpcore JPMS

- Version line: `2.7.0`.
- Packaging: `jar`.
- JPMS module: `org.apache.httpcomponents.httpcore`.
- [Source POM](https://github.com/GuicedEE/Services/blob/master/Apache/httpcore/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Direct dependency declarations

Versions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.

- `org.apache.httpcomponents:httpcore`; scope `compile`; optional.

## JPMS descriptor

```java
module org.apache.httpcomponents.httpcore {
    exports org.apache.http;
    exports org.apache.http.annotation;
    exports org.apache.http.concurrent;
    exports org.apache.http.config;
    exports org.apache.http.entity;
    exports org.apache.http.impl;
    exports org.apache.http.impl.bootstrap;
    exports org.apache.http.impl.entity;
    exports org.apache.http.impl.io;
    exports org.apache.http.impl.pool;
    exports org.apache.http.io;
    exports org.apache.http.message;
    exports org.apache.http.params;
    exports org.apache.http.pool;
    exports org.apache.http.protocol;
    exports org.apache.http.ssl;
    exports org.apache.http.util;
}
```

## Usage

This artifact integrates the dependencies listed above. Use their upstream public APIs and the JPMS descriptor; it does not imply a new Guiced facade. Consult the source POM for shading, relocations, service merging and native resources.
