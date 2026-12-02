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

import spock.lang.Unroll

/**
 * The compile-time wiring is not part of the cache key of a compile task, and it reads the schema directories and the processor
 * dependency when the compiler runs, not while the project is configured.
 */
class RelocatableWiringFunctionalSpec extends PluginFunctionalSpec {

    private static final String PROCESSOR = 'io.micronaut.graphql.tools:micronaut-graphql-tools-processor:0'

    private static String inputsOf(String... tasks) {
        tasks.collect { name -> """
                    tasks.getByName("$name").inputs.properties.forEach { (key, value) -> println("INPUT[$name] " + key + "=" + value) }""" }.join()
    }

    private static String kotlinPlugins(String extra) {
        """
            plugins {
                id("org.jetbrains.kotlin.jvm") version "${System.getProperty('plugin.kotlin')}"
                $extra
                id("io.micronaut.graphql.tools")
            }
            repositories { mavenCentral() }
            graphqlTools { addRuntimeDependency = false }
        """
    }

    @Unroll
    def "compileGroovy holds no absolute path in its inputs but the processor still gets the directories on Gradle #gradle"() {
        given:
        settings()
        schema()
        write('build.gradle.kts', kotlinBuild('codegen { packageName = "example" }', 'groovy') + """
            dependencies { compileOnly("$PROCESSOR") }
            tasks.register("report") {
                doLast {
                    println("ARGS=" + (tasks.getByName("compileGroovy") as GroovyCompile).options.forkOptions.allJvmArgs)
                    ${inputsOf('compileGroovy')}
                }
            }
        """.stripIndent())

        when:
        def output = build(gradle, 'report').output

        then:
        output.contains("-Dmicronaut.graphql.tools.processor.schema.dirs=${project.toRealPath()}/src/main/resources/graphql")
        output.contains('INPUT[compileGroovy]')
        !output.readLines().findAll { it.startsWith('INPUT[') }.any { it.contains(project.toRealPath().toString()) || it.contains(project.toString()) }

        where:
        gradle << GRADLE_VERSIONS
    }

    def "KSP holds no absolute path in its inputs"() {
        given:
        settings()
        schema()
        write('build.gradle.kts', kotlinPlugins('id("com.google.devtools.ksp") version "' + System.getProperty('plugin.ksp') + '"') + """
            dependencies { ksp("$PROCESSOR") }
            tasks.register("report") {
                doLast {
                    println("PROVIDERS=" + (project.extensions.getByName("ksp") as com.google.devtools.ksp.gradle.KspExtension).arguments)
                    ${inputsOf('kspKotlin')}
                }
            }
        """.stripIndent())

        when:
        def output = build(CURRENT, 'report').output

        then:
        output.contains('INPUT[kspKotlin]')
        !output.readLines().findAll { it.startsWith('INPUT[') }.any { it.contains(project.toRealPath().toString()) || it.contains(project.toString()) }
    }

    def "kapt holds no absolute path in the inputs of its tasks"() {
        given:
        settings()
        schema()
        write('build.gradle.kts', kotlinPlugins('id("org.jetbrains.kotlin.kapt") version "' + System.getProperty('plugin.kotlin') + '"') + """
            dependencies { kapt("$PROCESSOR") }
            tasks.register("report") {
                doLast {
                    ${inputsOf('kaptKotlin', 'kaptGenerateStubsKotlin')}
                }
            }
        """.stripIndent())

        when:
        def output = build(CURRENT, 'report').output

        then:
        output.contains('INPUT[kaptKotlin]')
        !output.readLines().findAll { it.startsWith('INPUT[') }.any { it.contains(project.toRealPath().toString()) || it.contains(project.toString()) }
    }

    @Unroll
    def "schemaDirs set in afterEvaluate and in a script applied after the plugin reach javac and Groovy on Gradle #gradle"() {
        given:
        settings()
        schema(SCHEMA, 'late/schema.graphqls')
        write('later.gradle.kts', 'the<io.micronaut.graphql.tools.gradle.GraphQLToolsExtension>().schemaDirs.from("later")\n')
        write('build.gradle.kts', kotlinBuild('codegen { packageName = "example" }', 'groovy') + """
            apply(from = "later.gradle.kts")
            afterEvaluate { graphqlTools.schemaDirs.from("late") }
            dependencies {
                annotationProcessor("$PROCESSOR")
                compileOnly("$PROCESSOR")
            }
            tasks.register("report") {
                doLast {
                    (tasks.getByName("compileJava") as JavaCompile).options.compilerArgumentProviders.forEach { println("JAVAC=" + it.asArguments().toList()) }
                    println("GROOVY=" + (tasks.getByName("compileGroovy") as GroovyCompile).options.forkOptions.allJvmArgs)
                }
            }
        """.stripIndent())

        when:
        def output = build(gradle, 'report').output
        def root = project.toRealPath()

        then:
        ['JAVAC', 'GROOVY'].every { key ->
            def line = output.readLines().find { it.startsWith(key + '=') }
            line.contains("schema.dirs=${root}/later${File.pathSeparator}${root}/late") && !line.contains('src/main/resources/graphql')
        }

        where:
        gradle << GRADLE_VERSIONS
    }

    @Unroll
    def "a processor dependency that another plugin adds in afterEvaluate still gets the directories on Gradle #gradle"() {
        given:
        settings()
        schema()
        write('build.gradle.kts', kotlinBuild('codegen { packageName = "example" }', 'groovy') + """
            afterEvaluate {
                dependencies.add("annotationProcessor", "$PROCESSOR")
                dependencies.add("compileOnly", "$PROCESSOR")
            }
            tasks.register("report") {
                doLast {
                    (tasks.getByName("compileJava") as JavaCompile).options.compilerArgumentProviders.forEach { println("JAVAC=" + it.asArguments().toList()) }
                    println("GROOVY=" + (tasks.getByName("compileGroovy") as GroovyCompile).options.forkOptions.allJvmArgs)
                }
            }
        """.stripIndent())

        when:
        def output = build(gradle, 'report').output

        then:
        ['JAVAC', 'GROOVY'].every { key ->
            output.readLines().find { it.startsWith(key + '=') }.contains("schema.dirs=${project.toRealPath()}/src/main/resources/graphql")
        }

        where:
        gradle << GRADLE_VERSIONS
    }
}
