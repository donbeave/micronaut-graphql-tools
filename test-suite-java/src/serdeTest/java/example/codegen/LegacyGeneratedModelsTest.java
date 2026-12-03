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
package example.codegen;

import example.codegen.legacy.LegacyClient;
import example.codegen.legacy.model.AllBooksQuery;
import example.codegen.legacy.model.BookBasics;
import example.codegen.legacy.model.BookCard;
import example.codegen.legacy.model.BookFormat;
import example.codegen.legacy.model.BookFormatInput;
import example.codegen.legacy.model.BookWithSellers;
import example.codegen.legacy.model.EchoFormatQuery;
import example.codegen.legacy.model.FormatFields;
import example.codegen.legacy.model.FragmentBooksQuery;
import example.codegen.legacy.model.FragmentClassBooksQuery;
import example.codegen.legacy.model.FragmentClassCardsQuery;
import example.codegen.legacy.model.FragmentClassRecentQuery;
import example.codegen.legacy.model.FragmentClassSignInMutation;
import example.codegen.legacy.model.FragmentOneBookQuery;
import example.codegen.legacy.model.FragmentSignInMutation;
import example.codegen.legacy.model.PartialQuery;
import example.codegen.legacy.model.SecurityErrorCode;
import example.codegen.legacy.model.SignInMutation;
import example.codegen.legacy.model.SignInResult;
import example.codegen.legacyolder.model.SignUpMutation;
import example.codegen.legacyolder.model.ValidationErrorCode;
import io.micronaut.graphql.tools.client.GraphQLHttpClient;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The generated client in the style APOLLO_LEGACY against the embedded server: the result types are nested in the request class, read
 * through accessors, and a union member is tested with instanceof or an exhaustive switch over the sealed interface.
 */
@MicronautTest
class LegacyGeneratedModelsTest {

    @Inject
    LegacyClient client;

    @Inject
    @GraphQLClient("/")
    GraphQLHttpClient http;

    @Test
    void lowercaseSchemaNamesWorkWithCapitalizedModelTypes() {
        BookFormatInput input = BookFormatInput.builder().format("DIGITAL").build();
        EchoFormatQuery.Data data = http.executeBlocking(EchoFormatQuery.builder().input(input).build()).dataOrThrow();

        FormatFields fragment = data.fragments().formatFields();
        assertEquals(BookFormat.DIGITAL, data.echoBookFormat());
        assertEquals(BookFormat.DIGITAL, fragment.echoBookFormat());
    }

    @Test
    void aUnionMemberIsTestedWithInstanceofAndItsEnumHasTheRawValue() {
        SignInMutation.Data data = client.signIn("test", "wrong");

        SignInMutation.SignIn payload = data.signIn();
        if (payload.error() instanceof SignInMutation.AsSecurityError security) {
            assertEquals(SecurityErrorCode.INCORRECT_CREDENTIALS, security.securityCode());
            assertEquals("INCORRECT_CREDENTIALS", security.securityCode().rawValue());
            assertEquals("SecurityError", security.__typename());
            assertTrue(security.message().length() > 0);
        } else {
            throw new AssertionError("expected a SecurityError but got " + payload.error());
        }
        assertNull(payload.data());
        assertEquals("SignInPayload", payload.__typename());
        assertEquals("Mutation", data.__typename());
    }

    @Test
    void anExhaustiveSwitchOverTheSealedInterfaceNeedsNoDefault() {
        SignInMutation.Error error = client.signIn("test", "wrong").signIn().error();

        String description = switch (error) {
            case SignInMutation.AsValidationError validation -> "validation " + validation.validationCode().rawValue();
            case SignInMutation.AsSecurityError security -> "security " + security.securityCode().rawValue();
            case SignInMutation.AsError other -> "other " + other.__typename();
        };

        assertEquals("security INCORRECT_CREDENTIALS", description);
    }

    @Test
    void aSuccessfulReplyHasNoErrorAndTheNestedRecordsHoldTheData() {
        GraphQLResponse<SignInMutation.Data> response = http.executeBlocking(new SignInMutation(new SignInMutation.Variables("test", "test")));

        SignInMutation.SignIn payload = response.dataOrThrow().signIn();
        assertNull(payload.error());
        assertEquals("test", payload.data().username());
        assertEquals("Test", payload.data().firstName());
        assertEquals("User", payload.data().__typename());
        assertEquals(SignInMutation.class, SignInMutation.Data.class.getEnclosingClass());
    }

    @Test
    void aListOfNestedRecordsIsReadThroughAccessors() {
        AllBooksQuery.Data data = client.allBooks();

        assertEquals(5, data.allBooks().size());
        AllBooksQuery.AllBook first = data.allBooks().get(0);
        assertTrue(first.sellers().size() > 0);
        assertEquals("Book", first.__typename());
        assertEquals("BookSeller", first.sellers().get(0).__typename());
    }

    @Test
    void anUnknownEnumValueOfARealReplyIsTheUnknownConstantAndSafeValueOfReadsTheRawValue() {
        GraphQLResponse<SignUpMutation.Data> response = http.executeBlocking(new SignUpMutation(new SignUpMutation.Variables(
                new example.codegen.legacyolder.model.SignUpInput("test", "secret", "Test", "Test"))));

        SignUpMutation.AsValidationError error = assertInstanceOf(SignUpMutation.AsValidationError.class, response.dataOrThrow().signUp().error());
        assertEquals(ValidationErrorCode.$UNKNOWN, error.validationCode());
        assertEquals("$UNKNOWN", error.validationCode().rawValue());
        assertEquals(ValidationErrorCode.NOT_FOUND, ValidationErrorCode.safeValueOf("NOT_FOUND"));
        assertEquals("NOT_FOUND", ValidationErrorCode.NOT_FOUND.rawValue());
        assertEquals(ValidationErrorCode.$UNKNOWN, ValidationErrorCode.safeValueOf("DUPLICATE"));
        assertEquals(ValidationErrorCode.$UNKNOWN, ValidationErrorCode.safeValueOf(null));
    }

    @Test
    void anUnknownTypenameOfARealReplyIsTheRecordOfTheUnion() {
        GraphQLResponse<example.codegen.legacyolder.model.SignInMutation.Data> response = http.executeBlocking(
                new example.codegen.legacyolder.model.SignInMutation(new example.codegen.legacyolder.model.SignInMutation.Variables("test", "wrong")));

        var error = assertInstanceOf(example.codegen.legacyolder.model.SignInMutation.AsError.class, response.dataOrThrow().signIn().error());
        assertEquals("SecurityError", error.__typename());
    }

    @Test
    void aRecordWithOneFragmentReadsItFromTheSameObjectAndKeepsThePlainAccessors() {
        FragmentOneBookQuery.Data data = http.executeBlocking(new FragmentOneBookQuery(new FragmentOneBookQuery.Variables())).dataOrThrow();

        FragmentOneBookQuery.RecentBook book = data.recentBooks().get(0);
        assertEquals(book.title(), book.fragments().bookBasics().title());
        assertEquals(book.id(), book.fragments().bookBasics().id());
        assertEquals(book.year(), book.fragments().bookBasics().year());
        assertTrue(book.title().length() > 0);
    }

    @Test
    void aRecordWithTwoFragmentsHasOneAccessorForEachAndASharedFragmentIsOneType() {
        FragmentBooksQuery.Data data = http.executeBlocking(new FragmentBooksQuery(new FragmentBooksQuery.Variables())).dataOrThrow();

        FragmentBooksQuery.AllBook first = data.allBooks().get(0);
        assertEquals(first.title(), first.fragments().bookBasics().title());
        assertEquals(first.sellers().size(), first.fragments().bookSellers().sellers().size());
        assertEquals(first.sellers().get(0).name(), first.fragments().bookSellers().sellers().get(0).name());
        assertEquals(2, data.recentBooks().size());
        BookBasics shared = data.recentBooks().get(0).fragments().bookBasics();
        assertSame(BookBasics.class, first.fragments().bookBasics().getClass());
        assertSame(BookBasics.class, shared.getClass());
        assertEquals(data.recentBooks().get(0).title(), shared.title());
    }

    private static String describe(BookWithSellers.Seller seller) {
        return seller.name() + ":" + seller.price();
    }

    @Test
    void twoOperationsThatSpreadOneFragmentReturnOneClassAndOneHelperTakesTheValueOfBoth() {
        FragmentClassBooksQuery.Data books = http.executeBlocking(new FragmentClassBooksQuery(new FragmentClassBooksQuery.Variables())).dataOrThrow();
        FragmentClassRecentQuery.Data recent = http.executeBlocking(new FragmentClassRecentQuery(new FragmentClassRecentQuery.Variables())).dataOrThrow();

        FragmentClassBooksQuery.AllBook one = books.allBooks().get(0);
        FragmentClassRecentQuery.RecentBook two = recent.recentBooks().get(0);
        assertSame(BookWithSellers.class, one.fragments().bookWithSellers().getClass());
        assertSame(BookWithSellers.class, two.fragments().bookWithSellers().getClass());
        // the plain accessor of each selection has the nested type of the fragment, so the helper takes it from both operations
        BookWithSellers.Seller fromOne = one.sellers().get(0);
        BookWithSellers.Seller fromTwo = two.sellers().get(0);
        assertEquals(describe(fromOne), describe(one.fragments().bookWithSellers().sellers().get(0)));
        assertEquals(describe(fromTwo), describe(two.fragments().bookWithSellers().sellers().get(0)));
        assertEquals(one.title(), one.fragments().bookWithSellers().title());
        assertTrue(two.label().length() > 0);
    }

    @Test
    void aFragmentSpreadInsideAFragmentAndInsideAListIsReadFromTheSameObject() {
        FragmentClassCardsQuery.Data data = http.executeBlocking(new FragmentClassCardsQuery(new FragmentClassCardsQuery.Variables())).dataOrThrow();

        FragmentClassCardsQuery.RecentBook book = data.recentBooks().get(0);
        BookCard card = book.fragments().bookCard();
        assertEquals(book.year(), card.year());
        BookWithSellers inner = card.fragments().bookWithSellers();
        assertEquals(book.title(), inner.title());
        BookWithSellers.Seller seller = inner.sellers().get(0);
        assertEquals(seller.name(), seller.fragments().sellerParts().name());
        assertEquals(seller.price(), seller.fragments().sellerParts().price());
        assertEquals(book.sellers().get(0).fragments().sellerParts(), seller.fragments().sellerParts());
    }

    @Test
    void aFragmentSpreadInsideAnAbstractSelectionOfAFragmentIsReadByTheMember() {
        FragmentClassSignInMutation.Data data = http.executeBlocking(
                new FragmentClassSignInMutation(new FragmentClassSignInMutation.Variables("test", "wrong"))).dataOrThrow();

        SignInResult result = data.signIn().fragments().signInResult();
        SignInResult.AsSecurityError error = assertInstanceOf(SignInResult.AsSecurityError.class, result.error());
        assertEquals(error.message(), error.fragments().securityBits().message());
        assertEquals("INCORRECT_CREDENTIALS", error.fragments().securityBits().securityCode().rawValue());
        assertSame(SignInResult.AsSecurityError.class, data.signIn().error().getClass());
    }

    @Test
    void aFragmentOnAUnionMemberIsHeldByTheRecordOfTheMember() {
        FragmentSignInMutation.Data data = http.executeBlocking(new FragmentSignInMutation(new FragmentSignInMutation.Variables("test", "wrong")))
                .dataOrThrow();

        FragmentSignInMutation.AsSecurityError error = assertInstanceOf(FragmentSignInMutation.AsSecurityError.class, data.signIn().error());
        assertEquals(error.message(), error.fragments().securityBits().message());
        assertEquals(error.securityCode(), error.fragments().securityBits().securityCode());
        assertEquals("INCORRECT_CREDENTIALS", error.fragments().securityBits().securityCode().rawValue());
    }

    @Test
    void partialDataHasNullComponentsAndTheErrorsList() {
        GraphQLResponse<PartialQuery.Data> response = http.executeBlocking(new PartialQuery(new PartialQuery.Variables()));

        assertEquals("unreliable", response.errors().get(0).path().get(0));
        assertNull(response.data().unreliable());
        assertTrue(response.data().introduced().length() > 0);
        assertEquals("Query", response.data().__typename());
    }

}
