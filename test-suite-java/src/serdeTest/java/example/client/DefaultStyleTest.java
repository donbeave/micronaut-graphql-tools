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
package example.client;

import example.codegen.current.model.RecentBooks;
import example.codegen.current.model.RecentBooksRecentBooks;
import example.codegen.current.model.RecentBooksVariables;
import example.codegen.current.model.SignUp;
import example.codegen.current.model.SignUpInput;
import example.codegen.current.model.SignUpSignUp;
import example.codegen.current.model.SignUpSignUpErrorValidationError;
import example.codegen.current.model.SignUpVariables;
import example.codegen.current.model.ValidationErrorCode;
import io.micronaut.graphql.tools.client.GraphQLHttpClient;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * The calls of the migration guide in the default client style: the "before" of the same test in the style APOLLO_LEGACY.
 */
@MicronautTest
class DefaultStyleTest {

    @Inject
    @GraphQLClient("/")
    GraphQLHttpClient http;

    @Test
    void aMutationTakesAnInputRecordAndTheUnionMemberIsARecord() {
        // tag::sign-up[]
        GraphQLResponse<SignUpSignUp> response = http.executeBlocking(
                new SignUp(new SignUpVariables(new SignUpInput("test", "secret", "Test", "User"))));

        SignUpSignUp payload = response.dataOrThrow();
        SignUpSignUpErrorValidationError error = assertInstanceOf(SignUpSignUpErrorValidationError.class, payload.error());
        assertEquals(ValidationErrorCode.DUPLICATE, error.validationCode());
        assertEquals("User with username test already exists.", error.message());
        assertEquals("ValidationError", error.__typename());
        // end::sign-up[]
    }

    @Test
    void aVariableThatMayBeLeftOutIsAnInputValue() {
        // tag::presence[]
        List<RecentBooksRecentBooks> byDefault = http.executeBlocking(new RecentBooks(new RecentBooksVariables(InputValue.omitted()))).dataOrThrow();
        List<RecentBooksRecentBooks> unlimited = http.executeBlocking(new RecentBooks(new RecentBooksVariables(InputValue.nullValue()))).dataOrThrow();
        List<RecentBooksRecentBooks> two = http.executeBlocking(new RecentBooks(new RecentBooksVariables(InputValue.of(2)))).dataOrThrow();

        assertEquals(3, byDefault.size());
        assertEquals(5, unlimited.size());
        assertEquals(2, two.size());
        // end::presence[]
    }

}
