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
package io.micronaut.graphql.tools.internal

import graphql.introspection.IntrospectionResultToSchema
import graphql.schema.GraphQLSchema
import graphql.schema.idl.RuntimeWiring
import graphql.schema.idl.SchemaGenerator
import graphql.schema.idl.SchemaParser
import graphql.schema.idl.TypeDefinitionRegistry
import io.micronaut.json.JsonMapper
import spock.lang.Specification
import spock.lang.TempDir

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

class SchemaExportSpec extends Specification {

    private static final String FIRST_SCHEMA = '''
        directive @mark(note: String) on OBJECT

        type Query @mark(note: "root") {
          z: String
          a: String
        }

        type Zulu {
          id: ID!
        }

        type Alpha {
          id: ID!
        }
    '''

    private static final String REORDERED_SCHEMA = '''
        type Alpha {
          id: ID!
        }

        type Zulu {
          id: ID!
        }

        type Query @mark(note: "root") {
          a: String
          z: String
        }

        directive @mark(note: String) on OBJECT
    '''

    @TempDir
    Path outputDirectory

    def "writes stable SDL and introspection JSON with directive definitions and applications"() {
        given:
        JsonMapper mapper = jsonMapper()
        GraphQLSchema firstSchema = schema(FIRST_SCHEMA)
        GraphQLSchema reorderedSchema = schema(REORDERED_SCHEMA)

        when:
        SchemaExport.write(firstSchema, mapper, outputDirectory)
        String firstSdl = Files.readString(outputDirectory.resolve(SchemaExport.SDL_FILE))
        String firstJson = Files.readString(outputDirectory.resolve(SchemaExport.INTROSPECTION_JSON_FILE))
        Path reorderedDirectory = outputDirectory.resolve("reordered")
        SchemaExport.write(reorderedSchema, mapper, reorderedDirectory)
        String reorderedSdl = Files.readString(reorderedDirectory.resolve(SchemaExport.SDL_FILE))
        String reorderedJson = Files.readString(reorderedDirectory.resolve(SchemaExport.INTROSPECTION_JSON_FILE))

        then:
        firstSdl == reorderedSdl
        firstJson == reorderedJson
        firstSdl.contains('directive @mark(note: String) on OBJECT')
        firstSdl.contains('type Query @mark(note : "root")')
        firstSdl.indexOf('type Alpha') < firstSdl.indexOf('type Zulu')
        firstSdl.indexOf('  a: String') < firstSdl.indexOf('  z: String')
        Files.isRegularFile(outputDirectory.resolve(SchemaExport.SDL_FILE))
        Files.isRegularFile(outputDirectory.resolve(SchemaExport.INTROSPECTION_JSON_FILE))
    }

    def "graphql-java can load the exported introspection result"() {
        given:
        JsonMapper mapper = jsonMapper()
        SchemaExportDocuments documents = SchemaExport.render(schema(FIRST_SCHEMA), mapper)
        Object parsed = new groovy.json.JsonSlurper().parseText(documents.introspectionJson())
        assert parsed instanceof Map
        Map<String, Object> result = parsed as Map<String, Object>
        Map<String, Object> introspection = result.get("data") as Map<String, Object>

        when:
        def document = new IntrospectionResultToSchema().createSchemaDefinition(introspection)
        GraphQLSchema loaded = new SchemaGenerator().makeExecutableSchema(new SchemaParser().buildRegistry(document),
                RuntimeWiring.newRuntimeWiring().build())

        then:
        loaded.getType("Alpha") != null
        loaded.getType("Zulu") != null
        loaded.getDirective("mark") != null
        loaded.getQueryType().getFieldDefinition("a") != null
        loaded.getQueryType().getFieldDefinition("z") != null
    }

    def "reports a blocked export while clearing the other owned file and preserving unrelated content"() {
        given:
        Path blocked = outputDirectory.resolve(SchemaExport.SDL_FILE)
        Files.createDirectory(blocked)
        Files.writeString(blocked.resolve('keep.txt'), 'blocking content')
        Path staleIntrospection = outputDirectory.resolve(SchemaExport.INTROSPECTION_JSON_FILE)
        Files.writeString(staleIntrospection, 'stale introspection')
        Path unrelated = outputDirectory.resolve('unrelated.txt')
        Files.writeString(unrelated, 'unrelated content')

        when:
        SchemaExport.write(schema(FIRST_SCHEMA), jsonMapper(), outputDirectory)

        then:
        IOException failure = thrown()
        failure.message.contains(blocked.toString())
        Files.isDirectory(blocked)
        Files.readString(blocked.resolve('keep.txt')) == 'blocking content'
        !Files.exists(staleIntrospection)
        Files.readString(unrelated) == 'unrelated content'
    }

    private static GraphQLSchema schema(String sdl) {
        TypeDefinitionRegistry registry = new SchemaParser().parse(sdl)
        new SchemaGenerator().makeExecutableSchema(registry, RuntimeWiring.newRuntimeWiring().build())
    }

    private JsonMapper jsonMapper() {
        JsonMapper mapper = Stub()
        mapper.writeValueAsString(_ as Object) >> { List<Object> arguments -> groovy.json.JsonOutput.toJson(arguments.get(0)) }
        mapper
    }

    void "introspection export works when request introspection is disabled"() {
        given:
        GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(
                new SchemaParser().parse('type Query { a: String }'), RuntimeWiring.newRuntimeWiring().build())
        GraphQLSchema protectedSchema = schema.transform { builder ->
            builder.codeRegistry(schema.codeRegistry.transform { registry ->
                registry.fieldVisibility(graphql.schema.visibility.NoIntrospectionGraphqlFieldVisibility.NO_INTROSPECTION_FIELD_VISIBILITY)
            })
        }

        when:
        SchemaExportDocuments documents = SchemaExport.render(protectedSchema, jsonMapper())

        then:
        documents.introspectionJson().contains('"__schema"')
        documents.sdl().contains('type Query')
    }

    void "an application field visibility still applies to the export"() {
        given:
        GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(
                new SchemaParser().parse('type Query { shown: String hidden: String }'), RuntimeWiring.newRuntimeWiring().build())
        GraphQLSchema restricted = schema.transform { builder ->
            builder.codeRegistry(schema.codeRegistry.transform { registry ->
                registry.fieldVisibility(graphql.schema.visibility.BlockedFields.newBlock().addPattern('Query.hidden').build())
            })
        }

        when:
        SchemaExportDocuments documents = SchemaExport.render(restricted, jsonMapper())

        then:
        documents.introspectionJson().contains('"shown"')
        !documents.introspectionJson().contains('"hidden"')
    }
}
