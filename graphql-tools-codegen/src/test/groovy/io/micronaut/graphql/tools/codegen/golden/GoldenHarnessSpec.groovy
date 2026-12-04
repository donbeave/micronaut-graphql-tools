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
package io.micronaut.graphql.tools.codegen.golden

import io.micronaut.graphql.tools.codegen.Emitter
import io.micronaut.graphql.tools.codegen.GraphQLCodeGenerator
import io.micronaut.graphql.tools.codegen.GeneratedFile
import io.micronaut.graphql.tools.codegen.Language
import io.micronaut.graphql.tools.codegen.Options
import io.micronaut.graphql.tools.codegen.ir.Ir
import spock.lang.Specification
import spock.lang.TempDir

import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.Path

class GoldenHarnessSpec extends Specification {

    @TempDir
    Path dir

    static final List<GeneratedFile> JAVA = [
            new GeneratedFile('com/example/Pet.java', 'package com.example;\n\npublic record Pet(String name) {\n}\n'),
            new GeneratedFile('com/example/Owner.java', 'package com.example;\n\npublic record Owner(Pet pet) {\n}\n')
    ]

    static final List<GeneratedFile> GROOVY = [
            new GeneratedFile('com/example/Pet.groovy', 'package com.example\n\n@groovy.transform.CompileStatic\nclass Pet {\n    String name\n}\n')
    ]

    def "the checked-in snapshots of the sample cases match and compile"() {
        expect:
        new GoldenFiles().assertMatches('sample-java', JAVA)
        new GoldenFiles().assertMatches('sample-groovy', GROOVY)
        new JavaInMemoryCompiler().assertCompiles(JAVA)
        new GroovyInMemoryCompiler().assertCompiles(GROOVY)
    }

    def "a changed output fails with a readable diff and an update rewrites the snapshot"() {
        given:
        def golden = new GoldenFiles(dir, false)
        def changed = [new GeneratedFile('A.java', 'class A {\n    int x;\n    int y;\n}\n')]
        new GoldenFiles(dir, true).assertMatches('c', [new GeneratedFile('A.java', 'class A {\n    int x;\n}\n')])

        when:
        golden.assertMatches('c', changed)

        then:
        def e = thrown(AssertionError)
        e.message.contains('-PupdateGolden')
        e.message.contains('Changed file A.java')
        e.message.contains('+     int y;')

        when:
        new GoldenFiles(dir, true).assertMatches('c', changed)
        golden.assertMatches('c', changed)

        then:
        noExceptionThrown()
        Files.readString(dir.resolve('c/A.java')) == changed[0].content()
    }

    def "a missing and an unexpected file fail"() {
        given:
        new GoldenFiles(dir, true).assertMatches('c', [new GeneratedFile('A.java', 'a\n')])

        when:
        new GoldenFiles(dir, false).assertMatches('c', [new GeneratedFile('B.java', 'b\n')])

        then:
        def e = thrown(AssertionError)
        e.message.contains('Missing generated file A.java')
        e.message.contains('Unexpected generated file B.java')
    }

    def "an update removes the snapshot of a file that is not generated any more"() {
        given:
        new GoldenFiles(dir, true).assertMatches('c', [new GeneratedFile('A.java', 'a\n'), new GeneratedFile('p/B.java', 'b\n')])

        when:
        new GoldenFiles(dir, true).assertMatches('c', [new GeneratedFile('A.java', 'a\n')])

        then:
        !Files.exists(dir.resolve('c/p/B.java'))
        Files.exists(dir.resolve('c/A.java'))
    }

    def "an IR text is a snapshot like any other file"() {
        when:
        new GoldenFiles(dir, true).assertText('ir', 'schema.txt', 'type Pet\n')
        new GoldenFiles(dir, false).assertText('ir', 'schema.txt', 'type Pet\n')
        new GoldenFiles(dir, false).assertText('ir', 'schema.txt', 'type Dog\n')

        then:
        thrown(AssertionError)
    }

    def "a deliberately broken snapshot fails the compile check"() {
        given:
        def brokenJava = [new GeneratedFile('com/example/Pet.java', 'package com.example;\npublic record Pet(Strin name) {}\n')]
        def brokenGroovy = [new GeneratedFile('com/example/Pet.groovy', 'package com.example\nclass Pet {\n')]

        when:
        new JavaInMemoryCompiler().assertCompiles(brokenJava)

        then:
        def e = thrown(AssertionError)
        e.message.contains('Pet.java:2')

        when:
        new GroovyInMemoryCompiler().assertCompiles(brokenGroovy)

        then:
        thrown(AssertionError)
    }

    def "Groovy sources compile to Java 17 bytecode"() {
        when:
        def pet = new GroovyInMemoryCompiler().compileToClasses(GROOVY).get('com.example.Pet')

        then:
        ByteBuffer.wrap(pet, 6, 2).getShort() == 61
    }

    def "an empty Java source set compiles successfully"() {
        expect:
        new JavaInMemoryCompiler().compile([]).empty
        new JavaInMemoryCompiler().compile([new GeneratedFile('META-INF/schema.graphqls', 'type Query { value: String }')]).empty
    }

    def "the output must be identical across runs and schema orders"() {
        given:
        def files = ['a', 'b', 'c'].collect { Files.writeString(dir.resolve("${it}.graphqls"), it) }

        expect:
        Determinism.assertDeterministic(files) { order -> order.collect { new GeneratedFile(it.fileName.toString() + '.txt', 'x\n') }.sort { it.path() } }

        when:
        Determinism.assertDeterministic(files) { order -> order.collect { new GeneratedFile(it.fileName.toString() + '.txt', 'x\n') } }

        then:
        thrown(AssertionError)

        when:
        def counter = 0
        Determinism.assertDeterministic(files) { order -> [new GeneratedFile('A.txt', "${counter++}\n")] }

        then:
        thrown(AssertionError)
    }

    def "carriage returns, timestamps and a dated @Generated are rejected"() {
        when:
        Determinism.assertContent([new GeneratedFile('A.java', content)])

        then:
        thrown(AssertionError)

        where:
        content << ['a\r\nb\n', '// 2026-01-02T03:04:05Z\n', 'build_2026-01-02T03:04:05Z\n',
                    '@Generated(value = "x", date = "y")\nclass A {}\n']
    }

    def "a timestamp from the schema is allowed in generated output"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schemaText = 'type Query { color: Color }\n"""Launch window ' + timestamp + '"""\nenum Color { RED }\n'
        def schema = Files.writeString(dir.resolve('timestamp.graphqls'), schemaText)
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }
        def generated = generator([schema])

        expect:
        generated.any { it.content().contains(timestamp) }
        Determinism.assertDeterministic([schema], generator)
    }

    def "a timestamp encoded with GraphQL unicode escapes is allowed in generated output"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def encodedTimestamp = timestamp.toCharArray().collect { char character ->
            '\\' + 'u' + String.format('%04x', (int) character)
        }.join()
        def schema = Files.writeString(dir.resolve('escaped-timestamp.graphqls'),
                'type Query { color: Color }\n"Launch window ' + encodedTimestamp + '"\nenum Color { RED }\n')
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }

        expect:
        generator([schema]).any { it.content().contains(timestamp) }
        Determinism.assertDeterministic([schema], generator)
    }

    def "multiline schema descriptions with timestamps remain allowed"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schemaText = 'type Query { color: Color }\n' +
                '"""Color selection\n\nRelease window ' + timestamp + '"""\n' +
                'enum Color {\n  """Red value\n\nAvailable until ' + timestamp + '"""\n  RED\n}\n'
        def schema = Files.writeString(dir.resolve('multiline-timestamp.graphqls'), schemaText)
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }

        expect:
        generator([schema]).any { it.content().contains(timestamp) }
        Determinism.assertDeterministic([schema], generator)
    }

    def "a timestamp in a line comment is allowed when comments are descriptions"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('comment-timestamp.graphqls'),
                'type Query { color: Color }\n# Release window ' + timestamp + '\nenum Color { RED }\n')
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').commentsAsDescriptions(true).build())
                    .build().generate().files()
        }

        expect:
        generator([schema]).any { it.content().contains(timestamp) }
        Determinism.assertDeterministic([schema], true, generator)
    }

    def "a mapped directive string is allowed only inside its emitted annotation"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('annotation-timestamp.graphqls'),
                'directive @buildInfo(value: String!) on ENUM\n' +
                'type Query { color: Color }\n' +
                'enum Color @buildInfo(value: "' + timestamp + '") { RED }\n')
        def options = Options.builder().packageName('com.example')
                .directiveAnnotations([buildInfo: 'com.example.BuildInfo("{{value}}")']).build()
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(options).build().generate().files()
        }

        expect:
        generator([schema]).any { it.content().contains("@BuildInfo(\"${timestamp}\")") }
        Determinism.assertDeterministic([schema], options, generator)
    }

    def "a mapped directive value containing a string list remains allowed"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('annotation-list-timestamp.graphqls'),
                'directive @buildInfo(values: [String!]!) on ENUM\n' +
                'type Query { color: Color }\n' +
                'enum Color @buildInfo(values: ["' + timestamp + '"]) { RED }\n')
        def options = Options.builder().packageName('com.example')
                .directiveAnnotations([buildInfo: 'com.example.BuildInfo("{{values}}")']).build()
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(options).build().generate().files()
        }

        expect:
        generator([schema]).any { it.content().contains(timestamp) }
        Determinism.assertDeterministic([schema], options, generator)
    }

    def "repeated directive placeholders allow one generated timestamp per use"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('repeated-annotation-timestamp.graphqls'),
                'directive @buildInfo(value: String!) on ENUM\n' +
                'type Query { color: Color }\n' +
                'enum Color @buildInfo(value: "' + timestamp + '") { RED }\n')
        def options = Options.builder().packageName('com.example')
                .directiveAnnotations([buildInfo: 'com.example.BuildInfo("{{value}}", note = "{{value}}")']).build()
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(options).build().generate().files()
        }

        when:
        def generated = generator([schema]).find { it.path().endsWith('Color.java') }

        then:
        generated.content().split(java.util.regex.Pattern.quote(timestamp), -1).length - 1 == 2
        noExceptionThrown()

        when:
        Determinism.assertDeterministic([schema], options, generator)

        then:
        noExceptionThrown()
    }

    def "a mapped directive rejects a timestamp beyond its placeholder multiplicity"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('injected-annotation-timestamp.graphqls'),
                'directive @buildInfo(value: String!) on ENUM\n' +
                'type Query { color: Color }\n' +
                'enum Color @buildInfo(value: "' + timestamp + '") { RED }\n')
        def options = Options.builder().packageName('com.example')
                .directiveAnnotations([buildInfo: 'com.example.BuildInfo("{{value}}", note = "{{value}}")']).build()
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(options).build().generate().files()
        }

        when:
        Determinism.assertDeterministic([schema], options) { order ->
            generator(order).collect { GeneratedFile file ->
                new GeneratedFile(file.path(), file.content().replace('@BuildInfo(',
                        "@BuildInfo(extra = \"${timestamp}\", "))
            }
        }

        then:
        thrown(AssertionError)
    }

    def "timestamps in deprecation and input field documentation remain allowed"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('tagged-timestamp.graphqls'),
                'type Query { color(filter: Filter): Color }\n' +
                'enum Color { RED OLD @deprecated(reason: "Expires ' + timestamp + '") }\n' +
                'input Filter { "Filter updated ' + timestamp + '" value: String }\n')
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }

        expect:
        generator([schema]).count { it.content().contains(timestamp) } >= 2
        Determinism.assertDeterministic([schema], generator)
    }

    def "a schema timestamp does not allow a generated timestamp elsewhere"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('timestamp.graphqls'),
                'type Query { color: Color }\n"Launch window ' + timestamp + '"\nenum Color { RED }\n')
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }

        when:
        Determinism.assertDeterministic([schema]) { order ->
            generator(order) + [new GeneratedFile('Generated.txt', "// generated at ${timestamp}\n")]
        }

        then:
        thrown(AssertionError)
    }

    def "an un-emitted SDL string literal does not allow a generated timestamp"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('un-emitted-literal.graphqls'),
                'directive @buildInfo(value: String!) on ENUM\n' +
                'type Query { color: Color }\n' +
                'enum Color @buildInfo(value: "' + timestamp + '") { RED }\n')
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }
        assert generator([schema]).every { !it.content().contains(timestamp) }

        when:
        Determinism.assertDeterministic([schema]) { order ->
            generator(order) + [new GeneratedFile('Generated.java',
                    "class Generated { static final String time = \"${timestamp}\"; }\n")]
        }

        then:
        thrown(AssertionError)
    }

    def "an unused SDL comment does not allow a generated documentation timestamp"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('unused-comment.graphqls'),
                '# Build time ' + timestamp + '\ntype Query { value: String }\n')
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }

        when:
        Determinism.assertDeterministic([schema]) { order ->
            generator(order) + [new GeneratedFile('Generated.txt', "/**\n * Build time ${timestamp}\n */\n")]
        }

        then:
        thrown(AssertionError)
    }

    def "a schema description does not allow a timestamp before another declaration"() {
        given:
        def timestamp = '2026-12-24T10:15'
        def schema = Files.writeString(dir.resolve('matched-description.graphqls'),
                'type Query { color: Color }\n"Release window ' + timestamp + '"\nenum Color { RED }\n')
        def generator = { List<Path> order ->
            GraphQLCodeGenerator.builder().withSchemaFiles(order).withOutputDirectory(dir.resolve('out'))
                    .withOptions(Options.builder().packageName('com.example').build()).build().generate().files()
        }

        when:
        Determinism.assertDeterministic([schema]) { order ->
            generator(order) + [new GeneratedFile('Unrelated.java',
                    "/**\n * Release window ${timestamp}\n */\nclass Unrelated {}\n")]
        }

        then:
        thrown(AssertionError)
    }

    def "nondeterminism is detected when the generator reuses its result list"() {
        given:
        def files = ['a', 'b'].collect { Files.writeString(dir.resolve("${it}.graphqls"), it) }
        def shared = []
        def run = 0

        when:
        Determinism.assertDeterministic(files) { order ->
            shared.clear()
            shared.add(new GeneratedFile('A.txt', "${run++}\n"))
            shared
        }

        then:
        thrown(AssertionError)
    }

    def "an unsafe generated path cannot delete or partially refresh a case"() {
        given:
        def original = new GeneratedFile('sentinel.txt', 'preserve me\n')
        new GoldenFiles(dir, true).assertMatches('c', [original])
        def caseDir = dir.resolve('c')
        def invalidPath = badPath == 'absolute' ? dir.resolve('outside.txt').toString() : 'z/../../outside.txt'

        when:
        new GoldenFiles(dir, true).assertMatches('c', [
                new GeneratedFile('new.txt', 'new\n'),
                new GeneratedFile(invalidPath, 'outside\n')
        ])

        then:
        thrown(IllegalArgumentException)
        Files.readString(caseDir.resolve('sentinel.txt')) == original.content()
        !Files.exists(caseDir.resolve('new.txt'))
        !Files.exists(dir.resolve('outside.txt'))

        where:
        badPath << ['relative', 'absolute']
    }

    def "a case name cannot escape the snapshot root"() {
        given:
        def outside = dir.resolve('outside')
        Files.createDirectories(outside)
        def sentinel = Files.writeString(outside.resolve('sentinel.txt'), 'preserve me\n')

        when:
        new GoldenFiles(dir.resolve('snapshots'), true).assertMatches('../outside', [new GeneratedFile('new.txt', 'new\n')])

        then:
        thrown(IllegalArgumentException)
        Files.readString(sentinel) == 'preserve me\n'
        !Files.exists(outside.resolve('new.txt'))
    }

    def "a real nested case directory remains valid"() {
        given:
        def snapshots = dir.resolve('snapshots')
        def generated = new GeneratedFile('A.java', 'class A {}\n')

        when:
        new GoldenFiles(snapshots, true).assertMatches('nested/case', [generated])

        then:
        Files.readString(snapshots.resolve('nested/case/A.java')) == generated.content()
    }

    def "a case path cannot cross a symlink below the snapshot root"() {
        given:
        def snapshots = dir.resolve('snapshots')
        Files.createDirectories(snapshots.resolve('nested'))
        def outside = dir.resolve('outside')
        Files.createDirectories(outside)
        def sentinel = Files.writeString(outside.resolve('sentinel.txt'), 'preserve me\n')
        Files.createSymbolicLink(snapshots.resolve('nested/escape'), outside)

        when:
        new GoldenFiles(snapshots, true).assertMatches('nested/escape/case',
                [new GeneratedFile('new.txt', 'new\n')])

        then:
        thrown(IllegalArgumentException)
        Files.readString(sentinel) == 'preserve me\n'
        !Files.exists(outside.resolve('case'))
        !Files.exists(outside.resolve('new.txt'))
    }

    def "a clean file passes the content rules"() {
        expect:
        Determinism.assertContent([new GeneratedFile('A.java', '@jakarta.annotation.Generated("x")\nclass A {}\n')])
    }

    def "the harness runs any emitter implementation"() {
        given:
        Emitter groovy = new Emitter() {
            @Override
            Language getLanguage() { Language.GROOVY }

            @Override
            List<GeneratedFile> emit(Ir ir, Options options) { GROOVY }
        }

        expect:
        groovy.language == Language.GROOVY
        def files = new GoldenFiles().assertEmits('sample-groovy', groovy, Ir.EMPTY, Options.builder().packageName('com.example').build())
        new GroovyInMemoryCompiler().assertCompiles(files)
    }
}
