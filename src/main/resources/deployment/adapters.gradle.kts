val adaptModules by tasks.registering(Exec::class) {
    val deps = configurations.runtimeClasspath.get()
    val output = layout.buildDirectory.dir("named-modules")
    inputs.files(deps, "ModuleAdapters.java")
    outputs.dir(output)
    executable(javaToolchains.launcherFor(java.toolchain).get().executablePath.asFile)
    doFirst {
        val paths = temporaryDir.resolve("paths.txt")
        paths.writeText(deps.asPath)
        args("ModuleAdapters.java", output.get().asFile, "@" + paths.absolutePath)
    }
}

