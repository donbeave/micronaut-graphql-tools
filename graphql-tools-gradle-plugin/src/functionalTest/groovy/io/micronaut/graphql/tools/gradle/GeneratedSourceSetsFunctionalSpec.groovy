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

import org.gradle.testkit.runner.TaskOutcome
import spock.lang.Unroll

import java.nio.file.Files
import java.util.stream.Collectors

/**
 * The generated sources reach the compilers of a Java, a Kotlin (KSP and kapt) and a Groovy project: the language compile task
 * alone runs the generation first, the sources of the project compile against the generated enum, records and sealed interfaces
 * of a real schema, Micronaut's processors introspect the generated records and interfaces, and {@code sourcesJar} carries the
 * generated files.
 */
class GeneratedSourceSetsFunctionalSpec extends LanguageProjectsFunctionalSpec {

    private static final List<String> GENERATED_FILES = [
            'example/model/Genre.java', 'example/model/Node.java', 'example/model/Book.java', 'example/model/Author.java',
            'example/model/SearchResult.java']

    private List<String> sourcesJarEntries() {
        def jar = Files.list(project.resolve('build/libs')).withCloseable { it.collect(Collectors.toList()) }
                .find { it.fileName.toString().endsWith('-sources.jar') }
        new java.util.zip.ZipFile(jar.toFile()).withCloseable { zip -> zip.entries().collect { it.name } }
    }

    @Unroll
    def "compileJava alone generates first, and Micronaut introspects the generated class on Gradle #gradle"() {
        given:
        javaProject()

        when:
        def result = build(gradle, 'compileJava')

        then:
        result.task(':generateGraphQL').outcome == TaskOutcome.SUCCESS
        result.task(':compileJava').outcome == TaskOutcome.SUCCESS
        ranBefore(result, ':generateGraphQL', ':compileJava')
        introspected()

        where:
        gradle << GRADLE_VERSIONS
    }

    @Unroll
    def "sourcesJar alone generates first and carries the generated files on Gradle #gradle"() {
        given:
        javaProject()

        when:
        def result = build(gradle, 'sourcesJar')

        then:
        result.task(':generateGraphQL').outcome == TaskOutcome.SUCCESS
        ranBefore(result, ':generateGraphQL', ':sourcesJar')
        sourcesJarEntries().containsAll(GENERATED_FILES)

        where:
        gradle << GRADLE_VERSIONS
    }

    def "kspKotlin alone generates first, and the build compiles the Kotlin source against the generated Java"() {
        given:
        kotlinProject('id("com.google.devtools.ksp") version "' + System.getProperty('plugin.ksp') + '"',
                platform('ksp') + '\nksp("io.micronaut:micronaut-inject-kotlin")')

        when:
        def first = build(CURRENT, 'kspKotlin')
        def second = build(CURRENT, 'build')

        then:
        ranBefore(first, ':generateGraphQL', ':kspKotlin')
        second.task(':compileKotlin').outcome == TaskOutcome.SUCCESS
        second.task(':compileJava').outcome == TaskOutcome.SUCCESS
        introspected()
    }

    def "kaptGenerateStubsKotlin alone generates first, and the build compiles the Kotlin source against the generated Java"() {
        given:
        kotlinProject('id("org.jetbrains.kotlin.kapt") version "' + System.getProperty('plugin.kotlin') + '"',
                platform('kapt') + '\nkapt("io.micronaut:micronaut-inject-java")')

        when:
        def first = build(CURRENT, 'kaptGenerateStubsKotlin')
        def second = build(CURRENT, 'build')

        then:
        ranBefore(first, ':generateGraphQL', ':kaptGenerateStubsKotlin')
        second.task(':compileKotlin').outcome == TaskOutcome.SUCCESS
        introspected()
    }

    @Unroll
    def "compileGroovy alone generates first, and the Groovy source compiles against the generated Java on Gradle #gradle"() {
        given:
        groovyProject()

        when:
        def result = build(gradle, 'compileGroovy')

        then:
        ranBefore(result, ':generateGraphQL', ':compileJava')
        result.task(':compileGroovy').outcome == TaskOutcome.SUCCESS
        introspected()

        where:
        gradle << GRADLE_VERSIONS
    }
}
