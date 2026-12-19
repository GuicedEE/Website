val jlink by tasks.registering(Exec::class) {
    val application = tasks.jar.flatMap { it.archiveFile }
    val modules = files(@ADAPTERS@application, configurations.runtimeClasspath)
    val image = layout.buildDirectory.dir("jlink-image")
    val jdk = javaToolchains.launcherFor(java.toolchain).get().metadata.installationPath
    inputs.files(modules)
    outputs.dir(image)
    executable(jdk.file("bin/jlink").asFile)
    args(@LINK_OPTIONS@"--add-modules", "@MODULE@,@PROVIDERS@jdk.crypto.ec,jdk.zipfs,jdk.management,java.instrument",
        "--launcher", "launch=@MAIN@", "--no-header-files", "--no-man-pages",
        "--strip-debug", "--compress=zip-9", "--output", image.get().asFile)
    // A response file keeps long Windows module paths off the command line.
    doFirst {
        // Gradle creates output directories before Exec, but jlink needs a new path.
        image.get().asFile.deleteRecursively()
        val arguments = temporaryDir.resolve("modules.args")
        arguments.writeText("--module-path \"" + modules.asPath.replace('\\', '/') + "\"")
        args("@" + arguments.absolutePath)
    }
}
tasks.assemble { dependsOn(jlink) }
