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

/** Checks that generation safety runs before a cached output is restored or a task output directory is deleted. */
class PathValidationTimingFunctionalSpec extends ClientProjectsFunctionalSpec {

    private static final String SENTINEL = 'class Hand { }\n'
    private static final String OTHER_SCHEMA = 'type Query { keep: String }\n'
    private static final String OTHER_OPERATIONS = 'query Keep { keep }\n'

    private String cacheBuild() {
        kotlinBuild('''
            codegen {
                packageName = "example"
                outputDirectory = providers.gradleProperty("targetOutput").map { layout.projectDirectory.dir(it) }
            }
        ''')
    }

    private String standardGroovyBuild(String codegen) {
        """
            plugins {
                id 'java'
                id 'io.micronaut.graphql.tools'
            }
            repositories {
                maven { url = uri('${repository()}') }
                mavenCentral()
            }
            graphqlTools {
                addRuntimeDependency = false
                $codegen
            }
        """.stripIndent()
    }

    private String customRootGroovyBuild(boolean addRootBeforePlugin, String outputDirectory = 'src/custom/java') {
        String pluginDeclaration = addRootBeforePlugin ? "id 'io.micronaut.graphql.tools' apply false" : "id 'io.micronaut.graphql.tools'"
        String applyPlugin = addRootBeforePlugin ? "apply plugin: 'io.micronaut.graphql.tools'" : ''
        """
            plugins {
                id 'java'
                $pluginDeclaration
            }
            sourceSets.main.java.srcDir 'src/custom/java'
            $applyPlugin
            repositories {
                maven { url = uri('${repository()}') }
                mavenCentral()
            }
            graphqlTools {
                addRuntimeDependency = false
                codegen {
                    packageName = 'example'
                    outputDirectory = layout.projectDirectory.dir('$outputDirectory')
                }
            }
        """.stripIndent()
    }

    private String siblingActualOverrideBuild(String outputProperty) {
        "import io.micronaut.graphql.tools.gradle.GenerateGraphQLTask\n\n" + kotlinBuild("""
            codegen {
                packageName = "example"
                outputDirectory = layout.buildDirectory.dir("declared/main/sources")
                resourcesDirectory = layout.buildDirectory.dir("declared/main/resources")
            }
            codegen("other") {
                enabled = false
                publishTypeMappings = false
                packageName = "example.other"
                outputDirectory = layout.buildDirectory.dir("declared/other/sources")
                resourcesDirectory = layout.buildDirectory.dir("declared/other/resources")
            }
        """.stripIndent()) + """
            tasks.named<GenerateGraphQLTask>("generateGraphQL") {
                outputDirectory.set(layout.buildDirectory.dir("actual/main-output"))
            }
            tasks.named<GenerateGraphQLTask>("generateOtherGraphQL") {
                ${outputProperty}.set(layout.buildDirectory.dir("actual/main-output/other"))
            }
        """.stripIndent()
    }

    private String disjointActualOverridesBuild() {
        "import io.micronaut.graphql.tools.gradle.GenerateGraphQLTask\n\n" + kotlinBuild("""
            codegen {
                packageName = "example"
                outputDirectory = layout.buildDirectory.dir("declared/main/sources")
                resourcesDirectory = layout.buildDirectory.dir("declared/main/resources")
            }
            codegen("other") {
                packageName = "example.other"
                outputDirectory = layout.buildDirectory.dir("declared/other/sources")
                resourcesDirectory = layout.buildDirectory.dir("declared/other/resources")
            }
        """.stripIndent()) + """
            tasks.named<GenerateGraphQLTask>("generateGraphQL") {
                outputDirectory.set(layout.buildDirectory.dir("actual/main/sources"))
                resourcesDirectory.set(layout.buildDirectory.dir("actual/main/resources"))
            }
            tasks.named<GenerateGraphQLTask>("generateOtherGraphQL") {
                outputDirectory.set(layout.buildDirectory.dir("actual/other/sources"))
                resourcesDirectory.set(layout.buildDirectory.dir("actual/other/resources"))
            }
        """.stripIndent()
    }

    private String contents(String path) {
        Files.readString(project.resolve(path))
    }

    def "a late protected output path fails before build-cache restoration and preserves the source file"() {
        given:
        settings()
        schema()
        write('build.gradle.kts', cacheBuild())

        when:
        def first = build(CURRENT, 'generateGraphQL', '-PtargetOutput=build/generated/first')
        def relocated = build(CURRENT, 'generateGraphQL', '-PtargetOutput=build/generated/relocated')

        then:
        first.task(':generateGraphQL').outcome == TaskOutcome.SUCCESS
        relocated.task(':generateGraphQL').outcome == TaskOutcome.FROM_CACHE

        when:
        write('src/main/java/Hand.java', SENTINEL)
        def guarded = buildAndFail(CURRENT, 'generateGraphQL', '-PtargetOutput=src/main/java')

        then:
        guarded.output.contains('src/main/java')
        guarded.output.contains('graphqlTools.codegen.outputDirectory')
        contents('src/main/java/Hand.java') == SENTINEL
    }

    @Unroll
    def "an output containing another spec's #inputKind directory fails before it is deleted"() {
        given:
        settings()
        schema()
        write("$schemaDirectory/schema.graphqls", OTHER_SCHEMA)
        write("$operationsDirectory/Keep.graphql", OTHER_OPERATIONS)
        write('build.gradle.kts', kotlinBuild("""
            codegen {
                packageName = "example"
                outputDirectory = layout.projectDirectory.dir("src/fixtures/other")
            }
            codegen("other") {
                mode = Mode.CLIENT
                packageName = "example.other"
                schemaDirs.from("$schemaDirectory")
                client { operations { dirs.from("$operationsDirectory") } }
            }
        """.stripIndent()))

        when:
        def guarded = buildAndFail(CURRENT, 'generateGraphQL')

        then:
        guarded.output.contains("the $inputKind directory of the spec 'other'")
        guarded.output.contains(protectedDirectory)
        guarded.output.contains('graphqlTools.codegen.outputDirectory')
        contents("$schemaDirectory/schema.graphqls") == OTHER_SCHEMA
        contents("$operationsDirectory/Keep.graphql") == OTHER_OPERATIONS

        where:
        inputKind  | schemaDirectory                 | operationsDirectory                   | protectedDirectory
        'schema'    | 'src/fixtures/other/schema' | 'src/outside/operations'        | 'src/fixtures/other/schema'
        'operation' | 'src/outside/schema'        | 'src/fixtures/other/operations' | 'src/fixtures/other/operations'
    }

    @Unroll
    def "a custom source root declared #setup remains protected when it is also generated output"() {
        given:
        settings()
        schema()
        write('build.gradle', standardGroovyBuild("codegen { packageName = 'example' }"))

        when:
        def ordinary = build(CURRENT, 'generateGraphQL')

        then:
        ordinary.task(':generateGraphQL').outcome == TaskOutcome.SUCCESS

        when:
        write('build.gradle', customRootGroovyBuild(beforePlugin))
        write('src/custom/java/Hand.java', SENTINEL)
        def help = build(CURRENT, 'help', CONFIGURATION_CACHE)

        then:
        help.task(':help').outcome == TaskOutcome.SUCCESS
        contents('src/custom/java/Hand.java') == SENTINEL

        when:
        def guarded = buildAndFail(CURRENT, 'generateGraphQL', CONFIGURATION_CACHE)
        def reused = buildAndFail(CURRENT, 'generateGraphQL', CONFIGURATION_CACHE)

        then:
        guarded.output.contains('the source root src/custom/java')
        guarded.output.contains('graphqlTools.codegen.outputDirectory')
        reused.output.contains('Reusing configuration cache')
        !cacheProblems(guarded)
        !cacheProblems(reused)
        contents('src/custom/java/Hand.java') == SENTINEL

        where:
        setup                                   | beforePlugin
        'before GraphQL plugin application'    | true
        'after GraphQL plugin application'     | false
    }

    def "an output nested under a custom source root fails before its files are deleted"() {
        given:
        settings()
        schema()
        write('build.gradle', customRootGroovyBuild(false, 'src/custom/java/generated'))
        write('src/custom/java/generated/Hand.java', SENTINEL)

        when:
        def guarded = buildAndFail(CURRENT, 'generateGraphQL')

        then:
        guarded.output.contains('overlaps the source root src/custom/java')
        guarded.output.contains('graphqlTools.codegen.outputDirectory')
        contents('src/custom/java/generated/Hand.java') == SENTINEL
    }

    @Unroll
    def "a generated output cannot contain another spec's actual task-level #actualKind output"() {
        given:
        settings()
        schema()
        write('build.gradle.kts', siblingActualOverrideBuild(taskProperty))
        write(sentinelPath, SENTINEL)
        def help = build(CURRENT, 'help', CONFIGURATION_CACHE)

        when:
        def guarded = buildAndFail(CURRENT, 'generateGraphQL', CONFIGURATION_CACHE)
        def reused = buildAndFail(CURRENT, 'generateGraphQL', CONFIGURATION_CACHE)

        then:
        help.task(':help').outcome == TaskOutcome.SUCCESS
        guarded.output.contains("overlaps the actual $actualKind output directory of the spec 'other'")
        guarded.output.contains('graphqlTools.codegen.outputDirectory')
        reused.output.contains('Reusing configuration cache')
        !cacheProblems(help)
        !cacheProblems(guarded)
        !cacheProblems(reused)
        contents(sentinelPath) == SENTINEL

        where:
        taskProperty        | actualKind | sentinelPath
        'outputDirectory'   | 'source'   | 'build/actual/main-output/other/Hand.java'
        'resourcesDirectory'| 'resource' | 'build/actual/main-output/other/keep.txt'
    }

    def "disjoint actual task output overrides remain valid"() {
        given:
        settings()
        schema()
        write('build.gradle.kts', disjointActualOverridesBuild())

        when:
        def generated = build(CURRENT, 'generateGraphQL')

        then:
        generated.task(':generateGraphQL').outcome == TaskOutcome.SUCCESS
        !snapshot('build/actual/main/sources').isEmpty()
    }
}
