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

import org.gradle.testkit.runner.BuildResult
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
class GeneratedSourceSetsFunctionalSpec extends PluginFunctionalSpec {

    private static final String PLATFORM = System.getProperty('plugin.micronaut-platform')
    private static final String MODEL_SCHEMA = '''type Query {
  book(id: ID!): Book
  search(text: String!): [SearchResult!]!
}

interface Node {
  id: ID!
}

type Book implements Node {
  id: ID!
  title: String!
  genre: Genre
}

type Author implements Node {
  id: ID!
  name: String!
}

union SearchResult = Book | Author

enum Genre {
  FANTASY
}
'''
    private static final List<String> GENERATED_FILES = [
            'example/model/Genre.java', 'example/model/Node.java', 'example/model/Book.java', 'example/model/Author.java',
            'example/model/SearchResult.java']
    private static final List<String> INTROSPECTIONS = ['$Book$Introspection.class', '$Author$Introspection.class', '$Node$Introspection.class']
    private static final String SOURCES_JAR = 'java { withSourcesJar() }\n'

    private String platform(String configuration) {
        "$configuration(platform(\"io.micronaut.platform:micronaut-platform:$PLATFORM\"))"
    }

    private void javaProject() {
        settings()
        schema(MODEL_SCHEMA)
        write('build.gradle.kts', kotlinBuild() + SOURCES_JAR + """
            dependencies {
                ${platform('implementation')}
                ${platform('annotationProcessor')}
                implementation("io.micronaut:micronaut-inject")
                annotationProcessor("io.micronaut:micronaut-inject-java")
            }
        """.stripIndent())
        write('src/main/java/example/App.java', '''package example;

import example.model.Author;
import example.model.Book;
import example.model.Genre;
import example.model.Node;
import example.model.SearchResult;

public class App {
    public static SearchResult first() {
        return new Book("1", "Title", Genre.FANTASY);
    }

    public static Node author() {
        return new Author("2", "Name");
    }

    public static String describe(SearchResult result) {
        if (result instanceof Book book) {
            return book.title();
        }
        return ((Author) result).name();
    }
}
''')
    }

    private void kotlinProject(String processorPlugin, String processorDependencies) {
        settings()
        schema(MODEL_SCHEMA)
        write('build.gradle.kts', """
            plugins {
                id("org.jetbrains.kotlin.jvm") version "${System.getProperty('plugin.kotlin')}"
                $processorPlugin
                id("io.micronaut.graphql.tools")
            }
            repositories {
                maven { url = uri("${repository()}") }
                mavenCentral()
            }
            graphqlTools {
                addRuntimeDependency = false
                codegen { packageName = "example" }
            }
            java {
                sourceCompatibility = JavaVersion.VERSION_21
                targetCompatibility = JavaVersion.VERSION_21
            }
            kotlin {
                compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21) }
            }
            dependencies {
                ${platform('implementation')}
                implementation("io.micronaut:micronaut-inject")
                $processorDependencies
            }
        """.stripIndent() + SOURCES_JAR)
        write('src/main/kotlin/example/App.kt', '''package example

import example.model.Author
import example.model.Book
import example.model.Genre
import example.model.Node
import example.model.SearchResult

object App {
    fun first(): SearchResult = Book("1", "Title", Genre.FANTASY)

    fun author(): Node = Author("2", "Name")

    fun describe(result: SearchResult): String = when (result) {
        is Book -> result.title
        is Author -> result.name
    }
}
''')
    }

    private void groovyProject() {
        settings()
        schema(MODEL_SCHEMA)
        write('build.gradle.kts', kotlinBuild('codegen { packageName = "example" }', 'groovy') + SOURCES_JAR + """
            dependencies {
                ${platform('implementation')}
                ${platform('annotationProcessor')}
                ${platform('compileOnly')}
                implementation("io.micronaut:micronaut-inject")
                implementation("org.apache.groovy:groovy:${System.getProperty('plugin.groovy')}")
                annotationProcessor("io.micronaut:micronaut-inject-java")
                compileOnly("io.micronaut:micronaut-inject-groovy")
            }
        """.stripIndent())
        write('src/main/groovy/example/App.groovy', '''package example

import example.model.Author
import example.model.Book
import example.model.Genre
import example.model.Node
import example.model.SearchResult

class App {
    static SearchResult first() { new Book('1', 'Title', Genre.FANTASY) }

    static Node author() { new Author('2', 'Name') }

    static String describe(SearchResult result) { result instanceof Book ? result.title() : ((Author) result).name() }
}
''')
    }

    private boolean introspected() {
        def names = Files.walk(project.resolve('build')).withCloseable { paths ->
            paths.map { it.fileName.toString() }.collect(Collectors.toSet())
        }
        names.containsAll(INTROSPECTIONS)
    }

    private static boolean ranBefore(BuildResult result, String first, String second) {
        def paths = result.tasks*.path
        paths.contains(first) && paths.contains(second) && paths.indexOf(first) < paths.indexOf(second)
    }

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
