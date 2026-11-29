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
import io.micronaut.test.extensions.spock.annotation.MicronautTest
import jakarta.inject.Inject
import spock.lang.Specification

/**
 * The envelope of a legacy-style call and the wrapper of the application over a session.
 */
@MicronautTest
class LegacyEnvelopeTest extends Specification {

    @Inject
    @GraphQLClient('/')
    GraphQLHttpClient http

    @Inject
    RequestRecorder recorder

    def 'a clean response has no errors and a response with errors has them and the partial data'() {
        expect:
        // tag::envelope[]
        def clean = http.executeBlocking(AllBooksQuery.builder().build())

        clean.data.allBooks().size() == 5
        clean.errors.empty
        clean.getErrors() == null

        def partial = http.executeBlocking(PartialQuery.builder().build())

        partial.getErrors()[0].path()[0] == 'unreliable'
        partial.data.unreliable() == null
        !partial.data.introduced().empty
        // end::envelope[]
    }

    def 'the wrapper of the application sends the header keeps the cookie and maps the errors'() {
        when:
        // tag::wrapper-use[]
        def api = new LibraryApi(http, 'books')

        def data = api.call(AllBooksQuery.builder().build())

        then:
        data.allBooks().size() == 5
        recorder.header('X-Tenant') == 'books'
        api.cookies()[0].name() == 'sid'

        when:
        api.call(AllBooksQuery.builder().build())

        then:
        recorder.header('Cookie') == 'sid=abc'

        when:
        api.signOut()
        api.call(AllBooksQuery.builder().build())

        then:
        recorder.header('Cookie') == null

        when:
        api.call(PartialQuery.builder().build())

        then:
        LibraryApiException failure = thrown()
        failure.errors[0].path()[0] == 'unreliable'
        failure.partialData != null
        // end::wrapper-use[]
    }
}
