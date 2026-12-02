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

/**
 * Java names that also occur in the platform packages must not change the types of generated fields. The legal SDL type names are
 * emitted together, while independent wrapper carriers exercise the same package without referring to those types in their own source.
 * The main matrix treats String, Boolean and Float as built-in scalars; separate probes record how the parser handles those names when
 * they are declared as an SDL type kind.
 */
class JavaWrapperNameCollisionSpec extends Specification {

    static final List<String> JAVA_NAMES = [
            'String', 'Integer', 'Long', 'Boolean', 'Double', 'Float', 'Object', 'Number', 'Iterable', 'List', 'Optional', 'Void',
            'Record', 'Override', 'Deprecated'
    ]
    static final List<String> SDL_TYPE_NAMES = JAVA_NAMES.findAll { !(it in ['String', 'Boolean', 'Float']) }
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
        }
        def schema = Files.writeString(dir.resolve('schema.graphqls'), client ? clientSchema() : serverSchema(kind, mapped, exact))
        def operations = client ? clientOperations(clientStyle) : null
        def builder = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(optionsBuilder.build())
        if (client) {
            builder.withOperationSources([new SchemaSource('operations.graphql', operations)])
        }

        when:
        def result = builder.build().generate()

        then:
        errors(result).empty
        def loader = compile(language, result.files())
        if (scenario == 'mapped' && kind == 'object' && language == Language.JAVA && modelStyle == ModelStyle.RECORD) {
            assertJavaObjectTypes(loader)
        }
        if (client && language == Language.JAVA) {
            assertClientTypes(loader, clientStyle)
        }

        where:
        label                         | scenario | kind    | language       | modelStyle       | clientStyle                 | mapped | exact
        'objects, Java records'      | 'mapped' | 'object'| Language.JAVA  | ModelStyle.RECORD | null                         | true   | true
        'objects, Java beans'        | 'mapped' | 'object'| Language.JAVA  | ModelStyle.BEAN   | null                         | true   | false
        'objects, Kotlin records'    | 'mapped' | 'object'| Language.KOTLIN| ModelStyle.RECORD | null                         | true   | false
        'objects, Kotlin beans'      | 'mapped' | 'object'| Language.KOTLIN| ModelStyle.BEAN   | null                         | true   | false
        'objects, Groovy'            | 'mapped' | 'object'| Language.GROOVY| ModelStyle.RECORD | null                         | true   | false
        'enums, Java records'        | 'mapped' | 'enum'  | Language.JAVA  | ModelStyle.RECORD | null                         | true   | false
        'enums, Java beans'          | 'mapped' | 'enum'  | Language.JAVA  | ModelStyle.BEAN   | null                         | true   | false
        'enums, Kotlin records'     | 'mapped' | 'enum'  | Language.KOTLIN| ModelStyle.RECORD | null                         | true   | false
        'enums, Kotlin beans'       | 'mapped' | 'enum'  | Language.KOTLIN| ModelStyle.BEAN   | null                         | true   | false
        'enums, Groovy'              | 'mapped' | 'enum'  | Language.GROOVY| ModelStyle.RECORD | null                         | true   | false
        'inputs, Java records'       | 'mapped' | 'input' | Language.JAVA  | ModelStyle.RECORD | null                         | true   | false
        'inputs, Java beans'         | 'mapped' | 'input' | Language.JAVA  | ModelStyle.BEAN   | null                         | true   | false
        'inputs, Kotlin records'    | 'mapped' | 'input' | Language.KOTLIN| ModelStyle.RECORD | null                         | true   | false
        'inputs, Kotlin beans'      | 'mapped' | 'input' | Language.KOTLIN| ModelStyle.BEAN   | null                         | true   | false
        'inputs, Groovy'             | 'mapped' | 'input' | Language.GROOVY| ModelStyle.RECORD | null                         | true   | false
        'built-in wrappers, Java'   | 'unmapped'| 'object'| Language.JAVA  | ModelStyle.RECORD | null                         | false  | false
        'built-in wrappers, Kotlin' | 'unmapped'| 'object'| Language.KOTLIN| ModelStyle.RECORD | null                         | false  | false
        'built-in wrappers, Groovy' | 'unmapped'| 'object'| Language.GROOVY| ModelStyle.RECORD | null                         | false  | false
        'client default, records'    | 'client' | null    | Language.JAVA  | ModelStyle.RECORD | ClientStyle.DEFAULT          | true   | false
        'client default, beans'      | 'client' | null    | Language.JAVA  | ModelStyle.BEAN   | ClientStyle.DEFAULT          | true   | false
        'client legacy, records'     | 'client' | null    | Language.JAVA  | ModelStyle.RECORD | ClientStyle.APOLLO_LEGACY    | true   | false
        'client legacy, beans'       | 'client' | null    | Language.JAVA  | ModelStyle.BEAN   | ClientStyle.APOLLO_LEGACY    | true   | false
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
        [['Int', 'int'], ['Float', 'float'], ['Boolean', 'boolean'], ['String', 'string']].collectMany { scalar ->
            def name = scalar[0]
            def field = scalar[1]
            ["nullable${name}: ${name}", "required${name}: ${name}!", "nullable${name}List: [${name}]",
             "required${name}ListWithNullableElement: [${name}]!", "${field}ListWithRequiredElement: [${name}!]",
             "required${name}ListWithRequiredElement: [${name}!]!"]
        }.join('\n')
    }

    private static String referenceFields() {
        SDL_TYPE_NAMES.collectMany { name ->
            def field = name[0].toLowerCase() + name.substring(1)
            ["${field}: ${name}", "${field}Required: ${name}!", "${field}List: [${name}]",
             "${field}RequiredListWithNullableElement: [${name}]!", "${field}ListWithRequiredElement: [${name}!]",
             "${field}RequiredListWithRequiredElement: [${name}!]!"]
        }.join('\n')
    }

    private String clientSchema() {
        def definitions = JAVA_NAMES.collect { "scalar Mapped${it}" }
        definitions << "input Filter {\n${mappedInputFields()}\n}"
        definitions.addAll(JAVA_NAMES.collect { name -> "type Echo${name} { value: Mapped${name}! }" })
        definitions << "type Query {\n${JAVA_NAMES.collect { name ->
            "  echo${name}(value: Mapped${name}!, filter: Filter!): Echo${name}!"
        }.join('\n')}\n}"
        definitions.join('\n')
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
        "${definition}\ntype Query { ok: Int }"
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

    private String clientOperations(ClientStyle style) {
        def operations = JAVA_NAMES.collect { name ->
            def fragment = style == ClientStyle.APOLLO_LEGACY ? name : "${name}Fields"
            "query ${name}(\$value: Mapped${name}!, \$filter: Filter!) { echo${name}(value: \$value, filter: \$filter) { ...${fragment} } }"
        }
        def fragments = JAVA_NAMES.collect { name ->
            def fragment = style == ClientStyle.APOLLO_LEGACY ? name : "${name}Fields"
            "fragment ${fragment} on Echo${name} { value }"
        }
        (operations + fragments).join('\n')
    }

    private static Map<String, String> mappings() {
        JAVA_NAMES.collectEntries { name -> [("Mapped${name}"): JAVA_TYPES[name]] }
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

    private static void assertJavaObjectTypes(ClassLoader loader) {
        def book = loader.loadClass('com.example.model.Book')
        def generatedInteger = loader.loadClass('com.example.model.Integer')
        assert book.recordComponents.find { it.name == 'count' }.type == java.lang.Integer
        assert book.recordComponents.find { it.name == 'integer' }.type == generatedInteger

        def holder = loader.loadClass('com.example.model.Holder')
        assert holder.recordComponents.find { it.name == 'nullableInt' }.type == java.lang.Integer
        assert holder.recordComponents.find { it.name == 'nullableFloat' }.type == java.lang.Double
        assert holder.recordComponents.find { it.name == 'nullableBoolean' }.type == java.lang.Boolean
        assert holder.recordComponents.find { it.name == 'nullableString' }.type == java.lang.String
        ['nullableIntList', 'requiredIntListWithNullableElement', 'intListWithRequiredElement',
         'requiredIntListWithRequiredElement'].each { field ->
            assert holder.recordComponents.find { it.name == field }.genericType.actualTypeArguments[0] == java.lang.Integer
        }
        JAVA_NAMES.each { name ->
            def expected = Class.forName(JAVA_TYPES[name])
            def scalar = holder.recordComponents.find { it.name == "mapped${name}" }
            assert scalar.type == expected
            ["nullableMapped${name}List", "requiredMapped${name}NullableElementList", "mapped${name}ListWithRequiredElement",
             "mapped${name}List"].each { field ->
                assert holder.recordComponents.find { it.name == field }.genericType.actualTypeArguments[0] == expected
            }
        }

        def input = loader.loadClass('com.example.model.HolderInput')
        assert input.recordComponents.find { it.name == 'nullableInt' }.type == java.lang.Integer
        JAVA_NAMES.each { name ->
            def expected = Class.forName(JAVA_TYPES[name])
            def scalar = input.recordComponents.find { it.name == "mapped${name}" }
            assert scalar.type == expected
            ["nullableMapped${name}List", "requiredMapped${name}NullableElementList", "mapped${name}ListWithRequiredElement",
             "mapped${name}List"].each { field ->
                assert input.recordComponents.find { it.name == field }.genericType.actualTypeArguments[0] == expected
            }
        }
    }

    private static void assertClientTypes(ClassLoader loader, ClientStyle style) {
        JAVA_NAMES.each { name ->
            def requestName = style == ClientStyle.APOLLO_LEGACY ? "${name}Query" : name
            loader.loadClass("com.example.model.${requestName}")
            def variableName = style == ClientStyle.APOLLO_LEGACY
                    ? "com.example.model.${name}Query\$Variables"
                    : "com.example.model.${name}Variables"
            def variables = loader.loadClass(variableName)
            def value = variables.recordComponents.find { it.name == 'value' }
            assert value.type == Class.forName(JAVA_TYPES[name])

            def fragmentName = style == ClientStyle.APOLLO_LEGACY ? name : "${name}Fields"
            def fragment = loader.loadClass("com.example.model.${fragmentName}")
            def valueMethod = fragment.declaredMethods.find { it.name == 'value' }
            assert valueMethod.returnType == Class.forName(JAVA_TYPES[name])
        }

        def filter = loader.loadClass('com.example.model.Filter')
        JAVA_NAMES.each { name ->
            def component = filter.recordComponents.find { it.name == "mapped${name}" }
            def required = filter.recordComponents.find { it.name == "requiredMapped${name}" }
            assert component.genericType.actualTypeArguments[0] == Class.forName(JAVA_TYPES[name])
            assert required.type == Class.forName(JAVA_TYPES[name])
        }
    }
}
