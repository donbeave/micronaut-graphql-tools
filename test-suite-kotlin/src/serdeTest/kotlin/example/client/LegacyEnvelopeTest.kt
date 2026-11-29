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

import example.codegen.legacy.model.AllBooksQuery
import example.codegen.legacy.model.PartialQuery
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The envelope of a legacy-style call and the wrapper of the application over a session.
 */
@MicronautTest
class LegacyEnvelopeTest(
    @GraphQLClient("/") private val http: GraphQLHttpClient,
    private val recorder: RequestRecorder
) {

    @Test
    fun aCleanResponseHasNoErrorsAndAResponseWithErrorsHasThemAndThePartialData() {
        // tag::envelope[]
        val clean = http.executeBlocking(AllBooksQuery.builder().build())

        assertEquals(5, clean.data.allBooks.size)
        assertNull(clean.errors)

        val partial = http.executeBlocking(PartialQuery.builder().build())

        assertEquals("unreliable", partial.errors!![0].path()[0])
        assertNull(partial.data.unreliable)
        assertTrue(partial.data.introduced.isNotEmpty())
        // end::envelope[]
    }

    @Test
    fun theWrapperOfTheApplicationSendsTheHeaderKeepsTheCookieAndMapsTheErrors() {
        // tag::wrapper-use[]
        val api = LibraryApi(http, "books")

        val data = api.call(AllBooksQuery.builder().build())

        assertEquals(5, data.allBooks.size)
        assertEquals("books", recorder.header("X-Tenant"))
        assertEquals("sid", api.cookies()[0].name)

        api.call(AllBooksQuery.builder().build())

        assertEquals("sid=abc", recorder.header("Cookie"))

        api.signOut()
        api.call(AllBooksQuery.builder().build())

        assertNull(recorder.header("Cookie"))

        val failure = assertThrows(LibraryApiException::class.java) { api.call(PartialQuery.builder().build()) }

        assertEquals("unreliable", failure.errors[0].path()[0])
        assertNotNull(failure.partialData)
        // end::wrapper-use[]
    }
}
