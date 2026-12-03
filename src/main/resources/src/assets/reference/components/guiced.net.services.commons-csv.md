# guiced.net.services:commons-csv

The Apache Commons CSV library provides a simple interface for reading and writing CSV files of various types.

- Version line: `2.7.0-SNAPSHOT` (verify publication separately).
- Packaging: `jar`.
- JPMS module: `org.apache.commons.csv`.
- [Source POM](https://github.com/GuicedEE/Services/blob/master/Apache/Commons/commons-csv/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Direct dependency declarations

Versions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.

- `org.apache.commons:commons-csv`; scope `compile`; optional.
- `commons-io:commons-io`; scope `compile`.
- `commons-codec:commons-codec`; scope `compile`.

## JPMS descriptor

```java
module org.apache.commons.csv {
    exports org.apache.commons.csv;

    requires static java.sql;
    requires org.apache.commons.io;
    requires org.apache.commons.codec;
}
```

## Usage

This artifact integrates the dependencies listed above. Use their upstream public APIs and the JPMS descriptor; it does not imply a new Guiced facade. Consult the source POM for shading, relocations, service merging and native resources.
