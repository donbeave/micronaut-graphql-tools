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
import example.codegen.legacy.model.FragmentBooksQuery
import example.codegen.legacy.model.FragmentOneBookQuery
import example.codegen.legacy.model.FragmentSignInMutation
import example.codegen.legacy.model.PartialQuery
import example.codegen.legacy.model.SecurityErrorCode
import example.codegen.legacy.model.SignInMutation
import example.codegen.legacyolder.model.SignUpMutation
import example.codegen.legacyolder.model.ValidationErrorCode
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The generated client in the style APOLLO_LEGACY against the embedded server, read from Kotlin: the accessors are properties, a union member
 * is tested with `is` and an exhaustive `when` over the sealed interface needs no `else`.
 */
@MicronautTest
class LegacyGeneratedModelsTest(
    private val client: LegacyClient,
    @GraphQLClient("/") private val http: GraphQLHttpClient
) {

    @Test
    fun aUnionMemberIsTestedWithIsAndItsEnumHasTheRawValue() {
        val data: SignInMutation.Data = client.signIn("test", "wrong")

        val error = data.signIn.error
        assertTrue(error is SignInMutation.AsSecurityError)
        error as SignInMutation.AsSecurityError
        assertEquals(SecurityErrorCode.INCORRECT_CREDENTIALS, error.securityCode)
        assertEquals("INCORRECT_CREDENTIALS", error.securityCode.rawValue())
        assertEquals("SecurityError", error.__typename)
        assertNull(data.signIn.data)
        assertEquals("SignInPayload", data.signIn.__typename)
        assertEquals("Mutation", data.__typename)
    }

    @Test
    fun anExhaustiveWhenOverTheSealedInterfaceNeedsNoElse() {
        val error: SignInMutation.Error = client.signIn("test", "wrong").signIn.error!!

        val description = when (error) {
            is SignInMutation.AsValidationError -> "validation " + error.validationCode.rawValue()
            is SignInMutation.AsSecurityError -> "security " + error.securityCode.rawValue()
            is SignInMutation.AsError -> "other " + error.__typename
        }

        assertEquals("security INCORRECT_CREDENTIALS", description)
    }

    @Test
    fun anUnknownEnumValueOfARealReplyIsTheUnknownConstantAndSafeValueOfReadsTheRawValue() {
        val response = http.executeBlocking(
            SignUpMutation(SignUpMutation.Variables(example.codegen.legacyolder.model.SignUpInput("test", "secret", "Test", "Test")))
        )

        val error = assertInstanceOf(SignUpMutation.AsValidationError::class.java, response.dataOrThrow().signUp.error)
        assertEquals(ValidationErrorCode.`$UNKNOWN`, error.validationCode)
        assertEquals("\$UNKNOWN", error.validationCode.rawValue())
        assertEquals(ValidationErrorCode.NOT_FOUND, ValidationErrorCode.safeValueOf("NOT_FOUND"))
        assertEquals("NOT_FOUND", ValidationErrorCode.NOT_FOUND.rawValue())
        assertEquals(ValidationErrorCode.`$UNKNOWN`, ValidationErrorCode.safeValueOf("DUPLICATE"))
    }

    @Test
    fun anUnknownTypenameOfARealReplyIsTheRecordOfTheUnion() {
        val response = http.executeBlocking(
            example.codegen.legacyolder.model.SignInMutation(example.codegen.legacyolder.model.SignInMutation.Variables("test", "wrong"))
        )

        val error = assertInstanceOf(example.codegen.legacyolder.model.SignInMutation.AsError::class.java, response.dataOrThrow().signIn.error)
        assertEquals("SecurityError", error.__typename)
    }

    @Test
    fun aRecordWithOneFragmentReadsItFromTheSameObjectAndKeepsThePlainAccessors() {
        val data = http.executeBlocking(FragmentOneBookQuery(FragmentOneBookQuery.Variables())).dataOrThrow()

        val book = data.recentBooks[0]
        assertEquals(book.title, book.fragments.bookBasics.title)
        assertEquals(book.id, book.fragments.bookBasics.id)
        assertEquals(book.year, book.fragments.bookBasics.year)
        assertTrue(book.title.isNotEmpty())
    }

    @Test
    fun aRecordWithTwoFragmentsHasOneAccessorForEachAndASharedFragmentIsOneType() {
        val data = http.executeBlocking(FragmentBooksQuery(FragmentBooksQuery.Variables())).dataOrThrow()

        val first = data.allBooks[0]
        assertEquals(first.title, first.fragments.bookBasics.title)
        assertEquals(first.sellers.size, first.fragments.bookSellers.sellers.size)
        assertEquals(first.sellers[0].name, first.fragments.bookSellers.sellers[0].name)
        assertEquals(2, data.recentBooks.size)
        val shared: FragmentBooksQuery.BookBasics = data.recentBooks[0].fragments.bookBasics
        assertEquals(first.fragments.bookBasics.javaClass, shared.javaClass)
        assertEquals(data.recentBooks[0].title, shared.title)
        val asInterface: example.codegen.legacy.model.BookBasics = first
        assertEquals(first.id, asInterface.id())
    }

    @Test
    fun aFragmentOnAUnionMemberIsHeldByTheRecordOfTheMember() {
        val data = http.executeBlocking(FragmentSignInMutation(FragmentSignInMutation.Variables("test", "wrong"))).dataOrThrow()

        val error = assertInstanceOf(FragmentSignInMutation.AsSecurityError::class.java, data.signIn.error)
        assertEquals(error.message, error.fragments.securityBits.message)
        assertEquals(error.securityCode, error.fragments.securityBits.securityCode)
        assertEquals("INCORRECT_CREDENTIALS", error.fragments.securityBits.securityCode.rawValue())
    }

    @Test
    fun partialDataHasNullComponentsAndTheErrorsList() {
        val response = http.executeBlocking(PartialQuery(PartialQuery.Variables()))

        assertEquals("unreliable", response.errors()[0].path()[0])
        assertNull(response.data().unreliable)
        assertTrue(response.data().introduced.isNotEmpty())
        assertEquals("Query", response.data().__typename)
    }

}
