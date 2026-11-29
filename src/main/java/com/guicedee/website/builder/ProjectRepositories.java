package com.guicedee.website.builder;

public final class ProjectRepositories
{
    public static final String MAVEN = """
            <repositories>
                <repository>
                    <id>guicednet-releases</id>
                    <url>https://maven.guiced.net/releases/</url>
                    <snapshots><enabled>false</enabled></snapshots>
                </repository>
                <repository>
                    <id>guicednet-snapshots</id>
                    <url>https://maven.guiced.net/snapshots/</url>
                    <releases><enabled>false</enabled></releases>
                    <snapshots><enabled>true</enabled></snapshots>
                </repository>
                <!-- For GitHub Packages fallback, configure Maven server github with a package-read token. -->
                <repository>
                    <id>github</id>
                    <url>https://maven.pkg.github.com/guicedee/packages</url>
                    <snapshots><enabled>true</enabled></snapshots>
                </repository>
            </repositories>
            """;

    public static final String GRADLE = """
            repositories {
                mavenCentral()
                maven {
                    url = uri("https://maven.guiced.net/releases/")
                    mavenContent { releasesOnly() }
                    content { includeGroupByRegex("guiced[.]net([.].*)?") }
                }
                maven {
                    url = uri("https://maven.guiced.net/snapshots/")
                    mavenContent { snapshotsOnly() }
                    content { includeGroupByRegex("guiced[.]net([.].*)?") }
                }
                val githubUser = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR"))
                val githubToken = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN"))
                if (githubUser.isPresent && githubToken.isPresent) {
                    maven {
                        url = uri("https://maven.pkg.github.com/guicedee/packages")
                        credentials {
                            username = githubUser.get()
                            password = githubToken.get()
                        }
                        content { includeGroupByRegex("guiced[.]net([.].*)?") }
                    }
                }
            }
            """;

    private ProjectRepositories()
    {
    }
}
