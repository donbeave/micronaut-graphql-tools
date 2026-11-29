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
package io.micronaut.graphql.tools.codegen.schema

import io.micronaut.graphql.tools.codegen.DeprecatedRequiredInputs
import io.micronaut.graphql.tools.codegen.Diagnostic
import io.micronaut.graphql.tools.codegen.DuplicateOperations
import io.micronaut.graphql.tools.codegen.DuplicateTypes
import io.micronaut.graphql.tools.codegen.Mode
import io.micronaut.graphql.tools.codegen.Options
import spock.lang.Specification

/**
 * The opt-in tolerance of duplicate types, duplicate operations and deprecated required inputs: the default is an error, the relaxed
 * value passes the identical case, and a case that differs still fails naming both files.
 */
class ToleranceSpec extends Specification {

    static final String QUERY = 'type Query { user: User! }'
    static final String USER = 'type User { id: ID! }'

    static Options.Builder client() {
        Options.builder().mode(Mode.CLIENT).packageName('com.example')
    }

    private static IrResult schemas(Options options, SchemaSource... schemas) {
        IrBuilder.fromSources(schemas.toList(), options, [], OperationInput.sources([new SchemaSource('ops.graphql', 'query A { user { id } }')]))
    }

    private static IrResult operations(Options options, SchemaSource... documents) {
        IrBuilder.fromSources([new SchemaSource('schema.graphqls', QUERY + USER)], options, [],
                OperationInput.sources(documents.toList()))
    }

    def "a type that is defined twice is an error by default, and identical definitions merge with MERGE in both modes"() {
        given:
        def first = new SchemaSource('a.graphqls', QUERY + USER)
        def second = new SchemaSource('b.graphqls', USER)
        def merge = { Options.Builder b -> b.duplicateTypes(DuplicateTypes.MERGE).build() }

        expect:
        schemas(client().build(), first, second).diagnostics()*.code() == [Diagnostic.DUPLICATE_DEFINITION]
        schemas(client().build(), first, second).diagnostics()[0].message().contains('a.graphqls')
        schemas(client().build(), first, second).diagnostics()[0].message().contains('b.graphqls')
        schemas(merge(client()), first, second).diagnostics().empty
        schemas(merge(client()), first, second).ir() == schemas(client().build(), first).ir()
        IrBuilder.fromSources([first, second], merge(Options.builder().packageName('com.example')), [], OperationInput.none())
                .diagnostics().empty
        IrBuilder.fromSources([first, second], Options.builder().packageName('com.example').build(), [], OperationInput.none())
                .diagnostics()*.code() == [Diagnostic.DUPLICATE_DEFINITION]
    }

    def "a type whose definitions differ still fails with MERGE, naming both files"() {
        when:
        def result = schemas(client().duplicateTypes(DuplicateTypes.MERGE).build(),
                new SchemaSource('a.graphqls', QUERY + USER), new SchemaSource('b.graphqls', 'type User { id: ID! name: String }'))

        then:
        result.diagnostics()*.code() == [Diagnostic.DUPLICATE_DEFINITION]
        result.diagnostics()[0].message().contains('a.graphqls')
        result.diagnostics()[0].message().contains('b.graphqls')
    }

    def "an operation that is defined twice is an error by default, and identical documents deduplicate with DEDUPLICATE"() {
        given:
        def first = new SchemaSource('a.graphql', 'query A { user { ...F } } fragment F on User { id }')
        def second = new SchemaSource('b.graphql', 'query A  {  user { ...F } }\n fragment F on User { id }')
        def relaxed = client().duplicateOperations(DuplicateOperations.DEDUPLICATE).build()

        expect:
        operations(client().build(), first, second).diagnostics()*.code() == [Diagnostic.DUPLICATE_OPERATION, Diagnostic.DUPLICATE_FRAGMENT]
        operations(relaxed, first, second).diagnostics().empty
        operations(relaxed, first, second).ir() == operations(relaxed, first).ir()
        operations(relaxed, second, first).ir() == operations(relaxed, first).ir()
    }

    def "an operation whose documents differ still fails with DEDUPLICATE, naming both files"() {
        when:
        def result = operations(client().duplicateOperations(DuplicateOperations.DEDUPLICATE).build(),
                new SchemaSource('a.graphql', 'query A { user { id } }'), new SchemaSource('b.graphql', 'query A { user { __typename } }'))

        then:
        result.diagnostics()*.code() == [Diagnostic.DUPLICATE_OPERATION]
        result.diagnostics()[0].message().contains('a.graphql')
        result.diagnostics()[0].message().contains('b.graphql')
    }

    def "a deprecated required input is an error by default, and ALLOW passes it with a warning that names it"() {
        given:
        def schema = new SchemaSource('schema.graphqls', QUERY + USER + '''
            input Filter { old: String! @deprecated(reason: "use name")  name: String }
            extend type Query { users(filter: Filter, tag: String! @deprecated): [User!]! }''')
        def ops = OperationInput.sources([new SchemaSource('ops.graphql', 'query A { user { id } }')])
        def strict = IrBuilder.fromSources([schema], client().build(), [], ops)
        def relaxed = IrBuilder.fromSources([schema], client().deprecatedRequiredInputs(DeprecatedRequiredInputs.ALLOW).build(), [], ops)

        expect:
        strict.hasErrors()
        strict.diagnostics()*.code() == [Diagnostic.DEPRECATED_REQUIRED_INPUT, Diagnostic.DEPRECATED_REQUIRED_INPUT]
        strict.diagnostics().every { it.isError() }
        strict.diagnostics()*.message().any { it.contains("'Filter.old'") && it.contains('schema.graphqls') }
        !relaxed.hasErrors()
        relaxed.diagnostics()*.code() == [Diagnostic.DEPRECATED_REQUIRED_INPUT, Diagnostic.DEPRECATED_REQUIRED_INPUT]
        relaxed.diagnostics()*.message().any { it.contains("'Filter.old'") && it.contains('schema.graphqls') }
        relaxed.diagnostics()*.message().any { it.contains("'users.tag'") }
    }

    def "the relaxed options are errors in server mode, and a relaxed run of valid sources is the default run"() {
        expect:
        Options.builder().packageName('com.example').duplicateOperations(DuplicateOperations.DEDUPLICATE).build().validate()
                *.code() == [Diagnostic.INVALID_OPTION_COMBINATION]
        Options.builder().packageName('com.example').deprecatedRequiredInputs(DeprecatedRequiredInputs.ALLOW).build().validate()
                *.code() == [Diagnostic.INVALID_OPTION_COMBINATION]
        def schema = new SchemaSource('schema.graphqls', QUERY + USER)
        schemas(client().build(), schema).ir() == schemas(client().duplicateTypes(DuplicateTypes.MERGE)
                .deprecatedRequiredInputs(DeprecatedRequiredInputs.ALLOW).duplicateOperations(DuplicateOperations.DEDUPLICATE).build(), schema).ir()
    }
}
