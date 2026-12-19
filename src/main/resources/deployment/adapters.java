import java.io.File;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.attribute.ModuleAttribute;
import java.lang.constant.ClassDesc;
import java.lang.constant.ModuleDesc;
import java.lang.constant.PackageDesc;
import java.lang.module.ModuleFinder;
import java.lang.reflect.AccessFlag;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.*;

// Build-only descriptors for upstream automatic modules. Keep their JPMS names and SPI providers.
// The dependency cache stays untouched. Only the linked runtime is shipped.
class ModuleAdapters {
    private static final Map<String, String> READS = Map.ofEntries(
        Map.entry("com.google.protobuf", "java.logging jdk.unsupported"),
        Map.entry("com.google.protobuf.util", "com.google.protobuf com.google.common com.google.gson java.logging java.sql"),
        Map.entry("jsr305", ""),
        Map.entry("com.oracle.database.jdbc", "java.logging java.management java.naming java.security.jgss java.sql java.transaction.xa java.xml jdk.net jdk.security.jgss org.objectweb.asm"),
        Map.entry("com.ibm.mq.jakarta", "jakarta.messaging java.compiler java.logging java.management java.naming java.sql java.transaction.xa java.xml org.bouncycastle.pkix org.bouncycastle.provider org.bouncycastle.util org.json"),
        Map.entry("hamcrest.core", ""),
        Map.entry("junit", "hamcrest.core java.management"),
        Map.entry("com.microsoft.aad.msal4j", "com.azure.json java.desktop java.xml jdk.httpserver org.slf4j"),
        Map.entry("msal4j.persistence.extension", "com.microsoft.aad.msal4j com.sun.jna com.sun.jna.platform java.management org.slf4j"),
        Map.entry("reactor.netty.core", "io.netty.buffer io.netty.codec io.netty.codec.http io.netty.common io.netty.handler io.netty.handler.proxy io.netty.resolver io.netty.resolver.dns io.netty.transport io.netty.transport.classes.epoll io.netty.transport.classes.kqueue io.netty.transport.unix.common org.reactivestreams reactor.core java.logging"),
        Map.entry("reactor.netty.http", "io.netty.buffer io.netty.codec io.netty.codec.classes.quic io.netty.codec.compression io.netty.codec.http io.netty.codec.http2 io.netty.codec.http3 io.netty.common io.netty.handler io.netty.resolver io.netty.transport io.netty.transport.unix.common java.management org.reactivestreams reactor.core reactor.netty.core"),
        Map.entry("HdrHistogram", ""),
        Map.entry("com.datastax.oss.protocol", ""),
        Map.entry("com.github.spotbugs.annotations", "jsr305"),
        Map.entry("java.driver.shaded.guava", "java.logging jdk.unsupported"),
        Map.entry("jcip.annotations", ""),
        Map.entry("jnr.a64asm", ""),
        Map.entry("jnr.x86asm", ""),
        Map.entry("org.jnrproject.constants", ""),
        Map.entry("org.jnrproject.jffi.nativelibs", ""),
        Map.entry("org.jnrproject.jffi", "java.logging jdk.unsupported org.jnrproject.jffi.nativelibs"),
        Map.entry("org.jnrproject.ffi", "java.logging jnr.a64asm jnr.x86asm org.jnrproject.jffi org.objectweb.asm org.objectweb.asm.commons org.objectweb.asm.util org.objectweb.asm.tree org.objectweb.asm.tree.analysis"),
        Map.entry("org.jnrproject.posix", "java.logging java.management jdk.unsupported org.jnrproject.constants org.jnrproject.ffi"),
        Map.entry("typesafe.config", "java.desktop"),
        Map.entry("java.driver.core", "HdrHistogram com.codahale.metrics com.datastax.oss.protocol com.fasterxml.jackson.annotation com.fasterxml.jackson.core com.fasterxml.jackson.databind io.netty.buffer io.netty.codec io.netty.common io.netty.handler io.netty.transport java.driver.shaded.guava java.management java.naming java.security.sasl org.jnrproject.posix org.reactivestreams org.slf4j typesafe.config")
    );

    // Kafka's service JAR embeds Zstd JNI. When the dedicated module is present,
    // retain Kafka's descriptor and services but use just one set of native libraries.
    private static void shareZstd(Path jar, Path target) throws Exception {
        try (var input = new JarFile(jar.toFile());
             var out = new JarOutputStream(Files.newOutputStream(target))) {
            for (var entry : Collections.list(input.entries())) {
                String name = entry.getName();
                if (entry.isDirectory() || name.startsWith("com/github/luben/zstd/") ||
                        name.startsWith("META-INF/versions/") && name.contains("/com/github/luben/zstd/") ||
                        name.contains("/libzstd-jni-")) continue;
                out.putNextEntry(new JarEntry(name));
                try (var stream = input.getInputStream(entry)) {
                    if (name.equals("module-info.class")) {
                        var original = ClassFile.of().parse(stream.readAllBytes()).findAttribute(Attributes.module()).orElseThrow();
                        var info = ModuleAttribute.of(original.moduleName(), builder -> {
                            builder.moduleFlags(original.moduleFlagsMask());
                            original.moduleVersion().ifPresent(v -> builder.moduleVersion(v.stringValue()));
                            original.requires().forEach(builder::requires);
                            builder.requires(ModuleDesc.of("com.github.luben.zstd_jni"), 0, null);
                            original.exports().forEach(builder::exports);
                            original.opens().forEach(builder::opens);
                            original.uses().forEach(builder::uses);
                            original.provides().forEach(builder::provides);
                        });
                        out.write(ClassFile.of().buildModule(info));
                    } else stream.transferTo(out);
                }
                out.closeEntry();
            }
        }
    }

    public static void main(String[] args) throws Exception {
        Path output = Files.createDirectories(Path.of(args[0]));
        String path = args[1].startsWith("@") ? Files.readString(Path.of(args[1].substring(1))) : args[1];
        var inputs = Arrays.stream(path.split(File.pathSeparator)).map(Path::of)
                .filter(Files::isRegularFile).toArray(Path[]::new);
        var finder = ModuleFinder.of(inputs);
        Path kafka = output.resolve("org.apache.kafka.client.jar");
        Files.deleteIfExists(kafka);
        if (finder.find("com.github.luben.zstd_jni").isPresent()) {
            var client = finder.find("org.apache.kafka.client");
            if (client.isPresent() && client.get().descriptor().packages().contains("com.github.luben.zstd")) {
                shareZstd(Path.of(client.get().location().orElseThrow()), kafka);
            }
        }
        var packages = new HashSet<String>();
        ModuleFinder.compose(ModuleFinder.ofSystem(), finder).findAll()
                .forEach(m -> packages.addAll(m.descriptor().packages()));
        for (var name : READS.keySet()) Files.deleteIfExists(output.resolve(name + ".jar"));
        for (var module : finder.findAll()) {
            var descriptor = module.descriptor();
            if (!descriptor.isAutomatic() || !READS.containsKey(descriptor.name())) continue;
            Path jar = Path.of(module.location().orElseThrow());
            Path target = output.resolve(descriptor.name() + ".jar");
            var info = ModuleAttribute.of(ModuleDesc.of(descriptor.name()), builder -> {
                builder.moduleFlags(AccessFlag.OPEN);
                builder.requires(ModuleDesc.of("java.base"), ClassFile.ACC_MANDATED, null);
                descriptor.rawVersion().ifPresent(builder::moduleVersion);
                for (String name : READS.get(descriptor.name()).split(" ")) {
                    if (!name.isEmpty()) builder.requires(ModuleDesc.of(name), 0, null);
                }
                for (String pkg : new TreeSet<>(descriptor.packages())) builder.exports(PackageDesc.of(pkg), 0);
                for (var provider : descriptor.provides()) {
                    var service = ClassDesc.of(provider.service());
                    if (!packages.contains(service.packageName())) continue; // Optional SPI absent from the graph.
                    builder.uses(service);
                    builder.provides(service, provider.providers().stream().map(ClassDesc::of).toArray(ClassDesc[]::new));
                }
            });
            try (var input = new JarFile(jar.toFile());
                 var out = new JarOutputStream(Files.newOutputStream(target))) {
                for (var entry : Collections.list(input.entries())) {
                    out.putNextEntry(new JarEntry(entry.getName()));
                    try (var stream = input.getInputStream(entry)) { stream.transferTo(out); }
                    out.closeEntry();
                }
                out.putNextEntry(new JarEntry("module-info.class"));
                out.write(ClassFile.of().buildModule(info));
                out.closeEntry();
            }
        }
    }
}
