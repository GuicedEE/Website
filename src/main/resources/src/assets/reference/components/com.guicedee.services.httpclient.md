# com.guicedee.services:httpclient

Apache httpclient JPMS

- Version line: `2.7.0`.
- Packaging: `jar`.
- JPMS module: `org.apache.httpcomponents.httpclient`.
- [Source POM](https://github.com/GuicedEE/Services/blob/master/Apache/httpclient/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Direct dependency declarations

Versions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.

- `org.apache.httpcomponents:httpclient`; scope `compile`; optional.
- `com.guicedee.services:httpcore`; scope `compile`.
- `commons-codec:commons-codec`; scope `compile`.
- `commons-logging:commons-logging`; scope `compile`.

## JPMS descriptor

```java
module org.apache.httpcomponents.httpclient {
    requires java.naming;
    requires org.apache.commons.codec;

    requires transitive java.security.jgss;
    requires transitive org.apache.commons.logging;
    requires transitive org.apache.httpcomponents.httpcore;

    exports org.apache.http.auth;
    exports org.apache.http.auth.params;
    exports org.apache.http.client;
    exports org.apache.http.client.config;
    exports org.apache.http.client.entity;
    exports org.apache.http.client.methods;
    exports org.apache.http.client.params;
    exports org.apache.http.client.protocol;
    exports org.apache.http.client.utils;
    exports org.apache.http.conn;
    exports org.apache.http.conn.params;
    exports org.apache.http.conn.routing;
    exports org.apache.http.conn.scheme;
    exports org.apache.http.conn.socket;
    exports org.apache.http.conn.ssl;
    exports org.apache.http.conn.util;
    exports org.apache.http.cookie;
    exports org.apache.http.cookie.params;
    exports org.apache.http.impl.auth;
    exports org.apache.http.impl.client;
    exports org.apache.http.impl.conn;
    exports org.apache.http.impl.conn.tsccm;
    exports org.apache.http.impl.cookie;
    exports org.apache.http.impl.execchain;
}
```

## Usage

This artifact integrates the dependencies listed above. Use their upstream public APIs and the JPMS descriptor; it does not imply a new Guiced facade. Consult the source POM for shading, relocations, service merging and native resources.
