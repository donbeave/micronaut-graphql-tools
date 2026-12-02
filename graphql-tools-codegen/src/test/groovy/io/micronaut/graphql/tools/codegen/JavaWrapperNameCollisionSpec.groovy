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

import io.micronaut.graphql.tools.codegen.golden.GroovyInMemoryCompiler
import io.micronaut.graphql.tools.codegen.golden.JavaInMemoryCompiler
import io.micronaut.graphql.tools.codegen.golden.KotlinInMemoryCompiler
import io.micronaut.graphql.tools.codegen.schema.SchemaSource
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale

/**
 * Java names that also occur in the platform packages must not change the types of generated fields. The legal SDL type names are
 * emitted together, and reference records use each type in nullable and list positions. Separate wrapper carriers exercise mapped and
 * built-in Java types in the same package. The main matrix treats String, Boolean and Float as built-in scalars; separate probes record
 * how the parser handles those names when they are declared as an SDL type kind. Client cases reference platform-named enums and inputs
 * from operation results, variables, and input records. A typed Kotlin consumer and Java/Groovy reflection checks verify mapped carrier
 * identities. Client mode supports Java only; Groovy server models use immutable properties for RECORD and mutable properties for BEAN.
 */
class JavaWrapperNameCollisionSpec extends Specification {

    static final List<String> JAVA_NAMES = [
            'String', 'Integer', 'Long', 'Boolean', 'Double', 'Float', 'Object', 'Number', 'Iterable', 'List', 'Optional', 'Void',
            'Record', 'Override', 'Deprecated'
    ]
    static final List<String> SDL_TYPE_NAMES = JAVA_NAMES.findAll { !(it in ['String', 'Boolean', 'Float']) }
    static final List<String> CLIENT_ENUM_NAMES = SDL_TYPE_NAMES.take(SDL_TYPE_NAMES.size().intdiv(2))
    static final List<String> CLIENT_INPUT_NAMES = SDL_TYPE_NAMES.drop(CLIENT_ENUM_NAMES.size())
    static final Map<String, String> KOTLIN_PLATFORM_TYPES = [
            String: 'kotlin.String', Integer: 'kotlin.Int', Long: 'kotlin.Long', Boolean: 'kotlin.Boolean',
            Double: 'kotlin.Double', Float: 'kotlin.Float', Object: 'kotlin.Any', Number: 'kotlin.Number',
            Iterable: 'java.lang.Iterable<*>', List: 'java.util.List<*>', Optional: 'java.util.Optional<*>',
            Void: 'java.lang.Void', Record: 'java.lang.Record', Override: 'java.lang.Override', Deprecated: 'java.lang.Deprecated'
    ]
    static final Map<String, String> JAVA_TYPES = [
            String     : 'java.lang.String',
            Integer    : 'java.lang.Integer',
            Long       : 'java.lang.Long',
            Boolean    : 'java.lang.Boolean',
            Double     : 'java.lang.Double',
            Float      : 'java.lang.Float',
            Object     : 'java.lang.Object',
            Number     : 'java.lang.Number',
            Iterable   : 'java.lang.Iterable',
            List       : 'java.util.List',
            Optional   : 'java.util.Optional',
            Void       : 'java.lang.Void',
            Record     : 'java.lang.Record',
            Override   : 'java.lang.Override',
            Deprecated : 'java.lang.Deprecated'
    ]

    def "Groovy qualified type annotations support Unicode names without changing comments or literals"() {
        given:
        String supplementary = new String(Character.toChars(0x10400))
        String unicodeAnnotation = "org.jspecify.${supplementary}.Nullable"
        String unicodePackage = "${supplementary}.example"
        String source = [
                'java.util.@org.jspecify.annotations.Nullable List<é.example.@org.jspecify.annotations.Nullable Item> value;',
                "void accepts(java.util.@${unicodeAnnotation} List<${unicodePackage}.@${unicodeAnnotation} Item> value);",
                '// java.util.@org.jspecify.annotations.Nullable List',
                'String literal = "java.util.@org.jspecify.annotations.Nullable List";',
                'String tripleQuoted = """java.util.@org.jspecify.annotations.Nullable List""";',
                '/* java.util.@org.jspecify.annotations.Nullable List */'
        ].join('\n')
        String expected = [
                '@org.jspecify.annotations.Nullable java.util.List<@org.jspecify.annotations.Nullable é.example.Item> value;',
                "void accepts(@${unicodeAnnotation} java.util.List<@${unicodeAnnotation} ${unicodePackage}.Item> value);",
                '// java.util.@org.jspecify.annotations.Nullable List',
                'String literal = "java.util.@org.jspecify.annotations.Nullable List";',
                'String tripleQuoted = """java.util.@org.jspecify.annotations.Nullable List""";',
                '/* java.util.@org.jspecify.annotations.Nullable List */'
        ].join('\n')

        expect:
        JavaEmitter.groovyQualifiedTypeAnnotations(source) == expected
    }

    @TempDir Path dir

    def "the built-in scalar name #name is parsed as an SDL #kind for #language"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), builtInNameSchema(kind, name))

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(Options.builder().packageName('com.example').language(language).build()).build().generate()

        then:
        def diagnostics = errors(result)
        if (diagnostics) {
            assert result.files().empty
            assert diagnostics.size() == 1
            assert diagnostics[0].code() in [Diagnostic.SCHEMA_SYNTAX_ERROR, Diagnostic.DUPLICATE_DEFINITION]
            assert diagnostics[0].origin()?.path() == 'schema.graphqls'
            assert diagnostics[0].message().contains(name)
        } else {
            assert result.files()*.path().any { it.endsWith("/${name}.${extension(language)}") }
            def compiled = compile(language, result.files())
            assert compiled != null || language == Language.KOTLIN
            if (language != Language.KOTLIN) {
                assertBuiltInReferenceTypes(compiled, name, kind)
            }
        }

        where:
        [name, kind, language] << builtInNameCases()
    }

    def "generated sources compile for the Java-name collision matrix: #label"() {
        given:
        def client = scenario == 'client'
        def optionsBuilder = Options.builder().packageName('com.example').language(language).modelStyle(modelStyle)
                .typeMappings(mapped ? mappings() : [:])
        if (client) {
            optionsBuilder.mode(Mode.CLIENT).clientStyle(clientStyle)
            if (!mapped) {
                optionsBuilder.unmappedScalars(UnmappedScalars.OBJECT)
            }
        }
        def schema = Files.writeString(dir.resolve('schema.graphqls'), client
                ? clientSchema(!exactFragments && !exactOperations, swapClientKinds)
                : serverSchema(kind, mapped, exact))
        def operations = client ? clientOperations(clientStyle, exactFragments, exactOperations, swapClientKinds) : null
        def builder = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(optionsBuilder.build())
        if (client) {
            builder.withOperationSources([new SchemaSource('operations.graphql', operations)])
        }

        when:
        def result = builder.build().generate()

        then:
        errors(result).empty
        def generatedFiles = result.files()
        if (language == Language.KOTLIN) {
            generatedFiles = generatedFiles + [kotlinCarrierAssertions(mapped)]
        }
        def loader = compile(language, generatedFiles)
        if (scenario in ['mapped', 'unmapped'] && language in [Language.JAVA, Language.GROOVY]) {
            assertServerReferenceTypes(loader, kind, modelStyle, language)
        }
        if (scenario == 'mapped' && language in [Language.JAVA, Language.GROOVY]) {
            assertServerCarrierTypes(loader)
        }
        if (scenario == 'unmapped' && language in [Language.JAVA, Language.GROOVY]) {
            assertUnmappedServerCarrierTypes(loader)
        }
        if (scenario == 'mapped' && kind == 'object' && language == Language.JAVA && modelStyle == ModelStyle.RECORD) {
            assertJavaObjectTypes(loader)
        }
        if (client && language == Language.JAVA) {
            assertClientTypes(loader, clientStyle, mapped, exactFragments, exactOperations, swapClientKinds)
        }

        where:
        [label, scenario, kind, language, modelStyle, clientStyle, mapped, exact, exactFragments, exactOperations,
         swapClientKinds] << matrixCases()
    }

    private static List<List<Object>> matrixCases() {
        List<List<Object>> cases = []
        ['object', 'enum', 'input'].each { kind ->
            ['mapped', 'unmapped'].each { scenario ->
                boolean mapped = scenario == 'mapped'
                def emitters = [
                        ['Java records', Language.JAVA, ModelStyle.RECORD],
                        ['Java beans', Language.JAVA, ModelStyle.BEAN],
                        ['Kotlin records', Language.KOTLIN, ModelStyle.RECORD],
                        ['Kotlin beans', Language.KOTLIN, ModelStyle.BEAN],
                        ['Groovy', Language.GROOVY, ModelStyle.RECORD]
                ]
                emitters << ['Groovy beans', Language.GROOVY, ModelStyle.BEAN]
                emitters.each { row ->
                    String label = "${kind} ${row[0]} ${scenario}"
                    boolean exact = mapped && kind == 'object' && row[1] == Language.JAVA && row[2] == ModelStyle.RECORD
                    cases << [label, scenario, kind, row[1], row[2], null, mapped, exact, false, false, false]
                }
            }
        }
        [[ClientStyle.DEFAULT, 'default'], [ClientStyle.APOLLO_LEGACY, 'legacy']].each { client ->
            [ModelStyle.RECORD, ModelStyle.BEAN].each { style ->
                ['mapped', 'unmapped'].each { scenario ->
                    boolean mapped = scenario == 'mapped'
                    [false, true].each { swapClientKinds ->
                        String label = "client ${client[1]} ${style} ${scenario}${swapClientKinds ? ' swapped' : ''}"
                        cases << [label, 'client', null, Language.JAVA, style,
                                  client[0], mapped, false, false, false, swapClientKinds]
                    }
                }
            }
        }
        cases << ['client default exact fragments', 'client', null, Language.JAVA, ModelStyle.RECORD,
                  ClientStyle.DEFAULT, true, false, true, false, false]
        cases << ['client legacy exact fragments', 'client', null, Language.JAVA, ModelStyle.RECORD,
                  ClientStyle.APOLLO_LEGACY, true, false, true, false, false]
        cases << ['client default exact operations', 'client', null, Language.JAVA, ModelStyle.RECORD,
                  ClientStyle.DEFAULT, true, false, false, true, false]
        cases << ['client legacy exact operations', 'client', null, Language.JAVA, ModelStyle.RECORD,
                  ClientStyle.APOLLO_LEGACY, true, false, false, true, false]
        cases
    }

    private String serverSchema(String kind, boolean mapped, boolean exact) {
        def definitions = SDL_TYPE_NAMES.collect { name ->
            switch (kind) {
                case 'object': return "type ${name} { label: String! }"
                case 'enum': return "enum ${name} { VALUE }"
                case 'input': return "input ${name} { label: String }"
                default: throw new IllegalArgumentException("Unknown type kind: ${kind}")
            }
        }
        if (mapped) {
            definitions.addAll(JAVA_NAMES.collect { "scalar Mapped${it}" })
        }
        def holder = mapped ? mappedHolderFields() : builtinHolderFields()
        def input = mapped ? mappedInputFields() : builtinInputFields()
        definitions << "type Holder {\n${holder}\n}"
        definitions << "input HolderInput {\n${input}\n}"
        def rootFields = ['holder: Holder']
        if (kind in ['object', 'enum']) {
            definitions << "type References {\n${referenceFields()}\n}"
            rootFields << 'references: References'
        }
        if (kind in ['enum', 'input']) {
            definitions << "input ReferenceInputs {\n${referenceFields()}\n}"
            rootFields << 'referenceInputs(value: ReferenceInputs): Boolean'
        }
        if (exact) {
            definitions << '''type Book {
  count: Int
  integer: Integer!
}'''
            rootFields << 'book: Book'
        }
        definitions << "type Query {\n${rootFields.join('\n')}\n}"
        definitions.join('\n')
    }

    private String mappedHolderFields() {
        def fields = builtinHolderFields().readLines()
        JAVA_NAMES.each { name ->
            fields << "mapped${name}: Mapped${name}"
            fields << "requiredMapped${name}: Mapped${name}!"
            fields << "nullableMapped${name}List: [Mapped${name}]"
            fields << "requiredMapped${name}NullableElementList: [Mapped${name}]!"
            fields << "mapped${name}ListWithRequiredElement: [Mapped${name}!]"
            fields << "mapped${name}List: [Mapped${name}!]!"
        }
        fields.join('\n')
    }

    private String mappedInputFields() {
        def fields = builtinInputFields().readLines()
        JAVA_NAMES.each { name ->
            fields << "mapped${name}: Mapped${name}"
            fields << "requiredMapped${name}: Mapped${name}!"
            fields << "nullableMapped${name}List: [Mapped${name}]"
            fields << "requiredMapped${name}NullableElementList: [Mapped${name}]!"
            fields << "mapped${name}ListWithRequiredElement: [Mapped${name}!]"
            fields << "mapped${name}List: [Mapped${name}!]!"
        }
        fields.join('\n')
    }

    private String builtinHolderFields() {
        builtinShapes()
    }

    private String builtinInputFields() {
        builtinShapes()
    }

    private static String builtinShapes() {
        ['Int', 'Float', 'Boolean', 'String'].collectMany { name ->
            def field = "value${name}"
            ["nullable${name}: ${name}", "required${name}: ${name}!", "nullable${name}List: [${name}]",
             "required${name}ListWithNullableElement: [${name}]!", "${field}ListWithRequiredElement: [${name}!]",
             "required${name}ListWithRequiredElement: [${name}!]!"]
        }.join('\n')
    }

    private static String referenceFields() {
        SDL_TYPE_NAMES.collectMany { name ->
            String field = "value${name}".toString()
            ["${field}: ${name}", "${field}Required: ${name}!", "${field}List: [${name}]",
             "${field}RequiredListWithNullableElement: [${name}]!", "${field}ListWithRequiredElement: [${name}!]",
             "${field}RequiredListWithRequiredElement: [${name}!]!"]
        }.join('\n')
    }

    private static List<String> clientEnumNames(boolean swapClientKinds) {
        swapClientKinds ? CLIENT_INPUT_NAMES : CLIENT_ENUM_NAMES
    }

    private static List<String> clientInputNames(boolean swapClientKinds) {
        swapClientKinds ? CLIENT_ENUM_NAMES : CLIENT_INPUT_NAMES
    }

    private String clientSchema(boolean includePlatformNameTypes, boolean swapClientKinds) {
        def definitions = JAVA_NAMES.collect { "scalar Mapped${it}" }
        if (includePlatformNameTypes) {
            definitions.addAll(clientEnumNames(swapClientKinds).collect { name -> "enum ${name} { VALUE }" })
            definitions.addAll(clientInputNames(swapClientKinds).collect { name -> "input ${name} { label: String }" })
        }
        String exactInputFields = includePlatformNameTypes
                ? "\n${clientInputShapes(swapClientKinds).collect { it[0] + ': ' + it[1] }.join('\n')}"
                : ''
        definitions << "input Filter {\n${mappedInputFields()}${exactInputFields}\n}"
        definitions.addAll(JAVA_NAMES.collect { name ->
            def fields = clientValueShapes(name).collect { it[0] + ': ' + it[1] }
            if (includePlatformNameTypes && name == 'String') {
                fields.addAll(clientEnumShapes(swapClientKinds).collect { it[0] + ': ' + it[1] })
            }
            "type Echo${name} {\n${fields.join('\n')}\n}"
        })
        def queryFields = JAVA_NAMES.collect { name ->
            def arguments = clientValueShapes(name).collect { "    ${it[0]}: ${it[1]}" }
            arguments << '    filter: Filter!'
            "  echo${name}(\n${arguments.join('\n')}\n  ): Echo${name}!"
        }
        queryFields << '  echo(id: ID!): EchoString!'
        if (includePlatformNameTypes) {
            String inputArguments = clientInputNames(swapClientKinds).collect { "  input${it}: ${it}" }.join(',\n')
            queryFields << "  platformTypes(\n${inputArguments}\n  ): EchoString!"
            queryFields << '  platformEnums: EchoString!'
        }
        definitions << "type Query {\n${queryFields.join('\n')}\n}"
        definitions.join('\n')
    }

    private static List<List<String>> clientValueShapes(String name) {
        [
                ['value', "Mapped${name}!"],
                ['nullableValue', "Mapped${name}"],
                ['nullableList', "[Mapped${name}]"],
                ['requiredListWithNullableElement', "[Mapped${name}]!"],
                ['listWithRequiredElement', "[Mapped${name}!]"],
                ['requiredListWithRequiredElement', "[Mapped${name}!]!"]
        ]
    }

    private static List<List<String>> clientInputShapes(boolean swapClientKinds) {
        clientInputNames(swapClientKinds).collectMany { name ->
            [
                    ["input${name}".toString(), name],
                    ["requiredInput${name}".toString(), "${name}!".toString()],
                    ["nullableInput${name}List".toString(), "[${name}]".toString()],
                    ["requiredInput${name}NullableElementList".toString(), "[${name}]!".toString()],
                    ["input${name}ListWithRequiredElement".toString(), "[${name}!]".toString()],
                    ["requiredInput${name}ListWithRequiredElement".toString(), "[${name}!]!".toString()]
            ]
        }
    }

    private static List<List<String>> clientEnumShapes(boolean swapClientKinds) {
        clientEnumNames(swapClientKinds).collectMany { name ->
            [
                    ["value${name}".toString(), name],
                    ["requiredValue${name}".toString(), "${name}!".toString()],
                    ["value${name}List".toString(), "[${name}]".toString()],
                    ["requiredValue${name}NullableElementList".toString(), "[${name}]!".toString()],
                    ["value${name}ListWithRequiredElement".toString(), "[${name}!]".toString()],
                    ["requiredValue${name}ListWithRequiredElement".toString(), "[${name}!]!".toString()]
            ]
        }
    }

    private static String builtInNameSchema(String kind, String name) {
        String definition
        switch (kind) {
            case 'object':
                definition = "type ${name} { label: String! }"
                break
            case 'enum':
                definition = "enum ${name} { VALUE }"
                break
            case 'input':
                definition = "input ${name} { label: String }"
                break
            default:
                throw new IllegalArgumentException("Unknown type kind: ${kind}")
        }
        String references = referenceFields(name)
        if (kind == 'input') {
            "${definition}\ninput References {\n${references}\n}\ntype Query { references(value: References): Int }"
        } else {
            "${definition}\ntype References {\n${references}\n}\ntype Query { references: References }"
        }
    }

    private static String referenceFields(String name) {
        String field = "value${name}".toString()
        ["${field}: ${name}", "${field}Required: ${name}!", "${field}List: [${name}]",
         "${field}RequiredListWithNullableElement: [${name}]!", "${field}ListWithRequiredElement: [${name}!]",
         "${field}RequiredListWithRequiredElement: [${name}!]!"].join('\n')
    }

    private static List<List<Object>> builtInNameCases() {
        ['String', 'Boolean', 'Float'].collectMany { name ->
            ['object', 'enum', 'input'].collectMany { kind ->
                Language.values().collect { language -> [name, kind, language] }
            }
        }
    }

    private static String extension(Language language) {
        switch (language) {
            case Language.JAVA:
                return 'java'
            case Language.KOTLIN:
                return 'kt'
            case Language.GROOVY:
                return 'groovy'
            default:
                throw new IllegalArgumentException("Unknown language: ${language}")
        }
    }

    private String clientOperations(ClientStyle style, boolean exactFragments, boolean exactOperations, boolean swapClientKinds) {
        def operations = JAVA_NAMES.collect { name ->
            def operation = exactOperations ? name : "Operation${name}"
            def fragment = exactFragments ? name : "${name}Fields"
            def variables = clientValueShapes(name).collect { "\$${it[0]}: ${it[1]}" }
            variables << '$filter: Filter!'
            def arguments = clientValueShapes(name).collect { "${it[0]}: \$${it[0]}" }
            arguments << 'filter: $filter'
            "query ${operation}(\n${variables.join(',\n')}\n) { echo${name}(\n${arguments.join(',\n')}\n) { ...${fragment} } }"
        }
        def fragments = JAVA_NAMES.collect { name ->
            def fragment = exactFragments ? name : "${name}Fields"
            "fragment ${fragment} on Echo${name} { ${clientValueShapes(name).collect { it[0] }.join(' ')} }"
        }
        if (style == ClientStyle.APOLLO_LEGACY) {
            operations << 'query Q($id: ID!) { echo(id: $id) { ...IllegalStateException } }'
            fragments << 'fragment IllegalStateException on EchoString { value }'
        }
        if (!exactFragments && !exactOperations) {
            operations << "query PlatformInputTypes(\n${clientInputNames(swapClientKinds).collect { "  \$input${it}: ${it}" }.join(',\n')}\n) {\n  platformTypes(\n${clientInputNames(swapClientKinds).collect { "    input${it}: \$input${it}" }.join(',\n')}\n  ) { value }\n}"
            operations << "query PlatformNamedEnums { platformEnums { ${clientEnumShapes(swapClientKinds).collect { it[0] }.join(' ')} } }"
        }
        (operations + fragments).join('\n')
    }

    private static Map<String, String> mappings() {
        JAVA_NAMES.collectEntries { name -> [("Mapped${name}".toString()): JAVA_TYPES[name]] }
    }

    private static List<Diagnostic> errors(GenerationResult result) {
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }
    }

    private static ClassLoader compile(Language language, List<GeneratedFile> files) {
        switch (language) {
            case Language.JAVA:
                return new JavaInMemoryCompiler().load(files)
            case Language.KOTLIN:
                new KotlinInMemoryCompiler().assertCompiles(files)
                return null
            case Language.GROOVY:
                return new GroovyInMemoryCompiler().load(files)
            default:
                throw new IllegalArgumentException("Unknown language: ${language}")
        }
    }

    private static GeneratedFile kotlinCarrierAssertions(boolean mapped) {
        List<String> checks = []
        ['holder', 'input'].each { carrier ->
            if (mapped) {
                JAVA_NAMES.each { name ->
                    String type = KOTLIN_PLATFORM_TYPES[name]
                    checks << kotlinTypeCheck("${carrier}.mapped${name}", "${type}?")
                    checks << kotlinTypeCheck("${carrier}.requiredMapped${name}", type)
                    checks << kotlinTypeCheck("${carrier}.nullableMapped${name}List", "kotlin.collections.List<${type}?>?")
                    checks << kotlinTypeCheck("${carrier}.requiredMapped${name}NullableElementList", "kotlin.collections.List<${type}?>")
                    checks << kotlinTypeCheck("${carrier}.mapped${name}ListWithRequiredElement", "kotlin.collections.List<${type}>?")
                    checks << kotlinTypeCheck("${carrier}.mapped${name}List", "kotlin.collections.List<${type}>")
                }
            } else {
                [Int: 'kotlin.Int', Float: 'kotlin.Double', Boolean: 'kotlin.Boolean', String: 'kotlin.String'].each { name, type ->
                    checks << kotlinTypeCheck("${carrier}.nullable${name}", "${type}?")
                    checks << kotlinTypeCheck("${carrier}.required${name}", type)
                    checks << kotlinTypeCheck("${carrier}.nullable${name}List", "kotlin.collections.List<${type}?>?")
                    checks << kotlinTypeCheck("${carrier}.required${name}ListWithNullableElement", "kotlin.collections.List<${type}?>")
                    checks << kotlinTypeCheck("${carrier}.value${name}ListWithRequiredElement", "kotlin.collections.List<${type}>?")
                    checks << kotlinTypeCheck("${carrier}.required${name}ListWithRequiredElement", "kotlin.collections.List<${type}>")
                }
            }
        }
        String assertions = '''package com.example.model

private class TypeWitness<T>(val value: T)

private fun <T> requireSameType(actual: TypeWitness<T>, expected: TypeWitness<T>) = Unit

private fun verifyPlatformTypes(holder: Holder, input: HolderInput) {
''' + checks.join('\n') + '''
}
'''
        new GeneratedFile('com/example/model/WrapperTypeAssertions.kt', assertions)
    }

    private static String kotlinTypeCheck(String expression, String expectedType) {
        String actual = "actual_${expression.replace('.', '_')}"
        "    val ${actual} = TypeWitness(${expression})\n    requireSameType(${actual}, TypeWitness<${expectedType}>(error(\"unreachable\")))"
    }

    private static void assertJavaObjectTypes(ClassLoader loader) {
        def book = loader.loadClass('com.example.model.Book')
        def generatedInteger = loader.loadClass('com.example.model.Integer')
        assert book.recordComponents.find { it.name == 'count' }.type == java.lang.Integer
        assert book.recordComponents.find { it.name == 'integer' }.type == generatedInteger

        def holder = loader.loadClass('com.example.model.Holder')
        assertBuiltinShapes(holder, Integer, int.class, 'nullableInt', 'requiredInt', 'nullableIntList',
                'requiredIntListWithNullableElement', 'valueIntListWithRequiredElement', 'requiredIntListWithRequiredElement')
        assertBuiltinShapes(holder, Double, double.class, 'nullableFloat', 'requiredFloat', 'nullableFloatList',
                'requiredFloatListWithNullableElement', 'valueFloatListWithRequiredElement', 'requiredFloatListWithRequiredElement')
        assertBuiltinShapes(holder, Boolean, boolean.class, 'nullableBoolean', 'requiredBoolean', 'nullableBooleanList',
                'requiredBooleanListWithNullableElement', 'valueBooleanListWithRequiredElement', 'requiredBooleanListWithRequiredElement')
        assertBuiltinShapes(holder, String, null, 'nullableString', 'requiredString', 'nullableStringList',
                'requiredStringListWithNullableElement', 'valueStringListWithRequiredElement', 'requiredStringListWithRequiredElement')
        JAVA_NAMES.each { name ->
            def expected = Class.forName(JAVA_TYPES[name])
            assertFieldShapes(holder, "mapped${name}", expected, "requiredMapped${name}", "nullableMapped${name}List",
                    "requiredMapped${name}NullableElementList", "mapped${name}ListWithRequiredElement", "mapped${name}List")
        }

        def input = loader.loadClass('com.example.model.HolderInput')
        assertBuiltinShapes(input, Integer, int.class, 'nullableInt', 'requiredInt', 'nullableIntList',
                'requiredIntListWithNullableElement', 'valueIntListWithRequiredElement', 'requiredIntListWithRequiredElement')
        assertBuiltinShapes(input, Double, double.class, 'nullableFloat', 'requiredFloat', 'nullableFloatList',
                'requiredFloatListWithNullableElement', 'valueFloatListWithRequiredElement', 'requiredFloatListWithRequiredElement')
        assertBuiltinShapes(input, Boolean, boolean.class, 'nullableBoolean', 'requiredBoolean', 'nullableBooleanList',
                'requiredBooleanListWithNullableElement', 'valueBooleanListWithRequiredElement', 'requiredBooleanListWithRequiredElement')
        assertBuiltinShapes(input, String, null, 'nullableString', 'requiredString', 'nullableStringList',
                'requiredStringListWithNullableElement', 'valueStringListWithRequiredElement', 'requiredStringListWithRequiredElement')
        JAVA_NAMES.each { name ->
            def expected = Class.forName(JAVA_TYPES[name])
            assertFieldShapes(input, "mapped${name}", expected, "requiredMapped${name}", "nullableMapped${name}List",
                    "requiredMapped${name}NullableElementList", "mapped${name}ListWithRequiredElement", "mapped${name}List")
        }
    }

    private static void assertServerReferenceTypes(ClassLoader loader, String kind, ModelStyle modelStyle, Language language) {
        if (kind in ['object', 'enum']) {
            def references = loader.loadClass('com.example.model.References')
            assert references.isRecord() == (language != Language.GROOVY && modelStyle == ModelStyle.RECORD)
            SDL_TYPE_NAMES.each { name ->
                def expected = loader.loadClass("com.example.model.${name}")
                String field = "value${name}".toString()
                assertFieldShapes(references, field, expected, "${field}Required", "${field}List",
                        "${field}RequiredListWithNullableElement", "${field}ListWithRequiredElement",
                        "${field}RequiredListWithRequiredElement")
            }
        }
        if (kind in ['enum', 'input']) {
            def references = loader.loadClass('com.example.model.ReferenceInputs')
            assert references.isRecord() == (language != Language.GROOVY)
            SDL_TYPE_NAMES.each { name ->
                def expected = loader.loadClass("com.example.model.${name}")
                String field = "value${name}".toString()
                assertFieldShapes(references, field, expected, "${field}Required", "${field}List",
                        "${field}RequiredListWithNullableElement", "${field}ListWithRequiredElement",
                        "${field}RequiredListWithRequiredElement")
            }
        }
    }

    private static void assertServerCarrierTypes(ClassLoader loader) {
        [loader.loadClass('com.example.model.Holder'), loader.loadClass('com.example.model.HolderInput')].each { carrier ->
            JAVA_NAMES.each { name ->
                def expected = Class.forName(JAVA_TYPES[name])
                assertFieldShapes(carrier, "mapped${name}", expected, "requiredMapped${name}",
                        "nullableMapped${name}List", "requiredMapped${name}NullableElementList",
                        "mapped${name}ListWithRequiredElement", "mapped${name}List")
            }
        }
    }

    private static void assertUnmappedServerCarrierTypes(ClassLoader loader) {
        [loader.loadClass('com.example.model.Holder'), loader.loadClass('com.example.model.HolderInput')].each { carrier ->
            assertBuiltinShapes(carrier, Integer, int.class, 'nullableInt', 'requiredInt', 'nullableIntList',
                    'requiredIntListWithNullableElement', 'valueIntListWithRequiredElement', 'requiredIntListWithRequiredElement')
            assertBuiltinShapes(carrier, Double, double.class, 'nullableFloat', 'requiredFloat', 'nullableFloatList',
                    'requiredFloatListWithNullableElement', 'valueFloatListWithRequiredElement', 'requiredFloatListWithRequiredElement')
            assertBuiltinShapes(carrier, Boolean, boolean.class, 'nullableBoolean', 'requiredBoolean', 'nullableBooleanList',
                    'requiredBooleanListWithNullableElement', 'valueBooleanListWithRequiredElement', 'requiredBooleanListWithRequiredElement')
            assertBuiltinShapes(carrier, String, null, 'nullableString', 'requiredString', 'nullableStringList',
                    'requiredStringListWithNullableElement', 'valueStringListWithRequiredElement', 'requiredStringListWithRequiredElement')
        }
    }

    private static void assertBuiltInReferenceTypes(ClassLoader loader, String name, String kind) {
        def references = loader.loadClass('com.example.model.References')
        Class expected = name == 'String' ? String : name == 'Boolean' ? Boolean : Double
        Class primitive = name == 'Boolean' ? boolean.class : name == 'Float' ? double.class : null
        String field = "value${name}".toString()
        assertBuiltinShapes(references, expected, primitive, field, "${field}Required", "${field}List",
                "${field}RequiredListWithNullableElement", "${field}ListWithRequiredElement",
                "${field}RequiredListWithRequiredElement")
    }

    private static void assertBuiltinShapes(Class model, Class boxed, Class primitive, String nullable, String required,
            String nullableList, String requiredListNullableElement, String listRequiredElement, String requiredListRequiredElement) {
        assertFieldType(model, nullable, boxed)
        assertFieldType(model, required, primitive ?: boxed)
        assertFieldType(model, nullableList, boxed, true)
        assertFieldType(model, requiredListNullableElement, boxed, true)
        assertFieldType(model, listRequiredElement, boxed, true)
        assertFieldType(model, requiredListRequiredElement, boxed, true)
    }

    private static void assertFieldShapes(Class model, String first, Class expected, String required,
            String nullableList, String requiredListNullableElement, String listRequiredElement, String requiredListRequiredElement) {
        assertFieldType(model, first, expected)
        assertFieldType(model, required, expected)
        assertFieldType(model, nullableList, expected, true)
        assertFieldType(model, requiredListNullableElement, expected, true)
        assertFieldType(model, listRequiredElement, expected, true)
        assertFieldType(model, requiredListRequiredElement, expected, true)
    }

    private static void assertFieldType(Class model, String field, Class expected, boolean list = false) {
        assertValueType(fieldType(model, field), expected, list, "${model.name}.${field}")
    }

    private static java.lang.reflect.Type fieldType(Class model, String field) {
        if (model.isRecord()) {
            def component = model.recordComponents.find { it.name == field }
            assert component != null: "Missing record component ${model.name}.${field}"
            return component.genericType
        }
        String capitalized = field.substring(0, 1).toUpperCase(Locale.ROOT) + field.substring(1)
        String getter = 'get' + capitalized
        String booleanGetter = 'is' + capitalized
        def accessor = model.declaredMethods.find {
            it.name in [field, getter, booleanGetter] && it.parameterCount == 0
        }
        assert accessor != null: "Missing accessor ${model.name}.${field}"
        accessor.genericReturnType
    }

    private static void assertValueType(java.lang.reflect.Type type, Class expected, boolean list, String label) {
        if (list) {
            assert type instanceof java.lang.reflect.ParameterizedType: "${label} is not parameterized: ${type}"
            assert type.rawType == java.util.List: "${label} is not a java.util.List: ${type}"
            assert type.actualTypeArguments[0] == expected: "${label} should contain ${expected.name}, got ${type.actualTypeArguments[0]}"
        } else {
            assert type == expected: "${label} should be ${expected.name}, got ${type}"
        }
    }

    private static void assertClientTypes(ClassLoader loader, ClientStyle style, boolean mapped, boolean exactFragments,
            boolean exactOperations, boolean swapClientKinds) {
        JAVA_NAMES.each { name ->
            Class expected = mapped ? Class.forName(JAVA_TYPES[name]) : Object
            String operation = exactOperations ? name : "Operation${name}"
            def requestName = style == ClientStyle.APOLLO_LEGACY ? "${operation}Query" : operation
            def request = loader.loadClass("com.example.model.${requestName}")
            def variableName = style == ClientStyle.APOLLO_LEGACY
                    ? "com.example.model.${operation}Query\$Variables"
                    : "com.example.model.${operation}Variables"
            def variables = loader.loadClass(variableName)
            assert variables.isRecord()
            assert request.getDeclaredMethod('getVariables').returnType == variables
            clientValueShapes(name).each { shape ->
                assertClientInputType(variables, shape[0], expected, shape[1].startsWith('['), !shape[1].endsWith('!'))
            }

            def fragmentName = exactFragments ? name : "${name}Fields"
            def fragment = loader.loadClass("com.example.model.${fragmentName}")
            assert fragment.isInterface() == (style == ClientStyle.DEFAULT)
            assert fragment.isRecord() == (style == ClientStyle.APOLLO_LEGACY)
            clientValueShapes(name).each { shape ->
                assertFieldType(fragment, shape[0], expected, shape[1].startsWith('['))
            }

            Class<?> payload = resultType(request)
            Class<?> result = findSelectionModel(payload, clientValueShapes(name)*.first(), new HashSet<>())
            assert result != null: "Could not find selected result fields for operation ${operation} from ${payload.name}"
            clientValueShapes(name).each { shape ->
                assertFieldType(result, shape[0], expected, shape[1].startsWith('['))
            }
        }

        if (!exactFragments && !exactOperations) {
            def platformVariablesRequest = loadClientOperation(loader, style, 'PlatformInputTypes')
            def platformVariables = platformVariablesRequest.getDeclaredMethod('getVariables').returnType
            clientInputNames(swapClientKinds).each { name ->
                def expected = loader.loadClass("com.example.model.${name}")
                assertClientInputType(platformVariables, "input${name}", expected, false, true)
            }

            def platformEnumsRequest = loadClientOperation(loader, style, 'PlatformNamedEnums')
            Class<?> platformPayload = resultType(platformEnumsRequest)
            Class<?> platformResult = findSelectionModel(platformPayload, clientEnumShapes(swapClientKinds)*.first(), new HashSet<>())
            assert platformResult != null: "Could not find platform-named enum result fields from ${platformPayload.name}"
            clientEnumNames(swapClientKinds).each { name ->
                def expected = loader.loadClass("com.example.model.${name}")
                clientEnumShapes(swapClientKinds).findAll { shape ->
                    shape[1].replace('[', '').replace(']', '').replace('!', '') == name
                }.each { shape ->
                    assertFieldType(platformResult, shape[0], expected, shape[1].startsWith('['))
                }
            }
        }

        def filter = loader.loadClass('com.example.model.Filter')
        assert filter.isRecord()
        assertClientBuiltinInputShapes(filter, Integer, int.class, 'nullableInt', 'requiredInt', 'nullableIntList',
                'requiredIntListWithNullableElement', 'valueIntListWithRequiredElement', 'requiredIntListWithRequiredElement')
        assertClientBuiltinInputShapes(filter, Double, double.class, 'nullableFloat', 'requiredFloat', 'nullableFloatList',
                'requiredFloatListWithNullableElement', 'valueFloatListWithRequiredElement', 'requiredFloatListWithRequiredElement')
        assertClientBuiltinInputShapes(filter, Boolean, boolean.class, 'nullableBoolean', 'requiredBoolean', 'nullableBooleanList',
                'requiredBooleanListWithNullableElement', 'valueBooleanListWithRequiredElement', 'requiredBooleanListWithRequiredElement')
        assertClientBuiltinInputShapes(filter, String, null, 'nullableString', 'requiredString', 'nullableStringList',
                'requiredStringListWithNullableElement', 'valueStringListWithRequiredElement', 'requiredStringListWithRequiredElement')
        JAVA_NAMES.each { name ->
            Class expected = mapped ? Class.forName(JAVA_TYPES[name]) : Object
            assertClientInputType(filter, "mapped${name}", expected, false, true)
            assertClientInputType(filter, "requiredMapped${name}", expected, false, false)
            assertClientInputType(filter, "nullableMapped${name}List", expected, true, true)
            assertClientInputType(filter, "requiredMapped${name}NullableElementList", expected, true, false)
            assertClientInputType(filter, "mapped${name}ListWithRequiredElement", expected, true, true)
            assertClientInputType(filter, "mapped${name}List", expected, true, false)
        }
        if (!exactFragments && !exactOperations) {
            clientInputShapes(swapClientKinds).each { shape ->
                String typeName = clientInputNames(swapClientKinds).find { name ->
                    shape[1].replace('[', '').replace(']', '').replace('!', '') == name
                }
                def expected = loader.loadClass("com.example.model.${typeName}")
                assertClientInputType(filter, shape[0], expected, shape[1].startsWith('['), !shape[1].endsWith('!'))
            }
        }
    }

    private static Class<?> loadClientOperation(ClassLoader loader, ClientStyle style, String operation) {
        String generatedName = style == ClientStyle.APOLLO_LEGACY ? "${operation}Query" : operation
        loader.loadClass("com.example.model.${generatedName}")
    }

    private static void assertClientBuiltinInputShapes(Class model, Class boxed, Class primitive, String nullable, String required,
            String nullableList, String requiredListNullableElement, String listRequiredElement, String requiredListRequiredElement) {
        assertClientInputType(model, nullable, boxed, false, true)
        assertClientInputType(model, required, primitive ?: boxed, false, false)
        assertClientInputType(model, nullableList, boxed, true, true)
        assertClientInputType(model, requiredListNullableElement, boxed, true, false)
        assertClientInputType(model, listRequiredElement, boxed, true, true)
        assertClientInputType(model, requiredListRequiredElement, boxed, true, false)
    }

    private static void assertClientInputType(Class model, String field, Class expected, boolean list, boolean optional) {
        java.lang.reflect.Type type = fieldType(model, field)
        if (optional) {
            assert type instanceof java.lang.reflect.ParameterizedType: "${model.name}.${field} is not InputValue<T>: ${type}"
            assert type.rawType.typeName == 'io.micronaut.graphql.tools.client.InputValue': "${model.name}.${field} is not InputValue<T>: ${type}"
            type = type.actualTypeArguments[0]
        }
        assertValueType(type, expected, list, "${model.name}.${field}")
    }

    private static Class<?> resultType(Class request) {
        def result = request.getDeclaredMethod('getResultType').genericReturnType
        assert result instanceof java.lang.reflect.ParameterizedType
        def payload = result.actualTypeArguments[0]
        assert payload instanceof Class: "Expected a class result type, got ${payload}"
        payload
    }

    private static Class<?> findSelectionModel(Class<?> model, List<String> fields, Set<Class<?>> visited) {
        if (!visited.add(model)) {
            return null
        }
        if (fields.every { hasField(model, it) }) {
            return model
        }
        if (!model.isRecord()) {
            return null
        }
        for (def component : model.recordComponents) {
            Class<?> child = rawClass(component.genericType)
            if (child != null && child.packageName == model.packageName && child.isRecord()) {
                Class<?> found = findSelectionModel(child, fields, visited)
                if (found != null) {
                    return found
                }
            }
        }
        null
    }

    private static Class<?> rawClass(java.lang.reflect.Type type) {
        if (type instanceof Class) {
            return type
        }
        if (type instanceof java.lang.reflect.ParameterizedType && type.rawType instanceof Class) {
            return type.rawType
        }
        null
    }

    private static boolean hasField(Class<?> model, String name) {
        if (model.isRecord()) {
            return model.recordComponents.any { it.name == name }
        }
        String capitalized = name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1)
        String getter = 'get' + capitalized
        model.declaredMethods.any { it.name in [name, getter] && it.parameterCount == 0 }
    }

}
