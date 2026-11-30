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
package example.client

import example.layout.LayoutAllBooksQuery
import example.layout.fragment.LayoutBookParts
import example.layout.mutation.LayoutSignUpMutation
import example.layout.query.LayoutBooksQuery
import example.layout.type.SignUpInput
import example.layout.type.ValidationErrorCode
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification

/**
 * A client of the style APOLLO_LEGACY with the package layout SPLIT and SOURCE (#1002), called from Groovy: the request classes are in the
 * packages of the directories of their documents, the inputs and enums in type and the fragments in fragment.
 */
@MicronautTest
class PackageLayoutTest extends Specification {

    @Inject
    @GraphQLClient('/')
    GraphQLHttpClient http

    def 'a query with a fragment is read from the packages of the layout'() {
        when:
        // tag::query[]
        def book = http.executeBlocking(LayoutBooksQuery.builder().build()).dataOrThrow().recentBooks()[0]
        LayoutBookParts parts = book.fragments().layoutBookParts()
        // end::query[]

        then:
        book.title() == parts.title()
        book instanceof LayoutBookParts
    }

    def 'a mutation with an input and an enum is called from the packages of the layout'() {
        when:
        // tag::mutation[]
        def data = http.executeBlocking(LayoutSignUpMutation.builder()
                .input(SignUpInput.builder().username('test').password('secret').firstName('Test').lastName('User').build())
                .build()).dataOrThrow()
        // end::mutation[]

        then:
        data.signUp().error() instanceof LayoutSignUpMutation.AsValidationError
        data.signUp().error().validationCode() == ValidationErrorCode.DUPLICATE
    }

    def 'a document at the root of the operation directory stays in the model package'() {
        expect:
        !http.executeBlocking(LayoutAllBooksQuery.builder().build()).dataOrThrow().allBooks().isEmpty()
    }
}
