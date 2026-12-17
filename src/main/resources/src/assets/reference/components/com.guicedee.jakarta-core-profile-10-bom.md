# com.guicedee:jakarta-core-profile-10-bom

Jakarta API versions for the Guiced Jakarta EE Core Profile 10 runtime.

- Version line: `2.7.0`.
- Packaging: `pom`.
- JPMS module: not declared in this source POM/directory; inspect the build configuration.
- [Source POM](https://github.com/GuicedEE/BOM/blob/master/CoreProfile10BOM/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Module guide

Source: [README.md](https://github.com/GuicedEE/BOM/blob/master/CoreProfile10BOM/README.md). Historical version examples retain their original context.

# Guiced Jakarta Core Profile 10 BOM

For a [Jakarta Core Profile 10](https://jakarta.ee/specifications/coreprofile/10/) assembly, import `com.guicedee:jakarta-core-profile-10-bom` at the Guiced runtime version before the general Guiced BOM in the application's `dependencyManagement`. Maven uses the first imported management entry when both BOMs manage a coordinate.

| API | Version |
| --- | --- |
| Jakarta Annotations | 2.1.1 |
| Jakarta CDI and CDI language model | 4.0.1 |
| Jakarta Interceptors | 2.1.0 |
| Jakarta Dependency Injection | 2.0.1 |
| Jakarta REST | 3.1.0 |
| Jakarta JSON Processing | 2.1.3 |
| Jakarta JSON Binding | 3.0.4 |
| Jakarta EL, used by the CDI API | 5.0.1 |

Use the individual API JARs on the runtime module path. The Jakarta platform aggregate contains the same packages and would give them a second owner. The Annotations JAR contains `jakarta.annotation.ManagedBean`, required by the Core Profile 10 signature baseline.

The Guiced JSON representation modules remain part of the assembly. JSON-P and JSON-B provider behavior is tracked in [Services #80](https://github.com/GuicedEE/Services/issues/80) and [Representations #1](https://github.com/GuicedEE/Representations/issues/1).

## Signature verification

The Core Profile 10.0.1 TCK reference guide specifies signature checks at the component level. The [DevSuite runtime replay](https://github.com/GuicedEE/DevelopmentSuite/tree/master/tools/tck-runtime) runs the Annotations and CDI/Interceptors signature maps and the original JSON-P, JSON-B and REST signature tests. Jakarta Dependency Injection has a separate behavioral TCK.

The replay records the full JPMS path and takes every positive signature input from that path. It also checks that Annotations 3.0 fails the Core 10 signature map with `jakarta.annotation.ManagedBean` removed. See [BOM #11](https://github.com/GuicedEE/BOM/issues/11) for the pinned run and raw results.
