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
import io.micronaut.graphql.tools.codegen.golden.JavaInMemoryCompiler
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class JavaLangNameCollisionSpec extends Specification {

    @TempDir Path dir

    static final Options OPTIONS = Options.builder().packageName('com.example').build()
    static final Options BOOLEAN_OPTIONS = OPTIONS.toBuilder().typeNameSuffix('ean').build()
    static final Options LONG_OPTIONS = OPTIONS.toBuilder().typeMappings([Epoch: 'java.lang.Long']).build()
    static final Options BIG_INTEGER_OPTIONS = OPTIONS.toBuilder().typeMappings([Epoch: 'java.math.BigInteger']).build()

    def "a generated Integer is a warning and reflection shows the unchanged emitted type"() {
        given:
        def result = generate('''type Query { holder: Holder }
type Holder { count: Int }
type Integer { label: String! }
''', OPTIONS)
        def warnings = result.diagnostics().findAll { it.code() == Diagnostic.NAME_COLLISION }
        def warning = warnings ? warnings[0] : null

        expect:
        !result.hasErrors()
        result.files().any { it.path() == 'com/example/model/Holder.java' }
        warnings.size() == 1
        warning?.severity() == Diagnostic.Severity.WARNING
        warning?.optionName() == null
        warning?.origin() == null
        warning?.message()?.contains('com.example.model.Integer')
        warning?.message()?.contains('java.lang.Integer')
        new GoldenFiles().assertText('java-lang-name-collision', 'diagnostics.txt', warnings*.message().join('\n') + '\n')

        and:
        def holder = new JavaInMemoryCompiler().load(result.files()).loadClass('com.example.model.Holder')
        holder.recordComponents.find { it.name == 'count' }.type.name == 'com.example.model.Integer'
    }

    def "generated Double and Boolean types warn when a nullable builtin resolves to them"() {
        given:
        def doubleResult = generate('''type Query { holder: Holder }
type Holder { ratio: Float }
type Double { label: String! }
''', OPTIONS)
        def booleanResult = generate('''type Query { holder: Holder }
type Holder { active: Boolean }
type Bool { label: String! }
''', BOOLEAN_OPTIONS)

        expect:
        collisionMessage(doubleResult, 'com.example.model.Double', 'java.lang.Double')
        collisionMessage(booleanResult, 'com.example.model.Boolean', 'java.lang.Boolean')

        and:
        def doubleHolder = new JavaInMemoryCompiler().load(doubleResult.files()).loadClass('com.example.model.Holder')
        doubleHolder.recordComponents.find { it.name == 'ratio' }.type.name == 'com.example.model.Double'
        def booleanHolder = new JavaInMemoryCompiler().load(booleanResult.files()).loadClass('com.example.model.Holderean')
        booleanHolder.recordComponents.find { it.name == 'active' }.type.name == 'com.example.model.Boolean'
    }

    def "a mapped java.lang wrapper warns when a generated class has the same name"() {
        given:
        def result = generate('''scalar Epoch
type Query { holder: Holder }
type Holder { epoch: Epoch }
type Long { label: String! }
''', LONG_OPTIONS)

        expect:
        collisionMessage(result, 'com.example.model.Long', 'java.lang.Long')

        and:
        def holder = new JavaInMemoryCompiler().load(result.files()).loadClass('com.example.model.Holder')
        holder.recordComponents.find { it.name == 'epoch' }.type.name == 'com.example.model.Long'
    }

    def "a scalar codec java.lang reference is diagnosed when a generated type shadows it"() {
        given:
        Path schema = Files.writeString(dir.resolve('client-schema.graphqls'), '''scalar Epoch
type Query { epoch(request: Long!): Epoch! }
input Long { value: Int! }
''')
        Path operation = Files.writeString(dir.resolve('client-operation.graphql'), 'query ReadEpoch($request: Long!) { epoch(request: $request) }')
        def options = Options.builder().mode(Mode.CLIENT).packageName('com.example').typeMappings([Epoch: 'java.time.Instant'])
                .scalarWireForms([Epoch: 'EPOCH_MILLIS']).build()
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOperationFiles(operation).withOutputDirectory(dir.resolve('client-out'))
                .withOptions(options).build().generate()
        def codec = result.files().find { it.path() == 'com/example/model/EpochWire.java' }

        expect:
        !result.hasErrors()
        result.files().any { it.path() == 'com/example/model/Long.java' }
        codec?.content()?.contains('Instant.ofEpochMilli(Long.parseLong(')
        collisionMessage(result, 'com.example.model.Long', 'java.lang.Long')
    }

    def "a generated Character input beside a BigDecimal scalar codec does not warn"() {
        given:
        Path schema = Files.writeString(dir.resolve('client-schema.graphqls'), '''scalar Money
type Query { price(request: Character!): Money! }
input Character { value: Int! }
''')
        Path operation = Files.writeString(dir.resolve('client-operation.graphql'), 'query ReadPrice($request: Character!) { price(request: $request) }')
        def options = Options.builder().mode(Mode.CLIENT).packageName('com.example').typeMappings([Money: 'java.math.BigDecimal']).build()
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOperationFiles(operation).withOutputDirectory(dir.resolve('client-out'))
                .withOptions(options).build().generate()

        expect:
        !result.hasErrors()
        result.files().any { it.path() == 'com/example/model/Character.java' }
        result.files().any { it.content().contains('Character.digit(') }
        result.diagnostics().findAll { it.code() == Diagnostic.NAME_COLLISION }.empty
    }

    def "a java.lang subpackage mapping does not warn about a generated type"() {
        given:
        def result = generate('''scalar Handle
type Query { holder: Holder }
type Holder { handle: Handle }
type invoke { label: String! }
''', OPTIONS.toBuilder().typeMappings([Handle: 'java.lang.invoke.MethodHandle']).build())

        expect:
        !result.hasErrors()
        result.files().any { it.path() == 'com/example/model/invoke.java' }
        result.diagnostics().findAll { it.code() == Diagnostic.NAME_COLLISION }.empty
    }

    def "a configured resolver wrapper java.lang reference is diagnosed when a generated type shadows it"() {
        given:
        def result = generate('''type Query { label: String! }
type Class { value: String! }
''', OPTIONS.toBuilder().resolverPackage('com.example.model').resolverReturnType('java.lang.Class').build())
        def resolver = result.files().find { it.path() == 'com/example/model/LabelQueryResolver.java' }

        expect:
        !result.hasErrors()
        resolver?.content()?.contains('Class<String> label()')
        collisionMessage(result, 'com.example.model.Class', 'java.lang.Class')
    }

    def "a non-java.lang mapping and a reference in another package do not warn"() {
        given:
        def mapped = generate('''scalar Epoch
type Query { holder: Holder }
type Holder { epoch: Epoch }
type Long { label: String! }
''', BIG_INTEGER_OPTIONS)
        def resolverOnly = generate('''type Query { count: Int }
type Integer { label: String! }
''', OPTIONS)

        expect:
        mapped.diagnostics().findAll { it.code() == Diagnostic.NAME_COLLISION }.empty
        new JavaInMemoryCompiler().assertCompiles(mapped.files())
        resolverOnly.diagnostics().findAll { it.code() == Diagnostic.NAME_COLLISION }.empty

        and:
        def contract = new JavaInMemoryCompiler().load(resolverOnly.files()).loadClass('com.example.resolver.CountQueryResolver')
        contract.declaredMethods.find { it.name == 'count' }.returnType.name == 'java.lang.Integer'
    }

    private boolean collisionMessage(result, String generatedType, String platformType) {
        !result.hasErrors() && result.files().any { it.path() == generatedType.replace('.', '/') + '.java' } &&
                result.diagnostics().count { diagnostic ->
                    diagnostic.code() == Diagnostic.NAME_COLLISION && diagnostic.severity() == Diagnostic.Severity.WARNING &&
                            diagnostic.message().contains(generatedType) && diagnostic.message().contains(platformType)
                } == 1
    }

    private GenerationResult generate(String schema, Options options) {
        Path schemaFile = dir.resolve('schema.graphqls')
        Files.writeString(schemaFile, schema)
        GraphQLCodeGenerator.builder().withSchemaFiles(schemaFile).withOutputDirectory(dir.resolve('generated'))
                .withOptions(options).build().generate()
    }
}
