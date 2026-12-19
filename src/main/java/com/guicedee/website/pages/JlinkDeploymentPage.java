package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-jlink-deployment")
@NgRoutable(path = "platform/jlink-deployment")
public class JlinkDeploymentPage extends WebsitePage<JlinkDeploymentPage> implements INgComponent<JlinkDeploymentPage> {
    public JlinkDeploymentPage() {
        add(buildJLinkShippingSection());
    }

    private WaStack<?> buildJLinkShippingSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var intro = bodyTextHtml(
                "Build a self-contained runtime from your JPMS modules. Use a separate Maven bundle or configure ModiTect in the application build. Both approaches let you deploy without installing a JDK on the host.",
                "m");
        intro.setWaColorText("quiet");
        content.add(intro);

        content.add(headingText("h2", "l", "Maven JLink Plugin"));
        content.add(mavenJlinkDetails("com.example.Main"));
        content.add(headingText("h2", "l", "ModiTect"));
        content.add(mavenGradleCodeBlock("ModiTect JLink → Docker with mvn/gradle package", """
                        <!-- pom.xml — moditect-maven-plugin creates the JLink image -->
                        <plugin>
                            <groupId>org.moditect</groupId>
                            <artifactId>moditect-maven-plugin</artifactId>
                            <executions>
                                <execution>
                                    <id>add-module-infos</id>
                                    <phase>none</phase>
                                    <configuration combine.self="override">
                                        <skip>true</skip>
                                    </configuration>
                                </execution>
                                <execution>
                                    <id>create-runtime-image</id>
                                    <phase>package</phase>
                                    <goals>
                                        <goal>create-runtime-image</goal>
                                    </goals>
                                    <configuration>
                                        <modulePath>
                                            <path>${project.build.directory}/libs</path>
                                            <path>${project.build.directory}/${project.build.finalName}.jar</path>
                                        </modulePath>
                                        <modules>
                                            <module>my.service</module>
                                        </modules>
                                        <jarInclusionPolicy>NONE</jarInclusionPolicy>
                                        <launcher>
                                            <name>myservice</name>
                                            <module>my.service/com.example.Main</module>
                                        </launcher>
                                        <noHeaderFiles>true</noHeaderFiles>
                                        <noManPages>true</noManPages>
                                        <stripDebug>true</stripDebug>
                                        <outputDirectory>
                                            ${project.build.directory}/jlink-image
                                        </outputDirectory>
                                    </configuration>
                                </execution>
                            </executions>
                        </plugin>

                        # 1. Build the JLink custom runtime
                        mvn clean package

                        # 2. Package into a minimal Docker image
                        # Dockerfile:
                        #   FROM gcr.io/distroless/base-nossl-debian12
                        #   COPY target/jlink-image /app/jrt
                        #   ENTRYPOINT ["/app/jrt/bin/myservice"]
                        docker build -t my-service:latest .

                        # 3. Push and deploy
                        docker push registry.example.com/my-service:latest""", """
                        // build.gradle — moditect Gradle plugin creates the JLink image
                        plugins {
                            id 'org.moditect.gradleplugin' version '1.3.0.Final'
                        }

                        moditect {
                            createRuntimeImage {
                                modulePath = [
                                    file("${buildDir}/libs"),
                                    tasks.jar.archiveFile
                                ]
                                modules = ['my.service']
                                jarInclusionPolicy = 'NONE'
                                launcher {
                                    name = 'myservice'
                                    module = 'my.service/com.example.Main'
                                }
                                noHeaderFiles = true
                                noManPages = true
                                stripDebug = true
                                outputDirectory = file("${buildDir}/jlink-image")
                            }
                        }

                        // 1. Build the JLink custom runtime
                        // gradle build

                        // 2. Package into a minimal Docker image
                        // Dockerfile:
                        //   FROM gcr.io/distroless/base-nossl-debian12
                        //   COPY build/jlink-image /app/jrt
                        //   ENTRYPOINT ["/app/jrt/bin/myservice"]
                        // docker build -t my-service:latest .

                        // 3. Push and deploy
                        // docker push registry.example.com/my-service:latest"""));

        content.add(headingText("h2", "l", "Deployment options"));
        var grid = new WaGrid<>();
        grid.setMinColumnSize("15rem");
        grid.setGap(PageSize.Medium);

        grid.add(usageCardHtml(
                "Native JREs",
                "Use the " + brandCode("moditect-maven-plugin") + " with " + brandCode("create-runtime-image")
                        + " to build a trimmed Java runtime. "
                        + "Only the modules your app requires are included — everything else is stripped.",
                "From ~500 MB JDK to ~40 MB custom image.",
                "Check which modules made it into the runtime image. Look for the application and its service providers.",
                fixedUsage("runtime/bin/java --list-modules", "bash")));

        grid.add(usageCardHtml(
                "JPackage installers",
                "Use " + brandCode("jpackage") + " to wrap your JLink image into a native installer — "
                        + "MSI on Windows, DEB/RPM on Linux, DMG on macOS. Zero JDK installation required by end users.",
                "Real desktop/server installers.",
                "On a Debian build host with packaging tools installed, wrap the runtime containing the orders module in a DEB.",
                fixedUsage("jpackage --type deb --name Orders --runtime-image runtime --module example.orders/example.Main", "bash")));

        grid.add(usageCard(
                "Minimal Docker containers",
                "Copy the JLink image into a scratch or distroless base. "
                        + "No JDK layer, no package manager, no shell — just your application and its runtime. "
                        + "Cloud Run, Kubernetes, and ECS ship these instantly.",
                "~40-60 MB Docker images.",
                "Copy a compatible Linux runtime and launcher into the image. Check native library dependencies on the target architecture.",
                fixedUsage("FROM debian:bookworm-slim\nCOPY runtime /opt/orders\nENTRYPOINT [\"/opt/orders/bin/orders\"]", "dockerfile")));

        grid.add(usageCardHtml(
                "Incredible startup time on JRT",
                "JLink custom runtimes utilize the module path, and the JRT filesystem. " + "Combined with "
                        + brandCode("Vert.x") + "'s non-blocking boot and " + brandCode("ClassGraph")
                        + "'s fast scanning, " + "REST services run on a reactive, application-linked runtime.",
                "Cold-start friendly for serverless.",
                "Measure time to the first successful health response across repeated cold launches. Use the same readiness probe for both runtimes.",
                fixedUsage("time until curl -fsS http://localhost:8080/health; do sleep 0.1; done", "bash")));

        grid.add(usageCard(
                "CI/CD pipeline integration",
                "Your CI builds the JLink image and pushes it to a container registry. "
                        + "Terraform / Cloud Run / Kubernetes deploys reference the JLink image — never a fat JAR on a generic JDK (But you can if you want to...).",
                "No JARs in production.",
                "In CI, validate module resolution before packaging. Fail the build if the linked runtime reports conflicts.",
                fixedUsage("runtime/bin/java --validate-modules", "bash")));

        grid.add(usageCardHtml(
                "50+ JPMS service wrappers",
                "Third-party libraries (Hibernate, Jackson, Vert.x, Netty, Log4j2) ship as proper JPMS modules "
                        + "with " + brandCode("exports") + ", " + brandCode("requires") + ", and "
                        + brandCode("provides") + ". JLink resolves the entire dependency graph cleanly.",
                "No automatic-module hacks.",
                "Inspect a library before linking. If it is automatic, select the corresponding explicit wrapper from the services catalog.",
                fixedUsage("jar --describe-module --file library.jar", "bash")));

        content.add(grid);

        content.add(headingText("h2", "l", "Check module dependencies"));
        content.add(codeBlockWithTitle("Verify your module graph before shipping", """
                        # Check what your app actually uses at runtime
                        java --show-module-resolution -m my.service

                        # Or validate providers with jlink directly
                        jlink \\
                          --module-path target/libs \\
                          --add-modules my.service \\
                          --suggest-providers""", "bash"));

        content.add(headingText("h2", "l", "Run JLink manually"));
        content.add(infoNote("With Maven, ModiTect runs JLink during `mvn package`. Skip the manual command if you already built the image."));
        content.add(codeBlockWithTitle("Build the runtime directly",
                "jlink --module-path target/libs --add-modules my.service --output target/jlink-image --strip-debug --no-header-files --no-man-pages",
                "bash"));
        content.add(richText("Check the `uses` and `provides` directives in `module-info.java` against the providers your runtime needs.", "m"));

        content.add(richText("Compare [Native Image deployment](/platform/native-image-deployment) for OS-specific executables and [WebAssembly deployment](/platform/webassembly-deployment) for browser applications and standalone WASI commands.", "m"));

        return platformPage(PlatformTopic.JLINK_DEPLOYMENT,
                "Custom runtimes in minimal Docker containers",
                "JPMS Level 3 means every module participates in JLink. Build a custom JRE, copy it into a distroless container, and deploy instantly.",
                content);
    }
}
