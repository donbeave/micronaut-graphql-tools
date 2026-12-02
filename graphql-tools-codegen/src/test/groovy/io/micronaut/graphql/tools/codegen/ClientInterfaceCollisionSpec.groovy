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

import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class ClientInterfaceCollisionSpec extends Specification {

    @TempDir Path dir

    def "reports when the client interface and an operation request share an output path"() {
        when:
        def result = generate(true, 'com.example')

        then:
        result.diagnostics().findAll { it.isError() }*.code() == [Diagnostic.NAME_COLLISION]
        result.files().empty
        result.diagnostics().find { it.isError() }.message().contains('com.example.Client')
        result.diagnostics().find { it.isError() }.message().contains('client interface')
    }

    def "allows an operation request and client interface with the same simple name in separate packages"() {
        when:
        def result = generate(true)

        then:
        result.diagnostics().findAll { it.isError() }.empty
        result.files().count { it.path() == 'com/example/Client.java' } == 1
        result.files().count { it.path() == 'com/example/model/Client.java' } == 1
    }

    def "does not reserve an interface path when interface generation is disabled"() {
        when:
        def result = generate(false, 'com.example')

        then:
        result.diagnostics().findAll { it.isError() }.empty
        result.files().count { it.path() == 'com/example/Client.java' } == 1
    }

    private GenerationResult generate(boolean generateInterface, String modelPackage = null) {
        Path schema = Files.writeString(dir.resolve('schema.graphqls'), 'type Query { hello: String }')
        Path operation = Files.writeString(dir.resolve('client.graphql'), 'query Client { hello }')
        def builder = Options.builder().mode(Mode.CLIENT).packageName('com.example').generateInterface(generateInterface)
        if (modelPackage != null) {
            builder.modelPackage(modelPackage)
        }
        GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOperationFiles(operation).withOutputDirectory(dir.resolve('out'))
                .withOptions(builder.build()).build().generate()
    }
}
