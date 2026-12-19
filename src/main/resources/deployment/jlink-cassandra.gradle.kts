// Include filename-derived automatic modules, such as Cassandra's java.driver.core.
tasks.compileJava {
    modularity.inferModulePath.set(false)
    val modules = classpath
    classpath = files()
    inputs.files(modules)
    options.compilerArgumentProviders.add(CommandLineArgumentProvider {
        listOf("--module-path", modules.asPath)
    })
}
