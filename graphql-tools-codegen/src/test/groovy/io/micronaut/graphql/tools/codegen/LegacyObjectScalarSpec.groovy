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

import io.micronaut.serde.ObjectMapper
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class LegacyObjectScalarSpec extends Specification {

    @TempDir Path dir

    def "Apollo legacy can override YearMonth with Object and retain a raw JSON string"() {
        given:
        def schema = Files.writeString(dir.resolve('books.graphqls'), '''
            scalar YearMonth
            type Book { title: String!, published: YearMonth! }
            type Query { books: [Book!]! }
        ''')
        def operation = Files.writeString(dir.resolve('Books.graphql'), '''
            query Books { books { title published } }
        ''')
        def defaults = generate(schema, operation, [:], 'default')
        def defaultData = defaults.files().find { it.path().endsWith('BooksQuery.java') }.content()
        def defaultWire = defaults.files().find { it.path().endsWith('YearMonthWire.java') }.content()

        when:
        def result = generate(schema, operation, [YearMonth: 'java.lang.Object'], 'object')
        def data = result.files().find { it.path().endsWith('BooksQuery.java') }.content()
        def compiled = ClientCompilation.plain(dir.resolve('compiled'), result.files())

        then:
        defaults.diagnostics().empty
        defaultData.contains('YearMonth published')
        defaultWire.contains('YearMonth.parse')
        result.diagnostics().empty
        data.contains('Object published')
        result.files().every { !it.path().endsWith('YearMonthWire.java') }
        compiled.success
        ObjectMapper.getDefault().readValue('"2026-12"', Object) == '2026-12'
    }

    private GenerationResult generate(Path schema, Path operation, Map<String, String> mappings, String output) {
        GraphQLCodeGenerator.builder().withOutputDirectory(dir.resolve(output)).withSchemaFiles(schema).withOperationFiles(operation)
                .withOptions(Options.builder().mode(Mode.CLIENT).clientStyle(ClientStyle.APOLLO_LEGACY).packageName('example.books')
                        .typeMappings(mappings).build())
                .build().generate()
    }
}
