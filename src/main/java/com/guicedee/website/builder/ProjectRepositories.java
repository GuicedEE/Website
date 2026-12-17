package com.guicedee.website.builder;

public final class ProjectRepositories {
    public static final String MAVEN = """
            <repositories>
                <repository>
                    <id>central</id>
                    <url>https://repo.maven.apache.org/maven2/</url>
                </repository>
            </repositories>
            """;

    public static final String GRADLE = """
            repositories {
                mavenCentral()
            }
            """;

    private ProjectRepositories() {}
}
