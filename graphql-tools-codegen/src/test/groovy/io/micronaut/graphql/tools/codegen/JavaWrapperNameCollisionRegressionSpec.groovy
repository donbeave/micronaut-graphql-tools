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
import javax.annotation.processing.SupportedAnnotationTypes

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

    def "an import-looking line in a model annotation text block is retained"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
type Holder { name: String }
type Query { holder: Holder }
''')
        def options = Options.builder().packageName('com.example').language(Language.JAVA)
                .modelAnnotations(['javax.annotation.processing.SupportedAnnotationTypes("""\nimport java.lang.String;\n""")']).build()

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()

        then:
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty
        def loader = new JavaInMemoryCompiler().load(result.files())
        def holder = loader.loadClass('com.example.model.Holder')
        holder.recordComponents.find { it.name == 'name' }.type == String
        holder.getAnnotation(SupportedAnnotationTypes).value().toList() == ['import java.lang.String;\n']
    }

    def "an explicit java.lang.Integer import does not rebind a model annotation class value"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
type Integer { label: String! }
type Holder { count: Int }
type Query { holder: Holder }
''')
        def options = Options.builder().packageName('com.example').language(Language.JAVA)
                .modelAnnotations(['com.example.Note(Integer.class)']).build()
        def note = new GeneratedFile('com/example/Note.java', '''
package com.example;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
@Retention(RetentionPolicy.RUNTIME)
public @interface Note { Class<?> value(); }
''')

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()

        then:
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty
        def loader = new JavaInMemoryCompiler().load(result.files() + [note])
        def noteType = loader.loadClass('com.example.Note')
        def integer = loader.loadClass('com.example.model.Integer')
        def holder = loader.loadClass('com.example.model.Holder')
        holder.recordComponents.find { it.name == 'count' }.type == java.lang.Integer
        holder.getAnnotation(noteType).value() == integer
    }

    def "a resolver in the generated Integer package keeps boxed Int types platform types"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
type Integer { label: String! }
type Query { count(value: Int): Int }
''')
        def options = Options.builder().packageName('com.example').modelPackage('com.example.model').resolverPackage('com.example.model')
                .language(Language.JAVA).build()

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()

        then:
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty
        def loader = new JavaInMemoryCompiler().load(result.files())
        def resolver = loader.loadClass('com.example.model.CountQueryResolver')
        def count = resolver.declaredMethods.find { it.name == 'count' }
        count.parameterTypes.toList() == [java.lang.Integer]
        count.returnType == java.lang.Integer
    }

    def "a mapped nested java.lang type stays qualified when its leaf is generated"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
scalar ThreadState
type State { threadState: ThreadState }
type Query { state: State }
''')
        def options = Options.builder().packageName('com.example').language(Language.JAVA)
                .typeMappings([ThreadState: 'java.lang.Thread.State']).build()

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()

        then:
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty
        def loader = new JavaInMemoryCompiler().load(result.files())
        loader.loadClass('com.example.model.State').recordComponents.find { it.name == 'threadState' }.type == java.lang.Thread.State
    }

    def "a generated java.lang owner remains the target of an annotation class literal"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
scalar ThreadState
type Thread { state: ThreadState }
type Query { thread: Thread }
''')
        def options = Options.builder().packageName('com.example').language(Language.JAVA)
                .typeMappings([ThreadState: 'java.lang.Thread.State'])
                .modelAnnotations(['com.example.Note(Thread.class)']).build()
        def note = new GeneratedFile('com/example/Note.java', '''
package com.example;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
@Retention(RetentionPolicy.RUNTIME)
public @interface Note { Class<?> value(); }
''')

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()

        then:
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty
        def loader = new JavaInMemoryCompiler().load(result.files() + [note])
        def generatedThread = loader.loadClass('com.example.model.Thread')
        generatedThread.recordComponents.find { it.name == 'state' }.type == java.lang.Thread.State
        generatedThread.getAnnotation(loader.loadClass('com.example.Note')).value() == generatedThread
    }

    def "a generated Integer name does not rebind a mapped application class literal"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
scalar ApplicationInteger
type Integer { label: String! }
type Holder { value: ApplicationInteger }
type Query { holder: Holder }
''')
        def options = Options.builder().packageName('com.example').language(Language.JAVA)
                .typeMappings([ApplicationInteger: 'app.Integer'])
                .modelAnnotations(['demo.Note(Integer.class)']).build()
        def appInteger = new GeneratedFile('app/Integer.java', '''
package app;
public class Integer {}
''')
        def note = new GeneratedFile('demo/Note.java', '''
package demo;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
@Retention(RetentionPolicy.RUNTIME)
public @interface Note { Class<?> value(); }
''')

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()

        then:
        result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.empty
        def loader = new JavaInMemoryCompiler().load(result.files() + [appInteger, note])
        def holder = loader.loadClass('com.example.model.Holder')
        def noteType = loader.loadClass('demo.Note')
        def applicationInteger = loader.loadClass('app.Integer')
        holder.recordComponents.find { it.name == 'value' }.type == applicationInteger
        holder.getAnnotation(noteType).value() == applicationInteger
    }

    def "an unused lowercase directive annotation is reported without resolving it as a Java type"() {
        given:
        def schema = Files.writeString(dir.resolve('schema.graphqls'), '''
type Query { value: String }
''')
        def options = Options.builder().packageName('com.example').language(Language.JAVA)
                .directiveAnnotations([unused: 'com.example.lowercase']).build()

        when:
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(schema).withOutputDirectory(dir.resolve('out'))
                .withOptions(options).build().generate()

        then:
        result.diagnostics().find { it.code() == Diagnostic.UNUSED_DIRECTIVE_ANNOTATION }.optionName() == 'directiveAnnotations.unused'
        !result.files().empty
    }
}
