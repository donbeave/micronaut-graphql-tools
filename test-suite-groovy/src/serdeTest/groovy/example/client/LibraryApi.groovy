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

import groovy.transform.CompileStatic
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLResponse
import io.micronaut.graphql.tools.client.GraphQLSession
import io.micronaut.graphql.tools.client.OperationDescriptor

/**
 * A wrapper that the application owns: it holds one session for a tenant, so the header goes on every call and the cookies that the
 * service sets are kept, and it turns a response with errors into an exception of the application.
 */
// tag::wrapper[]
@CompileStatic
class LibraryApi {

    private final GraphQLSession session

    LibraryApi(GraphQLHttpClient client, String tenant) {
        this.session = client.newSession(['X-Tenant': tenant])
    }

    <V, D> D call(OperationDescriptor<V, D> operation) {
        GraphQLResponse<D> response = session.executeBlocking(operation)
        if (response.getErrors() != null) {
            throw new LibraryApiException(response.getErrors(), response.getData())
        }
        response.getData()
    }

    List<GraphQLSession.Cookie> cookies() {
        session.cookies
    }

    void signOut() {
        session.clearCookies()
    }
}
// end::wrapper[]
