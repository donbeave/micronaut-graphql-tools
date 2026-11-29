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

import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLSession
import io.micronaut.graphql.tools.client.OperationDescriptor

/**
 * A wrapper that the application owns: it holds one session for a tenant, so the header goes on every call and the cookies that the
 * service sets are kept, and it turns a response with errors into an exception of the application.
 */
// tag::wrapper[]
class LibraryApi(client: GraphQLHttpClient, tenant: String) {

    private val session: GraphQLSession = client.newSession(mapOf("X-Tenant" to tenant))

    fun <V, D> call(operation: OperationDescriptor<V, D>): D {
        val response = session.executeBlocking(operation)
        val errors = response.errors
        if (errors != null) {
            throw LibraryApiException(errors, response.data)
        }
        return response.data
    }

    fun cookies(): List<GraphQLSession.Cookie> = session.cookies

    fun signOut() = session.clearCookies()
}
// end::wrapper[]
