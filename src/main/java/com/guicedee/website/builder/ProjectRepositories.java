package com.guicedee.website.builder;

public final class ProjectRepositories {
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
            }
            """;

    private ProjectRepositories() {}
}
