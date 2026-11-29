package io.micronaut.graphql.tools.codegen

import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.process.CommandLineArgumentProvider
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.JavaExec
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity

/**
 * Runs the server mode of the code generator for an internal test suite, the way the generator test suites of Micronaut run
 * their generators: a JavaExec of a single-file launcher over the classes of the generator module, not the published plugin.
 * The sources go to [sourcesDirectory] and the resource files to [resourcesDirectory]; both are wiped before each run, so a
 * file that the generator no longer writes disappears.
 */
@CacheableTask
abstract class GenerateServerCode : JavaExec() {

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val schemaDirectory: DirectoryProperty

    @get:Input
    abstract val generatorOptions: ListProperty<String>

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val launcher: RegularFileProperty

    @get:Classpath
    abstract val generatorClasspath: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val sourcesDirectory: DirectoryProperty

    @get:OutputDirectory
    abstract val resourcesDirectory: DirectoryProperty

    fun cleanOutputs() {
        sourcesDirectory.get().asFile.deleteRecursively()
        resourcesDirectory.get().asFile.deleteRecursively()
        sourcesDirectory.get().asFile.mkdirs()
        resourcesDirectory.get().asFile.mkdirs()
    }

    init {
        group = "build"
        classpath(generatorClasspath)
        mainClass.set(launcher.map { it.asFile.absolutePath })
        argumentProviders.add(CommandLineArgumentProvider {
            listOf(schemaDirectory.get().asFile.absolutePath, sourcesDirectory.get().asFile.absolutePath,
                resourcesDirectory.get().asFile.absolutePath) + generatorOptions.get()
        })
    }
}
