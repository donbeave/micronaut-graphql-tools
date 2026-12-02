/*
 * Copyright 2021-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.graphql.tools.gradle

import io.micronaut.graphql.tools.codegen.Options
import io.micronaut.graphql.tools.gradle.options.Language
import io.micronaut.graphql.tools.gradle.options.Mode
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.testfixtures.ProjectBuilder
import spock.lang.Specification

class GraphQLToolsPluginSpec extends Specification {

    def "the generator is declared at the version of the plugin"() {
        given:
        def project = ProjectBuilder.builder().build()

        when:
        project.pluginManager.apply('io.micronaut.graphql.tools')

        then:
        !GraphQLToolsExtension.methods*.name.contains('getVersion')
        project.configurations.graphqlToolsCodegen.dependencies.collect { "${it.group}:${it.name}:${it.version}" } ==
                ["io.micronaut.graphql.tools:micronaut-graphql-tools-codegen:${System.getProperty('plugin.version')}"]
    }

    def "the generator configurations are a bucket and a resolvable classpath"() {
        given:
        def project = ProjectBuilder.builder().build()

        when:
        project.pluginManager.apply('io.micronaut.graphql.tools')

        then:
        !project.configurations.graphqlToolsCodegen.canBeResolved
        project.configurations.graphqlToolsCodegenClasspath.canBeResolved
        project.configurations.graphqlToolsCodegenClasspath.extendsFrom == [project.configurations.graphqlToolsCodegen] as Set
    }

    def "codegen configures the main spec and a name creates another spec with its own task"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('io.micronaut.graphql.tools')
        def extension = project.extensions.getByType(GraphQLToolsExtension)

        when:
        extension.codegen { it.packageName.set('example') }
        extension.codegen('client') { it.mode.set(Mode.CLIENT) }

        then:
        extension.codegenSpecs.names == ['main', 'client'] as SortedSet
        extension.codegenSpecs.getByName('main').packageName.get() == 'example'
        project.tasks.findByName('generateGraphQL') instanceof GenerateGraphQLTask
        project.tasks.findByName('generateClientGraphQL') instanceof GenerateGraphQLTask
        project.tasks.getByName('generateClientGraphQL').outputDirectory.get().asFile.path.endsWith('generated/sources/graphqlTools/client')
    }

    def "the container of specs is empty until a build configures one, and codegen of main creates the spec main"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('java')
        project.pluginManager.apply('io.micronaut.graphql.tools')
        def extension = project.extensions.getByType(GraphQLToolsExtension)

        expect:
        extension.codegenSpecs.isEmpty()
        project.tasks.findByName('generateGraphQL') == null
        project.configurations.implementation.dependencies.isEmpty()

        when:
        extension.codegen('main') { it.packageName.set('example') }

        then:
        extension.codegenSpecs.names == ['main'] as SortedSet
        project.tasks.findByName('generateGraphQL') instanceof GenerateGraphQLTask
    }

    def "the language is Java, also when the Groovy plugin is applied"() {
        given:
        def java = ProjectBuilder.builder().build()
        def groovy = ProjectBuilder.builder().build()

        when:
        java.pluginManager.apply('io.micronaut.graphql.tools')
        groovy.pluginManager.apply('groovy')
        groovy.pluginManager.apply('io.micronaut.graphql.tools')
        java.extensions.getByType(GraphQLToolsExtension).codegen('main') { }
        groovy.extensions.getByType(GraphQLToolsExtension).codegen('main') { }

        then:
        java.extensions.getByType(GraphQLToolsExtension).codegenSpecs.getByName('main').language.get() == Language.JAVA
        groovy.extensions.getByType(GraphQLToolsExtension).codegenSpecs.getByName('main').language.get() == Language.JAVA
    }

    def "the language the plugin sets on a spec is the default of Options"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('io.micronaut.graphql.tools')
        project.extensions.getByType(GraphQLToolsExtension).codegen('main') { }

        expect:
        project.extensions.getByType(GraphQLToolsExtension).codegenSpecs.getByName('main').language.get().name() ==
                Options.builder().build().language().name()
    }

    def "a client spec generates Java even when the Groovy plugin is applied"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('groovy')
        project.pluginManager.apply('io.micronaut.graphql.tools')
        def extension = project.extensions.getByType(GraphQLToolsExtension)

        when:
        extension.codegen('client') { it.mode.set(Mode.CLIENT) }

        then:
        extension.codegenSpecs.getByName('client').language.get() == Language.JAVA
    }

    def "the operation directories are an input of a client task only, and are empty by default, which reads the schema directories"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('io.micronaut.graphql.tools')
        def extension = project.extensions.getByType(GraphQLToolsExtension)
        def operations = project.file('operations')

        when:
        extension.codegen('server') { it.schemaDirs.from(project.file('sdl')) }
        extension.codegen('shared') { it.mode.set(Mode.CLIENT); it.schemaDirs.from(project.file('sdl')) }
        extension.codegen('split') {
            it.mode.set(Mode.CLIENT)
            it.schemaDirs.from(project.file('sdl'))
            it.client.operations.dirs.from(operations, project.file('../shared-operations'))
        }

        then:
        project.tasks.getByName('generateServerGraphQL').operationDirectories.files.empty
        project.tasks.getByName('generateSharedGraphQL').operationDirectories.files.empty
        project.tasks.getByName('generateSplitGraphQL').operationDirectories.files ==
                [operations, project.file('../shared-operations')] as Set
    }

    def "a disabled spec adds no source directory, no resource and no dependency, and skips its task"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('java')
        project.pluginManager.apply('io.micronaut.graphql.tools')
        def extension = project.extensions.getByType(GraphQLToolsExtension)

        when:
        extension.codegen { it.enabled.set(false) }
        extension.codegen('client') { it.mode.set(Mode.CLIENT); it.packageName.set('example') }
        def java = project.extensions.getByType(JavaPluginExtension).sourceSets.getByName('main')
        project.evaluate()

        then:
        !java.java.srcDirs.contains(project.file('build/generated/sources/graphqlTools/main'))
        java.java.srcDirs.contains(project.file('build/generated/sources/graphqlTools/client'))
        !java.resources.srcDirs.contains(project.file('build/generated/resources/graphqlTools/main'))
        project.configurations.implementation.dependencies*.name == ['micronaut-graphql-tools-client']
        !project.tasks.getByName('generateGraphQL').onlyIf.isSatisfiedBy(project.tasks.getByName('generateGraphQL'))
        project.tasks.getByName('generateClientGraphQL').onlyIf.isSatisfiedBy(project.tasks.getByName('generateClientGraphQL'))
    }

    def "two enabled specs that publish the type mappings fail with their names, and publishTypeMappings off resolves it"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('java')
        project.pluginManager.apply('io.micronaut.graphql.tools')
        def extension = project.extensions.getByType(GraphQLToolsExtension)
        extension.codegen { it.packageName.set('example') }
        extension.codegen('second') { it.packageName.set('example.second') }
        def resources = project.extensions.getByType(JavaPluginExtension).sourceSets.getByName('main').resources

        when:
        resources.srcDirs

        then:
        def e = thrown(Exception)
        messagesOf(e).any { it.contains("[second] and 'main' all publish a type mappings file") || it.contains("[main] and 'second' all publish") }

        when:
        extension.codegen('second') { it.publishTypeMappings.set(false) }

        then:
        resources.srcDirs.contains(project.file('build/generated/resources/graphqlTools/main'))
        !resources.srcDirs.contains(project.file('build/generated/resources/graphqlTools/second'))
    }

    def "index-only resources from multiple specs are namespaced and do not filter project resources"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('java')
        project.pluginManager.apply('io.micronaut.graphql.tools')
        def extension = project.extensions.getByType(GraphQLToolsExtension)
        extension.codegen('first') {
            it.packageName.set('example.first')
            it.publishTypeMappings.set(false)
            it.generateBindingIndex.set(true)
        }
        extension.codegen('second') {
            it.packageName.set('example.second')
            it.publishTypeMappings.set(false)
            it.generateBindingIndex.set(true)
        }
        def ordinary = project.file('src/main/resources/ordinary.txt')
        ordinary.parentFile.mkdirs()
        ordinary.text = 'ordinary project resource'
        def firstResources = project.file('build/generated/resources/graphqlTools/first')
        def secondResources = project.file('build/generated/resources/graphqlTools/second')
        def firstManifest = new File(firstResources,
                'META-INF/micronaut-graphql-tools/binding-index/example/first/resolver/binding-index.expected')
        def secondManifest = new File(secondResources,
                'META-INF/micronaut-graphql-tools/binding-index/example/second/resolver/binding-index.expected')
        [firstManifest, secondManifest].each { file ->
            file.parentFile.mkdirs()
            file.text = '# graphql-binding-index-candidates 1\n'
        }
        [firstResources, secondResources].each { resources ->
            def mappings = new File(resources, 'META-INF/micronaut-graphql-tools/type-mappings.properties')
            mappings.parentFile.mkdirs()
            mappings.text = 'type=example.Type\n'
        }
        def resources = project.extensions.getByType(JavaPluginExtension).sourceSets.getByName('main').resources

        when:
        project.evaluate()
        def published = resources.files
        def processResources = project.tasks.getByName('processResources')
        def generated = processResources.taskDependencies.getDependencies(processResources)

        then:
        published.contains(ordinary)
        published.contains(firstManifest)
        published.contains(secondManifest)
        !published.any { it.name == 'type-mappings.properties' }
        generated.contains(project.tasks.getByName('generateFirstGraphQL'))
        generated.contains(project.tasks.getByName('generateSecondGraphQL'))
    }

    private static List<String> messagesOf(Throwable throwable) {
        def messages = []
        for (Throwable t = throwable; t != null; t = t.cause) {
            messages << String.valueOf(t.message)
        }
        messages
    }

    def "the Java source set has the output directory, and the compile and sources tasks depend on the generation without mustRunAfter"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('java')
        project.pluginManager.apply('io.micronaut.graphql.tools')
        project.java.withSourcesJar()
        project.extensions.getByType(GraphQLToolsExtension).codegen('main') { }
        project.evaluate()
        def generate = project.tasks.getByName('generateGraphQL')

        expect:
        project.sourceSets.main.java.srcDirs.contains(generate.outputDirectory.get().asFile)
        ['compileJava', 'sourcesJar'].every { project.tasks.getByName(it).taskDependencies.getDependencies(null).contains(generate) }
        generate.mustRunAfter.getDependencies(generate).isEmpty()
        project.tasks.every { it.mustRunAfter.getDependencies(it).every { dependency -> dependency != generate } }
    }

    def "the Groovy compile task depends on the generation, and an explicit Groovy language wires the Groovy source set"() {
        given:
        def project = ProjectBuilder.builder().build()
        project.pluginManager.apply('groovy')
        project.pluginManager.apply('io.micronaut.graphql.tools')
        project.extensions.getByType(GraphQLToolsExtension).codegen { it.language.set(Language.GROOVY) }
        project.evaluate()
        def generate = project.tasks.getByName('generateGraphQL')

        expect:
        project.sourceSets.main.groovy.srcDirs.contains(generate.outputDirectory.get().asFile)
        !project.sourceSets.main.java.srcDirs.contains(generate.outputDirectory.get().asFile)
        project.tasks.getByName('compileGroovy').taskDependencies.getDependencies(null).contains(generate)
    }
}
