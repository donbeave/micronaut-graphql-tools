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

import io.micronaut.graphql.tools.codegen.golden.GoldenFiles
import spock.lang.Specification

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

/**
 * The first letter of a generated top-level type name in the legacy client style (#1012): the legacy generator capitalises the SDL name of
 * a fragment, an operation, an input and an enum, and this generator writes the same simple names, and the same file names. The document
 * keeps the SDL spelling.
 */
class LegacyNameCaseSpec extends Specification {

    static final Path FIXTURE = Paths.get(LegacyNameCaseSpec.getResource('/schema/client-legacy-case').toURI())

    def "a lowercase SDL name of a fragment, an operation, an input and an enum is a capitalised class, and the source compiles"() {
        when:
        def result = generate()
        def names = names(result)

        then:
        result.diagnostics().findAll { it.isError() || it.severity() == Diagnostic.Severity.WARNING }.isEmpty()
        names == ['BookDetails', 'BookFilter', 'BookParts', 'Genre', 'MIxedEnum', 'MIxedFragment', 'MIxedInput', 'MIxedOperationQuery',
                  'SelectedBookQuery', 'WithMixedQuery'] as Set
        result.files().any { it.path() == 'com/example/model/fragment/BookDetails.java' }
        new GoldenFiles().assertMatches('client-legacy-case', result.files())
        ClientCompilation.plain(Files.createTempDirectory('legacy-case'), result.files()).success
    }

    def "the document keeps the SDL spelling of the fragment name"() {
        when:
        def text = generate().files().find { it.path().endsWith('SelectedBookQuery.java') }.content()

        then:
        text.contains('fragment bookDetails on Book')
        text.contains('...bookDetails')
        !text.contains('fragment BookDetails')
    }

    def "fragments that differ only in the first letter are a name collision that names both"() {
        given:
        Path work = Files.createTempDirectory('legacy-case-collision')
        Files.writeString(work.resolve('schema.graphqls'), 'type Query { book: Book } type Book { title: String! }')
        Files.writeString(work.resolve('ops.graphql'), 'fragment bookDetails on Book { title } fragment BookDetails on Book { title } query Q { book { ...bookDetails ...BookDetails } }')

        when:
        def result = GraphQLCodeGenerator.builder().withOutputDirectory(Paths.get('build/unused')).withOptions(options())
                .withSchemaDirectory(work).build().generate()
        def errors = result.diagnostics().findAll { it.code() == Diagnostic.NAME_COLLISION }

        then:
        errors.size() == 1
        errors[0].message().contains("fragment 'bookDetails'")
        errors[0].message().contains("fragment 'BookDetails'")
    }

    private static Options options() {
        Options.builder().mode(Mode.CLIENT).packageName('com.example').clientStyle(ClientStyle.APOLLO_LEGACY).clientPackageLayout(ClientPackageLayout.SPLIT).build()
    }

    private static def generate() {
        GraphQLCodeGenerator.builder().withOutputDirectory(Paths.get('build/unused')).withOptions(options())
                .withSchemaDirectory(FIXTURE).withOperationDirectory(FIXTURE.resolve('ops')).build().generate()
    }

    private static Set<String> names(def result) {
        result.files().findAll { it.path().endsWith('.java') && !it.path().endsWith('package-info.java') && it.path() != 'com/example/Client.java' }
                .collect { it.path().substring(it.path().lastIndexOf('/') + 1) - '.java' } as Set
    }
}
