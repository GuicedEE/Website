# com.guicedee:parent

The parent POM file for Guiced Builds

- Version line: `2.7.0`.
- Packaging: `pom`.
- JPMS module: not declared in this source POM/directory; inspect the build configuration.
- [Source POM](https://github.com/GuicedEE/Parent/blob/master/pom.xml).
- [Reference guide](https://guicedee.com/reference/overview.md).

## Direct dependency declarations

Versions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.

- `org.projectlombok:lombok`; scope `provided`.
- `org.junit.platform:junit-platform-launcher`; scope `test`.

## Module guide

Source: [README.md](https://github.com/GuicedEE/Parent/blob/master/README.md). Historical version examples retain their original context.

# 🧩 Guiced Parent POM

[![JDK](https://img.shields.io/badge/JDK-25%2B-0A7?logo=java)](https://openjdk.org/projects/jdk/25/)
[![Build](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://www.apache.org/licenses/LICENSE-2.0)

The Guiced Parent POM centralizes plugin management, encoding, Java toolchain, and shared build configuration across Guiced modules.

## 🔧 Usage (Maven)
```
<parent>
  <groupId>com.guicedee</groupId>
  <artifactId>parent</artifactId>
  <version>${guiced.version}</version>
</parent>
```

## 📚 Docs & Rules
- Pact: `PACT.md`
- Rules: `RULES.md`
- Guides: `GUIDES.md`
- Architecture index: `docs/architecture/README.md`

## 📝 License & Contributions
- License: Apache 2.0
- Contributions: Issues/PRs welcome.

## Inherited test coverage

Run `mvn clean verify -Pcoverage` in the consuming module. JaCoCo sets
`argLine` before test forks start. Surefire and Failsafe evaluate it late.
Without coverage the default is empty. Both phases append to the module's
execution data and verify writes `target/site/jacoco/jacoco.xml`.
Bind Failsafe integration-test and verify in modules with integration tests.
Use forked JVMs and retain source and line debug information.

A child plugin configuration replaces the inherited argument list. Keep
the late token exactly once alongside existing opens and exclusions in
each overridden test plugin, for example

```xml
<argLine>@{argLine} --add-opens java.base/java.lang=ALL-UNNAMED</argLine>
```

Client already uses this convention. Guiced-Vert.x pairs an explicit
prepare-agent propertyName with `@{jacocoArgLine}`. Keep that pair together
or migrate both settings together. Do not add a second agent. Remote
consumers need the updated parent snapshot published and refreshed first.

Run `python factory/scenarios/Parent-4/verify.py` to check inactive forks,
the deliberately broken override, inherited defaults and the corrected
override. The fixture resolves the local parent by relative path.
