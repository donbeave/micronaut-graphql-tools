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

import io.micronaut.graphql.tools.codegen.GraphQLCodeGenerator
import io.micronaut.graphql.tools.codegen.Options
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class CodegenVersionFileSpec extends Specification {

    @TempDir Path dir

    def "the file stamps the version of the build that produced the generator"() {
        given:
        def properties = new Properties()
        properties.load(new StringReader(CodegenVersionFile.of().content()))

        expect:
        CodegenVersionFile.PATH == 'META-INF/micronaut-graphql-tools/codegen.properties'
        CodegenVersionFile.version() == System.getProperty('codegen.version')
        properties.getProperty('version') == CodegenVersionFile.version()
        CodegenVersionFile.of('1.2.3').content() == '# The version of the generator that wrote the code of this module.\nversion=1.2.3\n'
    }

    def "every successful run writes the stamp as a resource, and an invalid run writes none"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), 'type Query { hello: String }')

        when:
        def ok = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(Options.builder().packageName('p').build()).build().generate()
        def failed = GraphQLCodeGenerator.builder().withSchemaFiles(dir.resolve('missing.graphqls')).withOutputDirectory(dir.resolve('out'))
                .withOptions(Options.builder().packageName('p').build()).build().generate()

        then:
        ok.files().find { it.path() == CodegenVersionFile.PATH }.isResource()
        ok.files().findAll { it.isResource() }*.path() == [CodegenVersionFile.PATH]
        failed.files().empty
    }
}
