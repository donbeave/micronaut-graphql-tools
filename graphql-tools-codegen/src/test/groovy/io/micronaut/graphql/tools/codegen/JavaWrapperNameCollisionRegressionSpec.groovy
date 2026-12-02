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

import io.micronaut.graphql.tools.codegen.golden.JavaInMemoryCompiler
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.file.Files
import java.nio.file.Path

class JavaWrapperNameCollisionRegressionSpec extends Specification {

    @TempDir Path dir

    def "a generated Integer type does not replace the java.lang.Integer field wrapper"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
type Integer { label: String! }
type Holder { count: Int }
type Query { holder: Holder }
''')

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(Options.builder().packageName('com.example').language(Language.JAVA).build()).build().generate()

        then:
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty
        def loader = new JavaInMemoryCompiler().load(result.files())
        loader.loadClass('com.example.model.Integer')
        loader.loadClass('com.example.model.Holder').recordComponents.find { it.name == 'count' }.type == java.lang.Integer
    }
}
