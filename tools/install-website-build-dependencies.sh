#!/usr/bin/env bash
set -euo pipefail

suite=${1:?Pass the pinned DevelopmentSuite checkout}
settings=.github/maven-settings.xml

# Install the GuicedEE runtime and JWebMP generator against the same source baseline.
# Published 2.6.0 and 2.0.3-SNAPSHOT artifacts span the ClassGraph and JSON migrations.
modules=(
  GuicedEE/client
  GuicedEE/representations/json
  GuicedEE/vertx
  GuicedEE/inject
  GuicedEE/web
  JWebMP/bom
  JWebMP/parent
  JWebMP/testlib
  JWebMP/client
  JWebMP/core
  JWebMP/vertx
  JWebMP/plugins/tsclient
  JWebMP/plugins/weather-icons
  JWebMP/plugins/angular
  JWebMP/plugins/angular-maven-plugin
  JWebMP/plugins/easing
  JWebMP/plugins/fontawesome
  JWebMP/plugins/fontawesome-pro
  JWebMP/plugins/webawesome
  JWebMP/plugins/webawesome-pro
  JWebMP/plugins/prism
  JWebMP/plugins/markdown
)

for module in "${modules[@]}"; do
  mvn -B -ntp --settings "$settings" --file "$suite/$module/pom.xml" \
    -Dmaven.test.skip=true -Dmaven.javadoc.skip=true install
done
