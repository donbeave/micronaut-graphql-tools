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

import io.micronaut.core.annotation.AccessorsStyle
import io.micronaut.core.annotation.Introspected
import io.micronaut.core.annotation.Nullable
import io.micronaut.graphql.tools.codegen.golden.GoldenFiles
import io.micronaut.graphql.tools.codegen.golden.JavaInMemoryCompiler
import spock.lang.Specification
import spock.lang.TempDir

import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path

class ModelBeanSpec extends Specification {

    @TempDir Path dir

    static final String SCHEMA = '''enum Color { RED, GREEN }

interface Node {
  id: ID!
  children: [Node!]!
}

union SearchResult = Product | Folder

"""
An item that is for sale.
"""
type Product implements Node {
  id: ID!
  "The display name."
  name: String!
  nickname: String
  stars: Int!
  active: Boolean!
  maybeStars: Int
  tags: [String!]!
  aliases: [String]
  color: Color!
  oldName: String @deprecated(reason: "Use name.")
  "Has an argument, so a type contract resolves it."
  reviews(first: Int): [Review!]!
  children: [Node!]!
}

type Folder implements Node {
  id: ID!
  children: [Folder!]!
}

type Review {
  body: String!
}

type Query {
  products: [Product!]!
}
'''

    def "the object types are beans that match the golden snapshot and compile with the emitted interfaces"() {
        given:
        def files = generate()

        expect:
        new GoldenFiles().assertMatches('model-bean-java', files)
        new JavaInMemoryCompiler().assertCompiles(files)
    }

    def "a bean is a final introspected class with a private field, a getter and a setter for each property in schema order"() {
        given:
        def product = load().loadClass('com.example.model.Product')

        expect:
        !product.isRecord()
        Modifier.isFinal(product.modifiers)
        product.isAnnotationPresent(Introspected)
        product.declaredFields*.name == ['id', 'name', 'nickname', 'stars', 'active', 'maybeStars', 'tags', 'aliases', 'color', 'oldName',
                'children']
        product.declaredFields.every { Modifier.isPrivate(it.modifiers) }
        product.declaredMethods.findAll { it.name.startsWith('get') }*.name.sort() ==
                ['getActive', 'getAliases', 'getChildren', 'getColor', 'getId', 'getMaybeStars', 'getName', 'getNickname', 'getOldName',
                 'getStars', 'getTags']
        product.declaredMethods.findAll { it.name.startsWith('set') }.size() == 11
    }

    def "a resolver field is absent from the bean"() {
        given:
        def product = load().loadClass('com.example.model.Product')

        expect:
        product.declaredFields.every { it.name != 'reviews' }
        product.declaredMethods.every { !it.name.toLowerCase().contains('reviews') }
        !generate().find { it.path() == 'com/example/model/Product.java' }.content().contains('reviews')
    }

    def "the accessors are typed like the record components and carry the nullable annotation, the deprecation and no serialization annotation"() {
        given:
        def product = load().loadClass('com.example.model.Product')
        def getters = product.declaredMethods.findAll { it.name.startsWith('get') }.collectEntries { [(it.name): it] }

        expect:
        getters.getStars.returnType == int
        getters.getActive.returnType == boolean
        getters.getMaybeStars.returnType == Integer
        getters.getName.returnType == String
        getters.getNickname.annotatedReturnType.isAnnotationPresent(Nullable)
        getters.getMaybeStars.annotatedReturnType.isAnnotationPresent(Nullable)
        !getters.getName.annotatedReturnType.isAnnotationPresent(Nullable)
        getters.getOldName.isAnnotationPresent(Deprecated)
        product.getDeclaredMethod('setOldName', String).isAnnotationPresent(Deprecated)
        product.declaredFields.find { it.name == 'nickname' }.annotatedType.isAnnotationPresent(Nullable)
        product.annotations*.annotationType()*.name.every { !it.toLowerCase().contains('serde') && !it.contains('jackson') }
    }

    def "a bean implements its interfaces and unions, and the interface accessors are getters with no accessor style"() {
        given:
        def loader = load()
        def product = loader.loadClass('com.example.model.Product')
        def node = loader.loadClass('com.example.model.Node')

        expect:
        product.interfaces*.simpleName as Set == ['Node', 'SearchResult'] as Set
        node.isSealed()
        node.permittedSubclasses*.simpleName as Set == ['Product', 'Folder'] as Set
        node.declaredMethods*.name as Set == ['getId', 'getChildren'] as Set
        !node.isAnnotationPresent(AccessorsStyle)
    }

    def "equals, hashCode and toString follow the properties and the setters change the state"() {
        given:
        def loader = load()
        def folder = loader.loadClass('com.example.model.Folder')
        def one = folder.getConstructor().newInstance()
        def two = folder.getConstructor().newInstance()

        when:
        one.setId('f1')
        two.setId('f1')

        then:
        one == two
        one.hashCode() == two.hashCode()
        one.toString() == 'Folder{id=f1, children=null}'
        one.getId() == 'f1'

        when:
        two.setId('f2')

        then:
        one != two
    }

    def "the output is deterministic and an input is still a record"() {
        given:
        def files = generate('input Filter { name: String }\n' + SCHEMA)

        expect:
        files == generate('input Filter { name: String }\n' + SCHEMA)
        load(files).loadClass('com.example.model.Filter').isRecord()
    }

    private ClassLoader load(List<GeneratedFile> files = generate()) {
        new JavaInMemoryCompiler().load(files)
    }

    private List<GeneratedFile> generate(String schema = SCHEMA) {
        Path file = Files.writeString(dir.resolve('schema.graphqls'), schema)
        def result = GraphQLCodeGenerator.builder().withSchemaFiles(file).withOutputDirectory(dir.resolve('out'))
                .withOptions(Options.builder().packageName('com.example').modelStyle(ModelStyle.BEAN).build()).build().generate()
        assert result.diagnostics().findAll { it.severity() == Diagnostic.Severity.ERROR }.isEmpty()
        result.files()
    }
}
