package com.guicedee.website.builder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Embed the deployment templates without interpreting GitHub expressions as TypeScript. */
public final class DeploymentBuilder {
    private DeploymentBuilder() {}

    public static String resolveJlinkVersions(String xml) {
        var versions = new Properties();
        try {
            versions.load(new ByteArrayInputStream(resource("versions.properties")));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        for (var key : new String[]{"maven.jlink.version", "maven.asm.version"}) {
            var version = versions.getProperty(key, "");
            if (version.isBlank() || version.contains("${")) throw new IllegalStateException("Unresolved " + key);
            xml = xml.replace("${" + key + "}", version);
        }
        return xml;
    }

    public static String methods() {
        var source = new String(resource("generate.ts"), StandardCharsets.UTF_8);
        return Pattern.compile("@@([a-z.-]+)@@").matcher(source).replaceAll(match ->
                Matcher.quoteReplacement("atob('" + Base64.getEncoder().encodeToString(resource(match.group(1))) + "')"));
    }

    private static byte[] resource(String file) {
        try (var stream = DeploymentBuilder.class.getResourceAsStream("/deployment/" + file)) {
            if (stream == null) throw new IllegalStateException("Missing deployment resource " + file);
            var bytes = stream.readAllBytes();
            if (!file.equals("jlink.xml")) return bytes;
            return resolveJlinkVersions(new String(bytes, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
