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

import io.micronaut.graphql.tools.client.GraphQLError
import io.micronaut.graphql.tools.client.GraphQLResponse
import spock.lang.Specification

/**
 * The response reads as properties in the property syntax, and getErrors() is null when there are no errors.
 */
class ResponseGettersTest extends Specification {

    def "the getters are the properties data and errors"() {
        given:
        def ok = new GraphQLResponse<String>('value', true, [], [:], null)
        def failed = new GraphQLResponse<String>(null, true, [new GraphQLError('boom', [], [], [:])], [:], null)

        expect:
        ok.data == 'value'
        ok.getErrors() == null
        // Groovy reads the component of a record for the property syntax, so the property is the list that errors() returns
        ok.errors == []
        failed.errors*.message() == ['boom']
        ok.errors().empty
        failed.data == null
        failed.getErrors()*.message() == ['boom']
        failed.errors().size() == 1
    }
}
