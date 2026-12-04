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
package io.micronaut.graphql.tools.codegen

import spock.lang.IgnoreIf
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

/**
 * A fragment of the legacy client style whose interface conditions overlap (#1035). An object type that implements both interfaces is read
 * as one member only: the member of the first condition that names it, so the fields that the second condition selects are not in it. The
 * test pins that limit, and compares the member names with the legacy generator when it is on the class path.
 */
class LegacyOverlappingConditionsSpec extends Specification {

    @TempDir Path directory

    static final String SCHEMA = '''
        interface Node { id: ID! }
        interface Titled implements Node { id: ID! title: String }
        interface Dated implements Node { id: ID! issued: String }
        type Book implements Node & Titled & Dated { id: ID! title: String issued: String }
        type Query { node: Node }
    '''.stripIndent()

    static final String OPERATIONS = '''
        query Find { node { ...Details } }
        fragment Details on Node { id ... on Titled { title } ... on Dated { issued } }
    '''.stripIndent()

    def "an object type under two overlapping conditions is read as the first one, and its member has only the fields of that condition"() {
        given:
        def result = generate(directory.resolve('generator'))
        def details = result.files().find { it.path().endsWith('/Details.java') }.content()
        def titled = member(details, 'AsTitled')
        def dated = member(details, 'AsDated')
        def bookMappings = (details =~ /@JsonSubTypes\.Type\(value = Details\.(As\w+)\.class, name = "Book"\)/).collect { it[1] }

        expect:
        result.diagnostics().findAll { it.isError() }.isEmpty()
        details.contains('record AsTitled')
        details.contains('record AsDated')
        bookMappings == ['AsTitled']
        titled.contains('title')
        !titled.contains('issued')
        dated.contains('issued')
        !dated.contains('title')
    }

    @IgnoreIf({ !LegacyOracle.available() })
    def "the members are the members of the legacy generator"() {
        given:
        def root = Files.createDirectories(directory.resolve('legacy-oracle'))
        Files.writeString(root.resolve('schema.graphqls'), SCHEMA)
        def document = Files.writeString(root.resolve('ops.graphql'), OPERATIONS)
        def legacy = LegacyOracle.fragmentMembers(root.resolve('schema.graphqls'), root, [document])
        def details = generate(directory.resolve('generator')).files().find { it.path().endsWith('/Details.java') }.content()
        def ours = (details =~ /(?m)^    (?:public |static |final |sealed )*(?:record|interface) (As\w+)/).collect { it[1] }

        expect:
        legacy.Details.findAll { it.startsWith('As') } == ours
    }

    private static String member(String source, String name) {
        int start = source.indexOf('record ' + name)
        source.substring(start, source.indexOf('}', source.indexOf(')', start)))
    }

    private static GenerationResult generate(Path work) {
        Files.createDirectories(work)
        Files.writeString(work.resolve('schema.graphqls'), SCHEMA)
        Files.writeString(Files.createDirectories(work.resolve('ops')).resolve('case.graphql'), OPERATIONS)
        GraphQLCodeGenerator.builder().withOutputDirectory(work.resolve('unused'))
                .withOptions(Options.builder().mode(Mode.CLIENT).packageName('com.example').clientStyle(ClientStyle.APOLLO_LEGACY).build())
                .withSchemaDirectory(work).build().generate()
    }
}
