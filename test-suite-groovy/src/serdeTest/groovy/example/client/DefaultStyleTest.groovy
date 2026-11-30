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

import example.codegen.current.model.RecentBooks
import example.codegen.current.model.RecentBooksVariables
import example.codegen.current.model.SignUp
import example.codegen.current.model.SignUpInput
import example.codegen.current.model.SignUpSignUpErrorValidationError
import example.codegen.current.model.SignUpVariables
import example.codegen.current.model.ValidationErrorCode
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.InputValue
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification

/**
 * The calls of the migration guide in the default client style: the "before" of the same test in the style APOLLO_LEGACY.
 */
@MicronautTest
class DefaultStyleTest extends Specification {

    @Inject
    @GraphQLClient('/')
    GraphQLHttpClient http

    def 'a mutation takes an input record and the union member is a record'() {
        expect:
        // tag::sign-up[]
        def response = http.executeBlocking(new SignUp(new SignUpVariables(new SignUpInput('test', 'secret', 'Test', 'User'))))

        def payload = response.dataOrThrow()
        payload.error() instanceof SignUpSignUpErrorValidationError
        ((SignUpSignUpErrorValidationError) payload.error()).validationCode() == ValidationErrorCode.DUPLICATE
        payload.error().message() == 'User with username test already exists.'
        payload.error().__typename() == 'ValidationError'
        // end::sign-up[]
    }

    def 'a variable that may be left out is an input value'() {
        expect:
        // tag::presence[]
        def byDefault = http.executeBlocking(new RecentBooks(new RecentBooksVariables(InputValue.omitted()))).dataOrThrow()
        def unlimited = http.executeBlocking(new RecentBooks(new RecentBooksVariables(InputValue.nullValue()))).dataOrThrow()
        def two = http.executeBlocking(new RecentBooks(new RecentBooksVariables(InputValue.of(2)))).dataOrThrow()

        byDefault.size() == 3
        unlimited.size() == 5
        two.size() == 2
        // end::presence[]
    }
}
