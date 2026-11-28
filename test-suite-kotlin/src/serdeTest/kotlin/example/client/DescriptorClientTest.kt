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

import io.micronaut.core.type.Argument
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.OperationDescriptor
import io.micronaut.graphql.tools.client.OperationType
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.runtime.server.EmbeddedServer
import io.micronaut.serde.ObjectMapper
import io.micronaut.serde.annotation.Serdeable
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

@MicronautTest
class DescriptorClientTest(
    @GraphQLClient("/") private val client: GraphQLHttpClient,
    private val mapper: ObjectMapper,
    private val server: EmbeddedServer
) {

    @Serdeable
    data class Profile(val username: String, val fullName: String)

    @Serdeable
    data class SignedUp(val username: String, val firstName: String, val lastName: String)

    @Serdeable
    data class SignUpPayload(val data: SignedUp?)

    @Serdeable
    data class SignUpInput(val username: String, val password: String, val firstName: String, val lastName: String)

    @Serdeable
    data class SearchProfileVariables(val contains: String)

    @Serdeable
    data class SignUpVariables(val input: SignUpInput)

    @Serdeable
    class ProfileAddedVariables

    /** The request class that the generator writes for the query, with the same members. */
    class SearchProfile(private val variables: SearchProfileVariables) : OperationDescriptor<SearchProfileVariables, List<Profile>> {
        override fun variables() = variables
        override fun name() = "SearchProfile"
        override fun document() = DOCUMENT
        override fun hash() = "0".repeat(64)
        override fun kind() = OperationType.QUERY
        override fun resultType(): Argument<List<Profile>> = RESULT
        override fun rootField(): String? = "searchProfile"

        companion object {
            const val DOCUMENT = "query SearchProfile(\$contains:String!){searchProfile(contains:\$contains){username fullName}}"
            val RESULT: Argument<List<Profile>> = Argument.listOf(Profile::class.java)
        }
    }

    /** The request class for the mutation. */
    class SignUp(private val variables: SignUpVariables) : OperationDescriptor<SignUpVariables, SignUpPayload> {
        override fun variables() = variables
        override fun name() = "SignUp"
        override fun document() = DOCUMENT
        override fun hash() = "1".repeat(64)
        override fun kind() = OperationType.MUTATION
        override fun resultType(): Argument<SignUpPayload> = RESULT
        override fun rootField(): String? = "signUp"

        companion object {
            const val DOCUMENT = "mutation SignUp(\$input:SignUpInput!){signUp(input:\$input){data{username firstName lastName}}}"
            val RESULT: Argument<SignUpPayload> = Argument.of(SignUpPayload::class.java)
        }
    }

    /** The request class for a subscription: it is described and never sent by the client. */
    class ProfileAdded : OperationDescriptor<ProfileAddedVariables, Profile> {
        override fun variables() = ProfileAddedVariables()
        override fun name() = "ProfileAdded"
        override fun document() = "subscription ProfileAdded{profileAdded{username fullName}}"
        override fun hash() = "2".repeat(64)
        override fun kind() = OperationType.SUBSCRIPTION
        override fun resultType(): Argument<Profile> = Argument.of(Profile::class.java)
        override fun rootField(): String? = "profileAdded"
    }

    @Test
    fun aQueryDescriptorReturnsTheTypedDataAndTheEnvelope() {
        // tag::descriptor-query[]
        val response = client.executeBlocking(SearchProfile(SearchProfileVariables("bob")))

        assertEquals(listOf(Profile("bob", "Bob Di")), response.dataOrThrow())
        assertEquals(200, response.httpResponse().code())
        assertEquals(listOf<Any>(), response.errors())
        // end::descriptor-query[]
        assertEquals(mapOf<String, Any>(), response.extensions())
    }

    @Test
    fun aMutationDescriptorSendsItsVariablesAsATypedObject() {
        // tag::descriptor-mutation[]
        val response = client.executeBlocking(SignUp(SignUpVariables(SignUpInput("nora", "secret", "Nora", "Quill"))))

        assertEquals(SignedUp("nora", "Nora", "Quill"), response.dataOrThrow()!!.data)
        // end::descriptor-mutation[]
        assertEquals(200, response.httpResponse().code())
    }

    @Test
    fun aSubscriptionDescriptorIsDescribedAndItsPayloadsAreDecoded() {
        // tag::descriptor-subscription[]
        val subscription: OperationDescriptor<ProfileAddedVariables, Profile> = ProfileAdded()
        assertEquals(OperationType.SUBSCRIPTION, subscription.kind())

        val payload = subscription.decodePayload(
            mapper,
            "{\"data\":{\"profileAdded\":{\"username\":\"ann\",\"fullName\":\"Ann Lee\"}}}"
        )

        assertEquals(Profile("ann", "Ann Lee"), payload.data())
        // end::descriptor-subscription[]
        assertThrows(IllegalArgumentException::class.java) { client.executeBlocking(subscription) }
    }

    @Test
    fun aTransportOfTheConsumerPostsTheDocumentAndDecodesWithTheDescriptor() {
        // tag::own-transport[]
        val operation = SearchProfile(SearchProfileVariables("bob"))
        val request = HttpRequest.newBuilder(URI.create(server.url.toString() + "/graphql"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofByteArray(operation.encodeRequest(mapper)))
            .build()

        val reply = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString())
        val response = operation.decodeResponse(mapper, reply.body())

        assertEquals(listOf(Profile("bob", "Bob Di")), response.dataOrThrow())
        // end::own-transport[]
        assertEquals(200, reply.statusCode())
        assertNull(response.httpResponse())
    }
}
