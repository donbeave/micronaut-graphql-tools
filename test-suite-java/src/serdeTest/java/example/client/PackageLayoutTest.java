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

import example.layout.LayoutAllBooksQuery;
import example.layout.fragment.LayoutBookParts;
import example.layout.mutation.LayoutSignUpMutation;
import example.layout.query.LayoutBooksQuery;
import example.layout.type.SignUpInput;
import example.layout.type.ValidationErrorCode;
import io.micronaut.graphql.tools.client.GraphQLHttpClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * A client of the style APOLLO_LEGACY with the package layout {@code SPLIT} and {@code SOURCE} (#1002): the request classes are in the
 * packages of the directories of their documents, the inputs and enums in {@code type} and the fragments in {@code fragment}, and the
 * calls run against the embedded server.
 */
@MicronautTest
class PackageLayoutTest {

    @Inject
    @GraphQLClient("/")
    GraphQLHttpClient http;

    @Test
    void aQueryWithAFragmentIsReadFromThePackagesOfTheLayout() {
        // tag::query[]
        LayoutBooksQuery.RecentBook book = http.executeBlocking(LayoutBooksQuery.builder().build()).dataOrThrow().recentBooks().get(0);

        LayoutBookParts parts = book.fragments().layoutBookParts();
        assertEquals(book.title(), parts.title());
        assertInstanceOf(LayoutBookParts.class, book);
        // end::query[]
    }

    @Test
    void aMutationWithAnInputAndAnEnumIsCalledFromThePackagesOfTheLayout() {
        // tag::mutation[]
        LayoutSignUpMutation.Data data = http.executeBlocking(LayoutSignUpMutation.builder()
                .input(SignUpInput.builder().username("test").password("secret").firstName("Test").lastName("User").build())
                .build()).dataOrThrow();

        LayoutSignUpMutation.AsValidationError error = assertInstanceOf(LayoutSignUpMutation.AsValidationError.class, data.signUp().error());
        assertEquals(ValidationErrorCode.DUPLICATE, error.validationCode());
        // end::mutation[]
    }

    @Test
    void aDocumentAtTheRootOfTheOperationDirectoryStaysInTheModelPackage() {
        assertFalse(http.executeBlocking(LayoutAllBooksQuery.builder().build()).dataOrThrow().allBooks().isEmpty());
    }
}
