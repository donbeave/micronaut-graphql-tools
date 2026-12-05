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
package example.codegen

import example.codegen.legacy.LegacyClient
import example.codegen.legacy.model.BookBasics
import example.codegen.legacy.model.BookCard
import example.codegen.legacy.model.BookFormat
import example.codegen.legacy.model.BookFormatInput
import example.codegen.legacy.model.BookWithSellers
import example.codegen.legacy.model.EchoFormatQuery
import example.codegen.legacy.model.FormatFields
import example.codegen.legacy.model.FragmentBooksQuery
import example.codegen.legacy.model.FragmentClassBooksQuery
import example.codegen.legacy.model.FragmentClassCardsQuery
import example.codegen.legacy.model.FragmentClassRecentQuery
import example.codegen.legacy.model.FragmentClassSignInMutation
import example.codegen.legacy.model.FragmentOneBookQuery
import example.codegen.legacy.model.FragmentSignInMutation
import example.codegen.legacy.model.PartialQuery
import example.codegen.legacy.model.SecurityErrorCode
import example.codegen.legacy.model.SignInMutation
import example.codegen.legacy.model.SignInResult
import example.codegen.legacyolder.model.SignUpMutation
import example.codegen.legacyolder.model.ValidationErrorCode
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification

/**
 * The generated client in the style APOLLO_LEGACY against the embedded server, read from Groovy: the accessors are properties or calls,
 * and a union member is tested with instanceof.
 */
@MicronautTest
class LegacyGeneratedModelsSpec extends Specification {

    @Inject
    LegacyClient client

    @Inject
    @GraphQLClient('/')
    GraphQLHttpClient http

    def 'lowercase schema names work with capitalized model types'() {
        given:
        def input = BookFormatInput.builder().format('DIGITAL').build()

        when:
        def data = http.executeBlocking(EchoFormatQuery.builder().input(input).build()).dataOrThrow()
        FormatFields fragment = data.fragments().formatFields()

        then:
        data.echoBookFormat() == BookFormat.DIGITAL
        fragment.echoBookFormat() == BookFormat.DIGITAL
    }

    def 'a union member is tested with instanceof and its enum has the raw value'() {
        when:
        SignInMutation.Data data = client.signIn('test', 'wrong')
        def error = data.signIn().error()

        then:
        error instanceof SignInMutation.AsSecurityError
        ((SignInMutation.AsSecurityError) error).securityCode() == SecurityErrorCode.INCORRECT_CREDENTIALS
        ((SignInMutation.AsSecurityError) error).securityCode().rawValue() == 'INCORRECT_CREDENTIALS'
        error.__typename() == 'SecurityError'
        data.signIn().data() == null
        data.signIn().__typename() == 'SignInPayload'
        data.__typename() == 'Mutation'
    }

    def 'an unknown enum value of a real reply is the unknown constant and safeValueOf reads the raw value'() {
        when:
        def response = http.executeBlocking(new SignUpMutation(new SignUpMutation.Variables(
                new example.codegen.legacyolder.model.SignUpInput('test', 'secret', 'Test', 'Test'))))
        def error = response.dataOrThrow().signUp().error()

        then:
        error instanceof SignUpMutation.AsValidationError
        ((SignUpMutation.AsValidationError) error).validationCode() == ValidationErrorCode.$UNKNOWN
        ((SignUpMutation.AsValidationError) error).validationCode().rawValue() == '$UNKNOWN'
        ValidationErrorCode.safeValueOf('NOT_FOUND') == ValidationErrorCode.NOT_FOUND
        ValidationErrorCode.NOT_FOUND.rawValue() == 'NOT_FOUND'
        ValidationErrorCode.safeValueOf('DUPLICATE') == ValidationErrorCode.$UNKNOWN
    }

    def 'an unknown typename of a real reply is the record of the union'() {
        when:
        def response = http.executeBlocking(new example.codegen.legacyolder.model.SignInMutation(
                new example.codegen.legacyolder.model.SignInMutation.Variables('test', 'wrong')))
        def error = response.dataOrThrow().signIn().error()

        then:
        error instanceof example.codegen.legacyolder.model.SignInMutation.AsError
        error.__typename() == 'SecurityError'
    }

    def 'a record with one fragment reads it from the same object and keeps the plain accessors'() {
        when:
        def data = http.executeBlocking(new FragmentOneBookQuery(new FragmentOneBookQuery.Variables())).dataOrThrow()
        def book = data.recentBooks()[0]

        then:
        book.fragments().bookBasics().title() == book.title()
        book.fragments().bookBasics().id() == book.id()
        book.fragments().bookBasics().year() == book.year()
        !book.title().empty
    }

    def 'a record with two fragments has one accessor for each and a shared fragment is one type'() {
        when:
        def data = http.executeBlocking(new FragmentBooksQuery(new FragmentBooksQuery.Variables())).dataOrThrow()
        def first = data.allBooks()[0]
        def shared = data.recentBooks()[0].fragments().bookBasics()

        then:
        first.fragments().bookBasics().title() == first.title()
        first.fragments().bookSellers().sellers().size() == first.sellers().size()
        first.fragments().bookSellers().sellers()[0].name() == first.sellers()[0].name()
        data.recentBooks().size() == 2
        shared instanceof BookBasics
        first.fragments().bookBasics().class == shared.class
        shared.class == BookBasics
        data.recentBooks()[0].title() == shared.title()
    }

    private static String describe(BookWithSellers.Seller seller) {
        "${seller.name()}:${seller.price()}"
    }

    def 'two operations that spread one fragment return one class and one helper takes the value of both'() {
        when:
        def books = http.executeBlocking(new FragmentClassBooksQuery(new FragmentClassBooksQuery.Variables())).dataOrThrow()
        def recent = http.executeBlocking(new FragmentClassRecentQuery(new FragmentClassRecentQuery.Variables())).dataOrThrow()
        def one = books.allBooks()[0]
        def two = recent.recentBooks()[0]
        BookWithSellers.Seller fromOne = one.sellers()[0]
        BookWithSellers.Seller fromTwo = two.sellers()[0]

        then:
        one.fragments().bookWithSellers().class == BookWithSellers
        two.fragments().bookWithSellers().class == BookWithSellers
        describe(fromOne) == describe(one.fragments().bookWithSellers().sellers()[0])
        describe(fromTwo) == describe(two.fragments().bookWithSellers().sellers()[0])
        one.fragments().bookWithSellers().title() == one.title()
        !two.label().empty
    }

    def 'a fragment spread inside a fragment and inside a list is read from the same object'() {
        when:
        def book = http.executeBlocking(new FragmentClassCardsQuery(new FragmentClassCardsQuery.Variables())).dataOrThrow().recentBooks()[0]
        BookCard card = book.fragments().bookCard()
        BookWithSellers inner = card.fragments().bookWithSellers()
        def seller = inner.sellers()[0]

        then:
        card.year() == book.year()
        inner.title() == book.title()
        seller.fragments().sellerParts().name() == seller.name()
        seller.fragments().sellerParts().price() == seller.price()
        book.sellers()[0].fragments().sellerParts() == seller.fragments().sellerParts()
    }

    def 'a fragment spread inside an abstract selection of a fragment is read by the member'() {
        when:
        def data = http.executeBlocking(new FragmentClassSignInMutation(new FragmentClassSignInMutation.Variables('test', 'wrong'))).dataOrThrow()
        SignInResult result = data.signIn().fragments().signInResult()
        def error = result.error()

        then:
        error instanceof SignInResult.AsSecurityError
        error.fragments().securityBits().message() == error.message()
        error.fragments().securityBits().securityCode().rawValue() == 'INCORRECT_CREDENTIALS'
        data.signIn().error().class == SignInResult.AsSecurityError
    }

    def 'a fragment on a union member is held by the record of the member'() {
        when:
        def data = http.executeBlocking(new FragmentSignInMutation(new FragmentSignInMutation.Variables('test', 'wrong'))).dataOrThrow()
        def error = data.signIn().error()

        then:
        error instanceof FragmentSignInMutation.AsSecurityError
        error.fragments().securityBits().message() == error.message()
        error.fragments().securityBits().securityCode() == error.securityCode()
        error.fragments().securityBits().securityCode().rawValue() == 'INCORRECT_CREDENTIALS'
    }

    def 'partial data has null components and the errors list'() {
        when:
        def response = http.executeBlocking(new PartialQuery(new PartialQuery.Variables()))

        then:
        response.errors()[0].path()[0] == 'unreliable'
        response.data().unreliable() == null
        !response.data().introduced().empty
        response.data().__typename() == 'Query'
    }
}
