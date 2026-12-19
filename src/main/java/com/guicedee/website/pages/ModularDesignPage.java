package com.guicedee.website.pages;

import com.guicedee.website.builder.ProjectRepositories;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-modular-design")
@NgRoutable(path = "platform/modular-design")
public class ModularDesignPage extends WebsitePage<ModularDesignPage> implements INgComponent<ModularDesignPage> {
    public ModularDesignPage() {
        add(buildModularBuildSection());
    }

    private WaStack<?> buildModularBuildSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        String maven = """
                        <dependencyManagement>
                            <dependencies>
                                <dependency>
                                    <groupId>com.guicedee</groupId>
                                    <artifactId>bom</artifactId>
                                    <version>2.7.0</version>
                                    <type>pom</type>
                                    <scope>import</scope>
                                </dependency>
                            </dependencies>
                        </dependencyManagement>

                        <!-- Then just add what you need — no versions required -->
                        <dependencies>
                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>rest</artifactId>
                            </dependency>
                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>persistence</artifactId>
                            </dependency>%s
                        </dependencies>""";
        String gradle = """
                        @GRADLE_REPOSITORIES@

                        // Import the BOM — all versions aligned
                        dependencies {
                            implementation(platform("com.guicedee:bom:2.7.0"))

                            // Then just add what you need — no versions required
                            implementation("com.guicedee:rest")
                            implementation("com.guicedee:persistence")%s
                        }""";
        gradle = gradle.replace("@GRADLE_REPOSITORIES@", ProjectRepositories.GRADLE.stripTrailing());
        String kotlinDependency = """

                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>kotlin</artifactId>
                                <version>2.7.0</version>
                            </dependency>
                        """.stripTrailing();
        content.add(languageChoice("The BOM — one import, everything aligned",
                buildToolSamples(maven.formatted(""), gradle.formatted(""), "xml", "kotlin"),
                buildToolSamples(maven.formatted(kotlinDependency),
                        gradle.formatted("\n    implementation(\"com.guicedee:kotlin:2.7.0\")"), "xml", "kotlin")));
        content.add(infoNote("The BOM aligns versions. Add each dependency you need separately."));
        content.add(kotlinNote("In `src/main/java/module-info.java`, add `requires com.guicedee.kotlin;`. The [App Builder](/builder) includes the dependency, compiler setup and module declaration for you."));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("15rem");
        grid.setGap(PageSize.Medium);

        grid.add(usageCardHtml(
                "Choose your modules",
                "Start with " + brandCode("inject") + ". Add " + brandCode("rest") + " for an API or "
                        + brandCode("kafka") + " for event streams.",
                "Each module has its own JPMS descriptor.",
                "After adding the REST dependency, declare the module in module-info.java so the compiler can resolve its API.",
                moduleUsage("requires com.guicedee.rest;")));

        grid.add(usageCard(
                "JLink / JPackage ready",
                "Every artifact is JPMS Level 3 — build custom JRE images with only the modules your app needs. "
                        + "Deploy as a native installer or minimal Docker image.",
                "From 500 MB JRE to 40 MB custom runtime.",
                "Build a runtime for your modular app. Put your application and its dependencies in mods, then run the launcher from runtime/bin.",
                fixedUsage("jlink --module-path \"$JAVA_HOME/jmods:mods\" --add-modules example.orders --launcher orders=example.orders/example.Main --output runtime", "bash")));

        grid.add(usageCardHtml(
                "One BOM, all versions aligned",
                "Import " + brandCode("bom") + " to align your dependency versions.",
                "The modules are tested together.",
                "Import the BOM once, then declare the modules your application uses.",
                buildUsage(maven.formatted(""), gradle.formatted(""), maven.formatted(kotlinDependency),
                        gradle.formatted("\n    implementation(\"com.guicedee:kotlin:2.7.0\")"))));

        grid.add(usageCardHtml(
                "Grouped library wrappers",
                "Guiced packages Hibernate, Jackson and Vert.x with " + brandCode("module-info.java") + " descriptors.",
                "Each descriptor lists the packages and dependencies the module needs.",
                "Inspect a wrapper before adding it to module-info.java. Check the module name and exported packages in the output.",
                fixedUsage("jar --describe-module --file library.jar", "bash")));

        content.add(grid);

        return platformPage(PlatformTopic.MODULAR_DESIGN,
                "Ship only what you need",
                "Build a runtime from the modules your application uses.",
                content);
    }
}
