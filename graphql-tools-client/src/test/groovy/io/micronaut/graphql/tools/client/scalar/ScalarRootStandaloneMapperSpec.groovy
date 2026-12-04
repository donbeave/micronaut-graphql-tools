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
package io.micronaut.graphql.tools.client.scalar

import io.micronaut.core.type.Argument
import io.micronaut.graphql.tools.client.OperationDescriptor
import io.micronaut.graphql.tools.client.OperationType
import io.micronaut.graphql.tools.client.ScalarCodec
import io.micronaut.graphql.tools.client.exceptions.GraphQLClientException
import io.micronaut.serde.ObjectMapper
import spock.lang.AutoCleanup
import spock.lang.Shared
import spock.lang.Specification

import java.time.Instant

class ScalarRootStandaloneMapperSpec extends Specification {

    @Shared @AutoCleanup ObjectMapper mapper = ObjectMapper.create([:], 'io.micronaut.graphql.tools.client.scalar')

    @Shared @AutoCleanup ObjectMapper clientMapper = ObjectMapper.create([:], 'io.micronaut.graphql.tools.client', 'io.micronaut.graphql.tools.client.scalar')

    private static <T> OperationDescriptor<Object, T> operation(Argument<T> type) {
        new OperationDescriptor<Object, T>() {
            String getName() { 'Moment' }
            OperationType getKind() { OperationType.QUERY }
            String getDocument() { 'query Moment { moment }' }
            String getHash() { '0' * 64 }
            Object getVariables() { new Object() }
            Argument<T> getResultType() { type }
            String getRootField() { 'moment' }
        }
    }

    def "a codec-backed scalar root with a mapper that has no client package is a clear error"() {
        when:
        operation(ScalarCodec.using(Argument.of(Instant), MillisCodec)).decodeData(mapper, '{"moment":1234567890000}')

        then:
        GraphQLClientException e = thrown()
        e.code == GraphQLClientException.DECODE_ERROR
        e.message.contains('io.micronaut.graphql.tools.client')
    }

    def "a codec-backed scalar root decodes with a mapper that includes the client package"() {
        expect:
        operation(ScalarCodec.using(Argument.of(Instant), MillisCodec)).decodeData(clientMapper, '{"moment":1234567890000}') ==
                Instant.ofEpochMilli(1234567890000L)
    }

    def "a codec-backed list root decodes with a mapper that includes the client package"() {
        expect:
        operation(ScalarCodec.using(Argument.listOf(Instant), MillisCodec)).decodeData(clientMapper, '{"moment":[1000,null,2000]}') ==
                [Instant.ofEpochMilli(1000), null, Instant.ofEpochMilli(2000)]
    }

    def "a null codec-backed root is null"() {
        expect:
        operation(ScalarCodec.using(Argument.of(Instant), MillisCodec)).decodeData(clientMapper, '{"moment":null}') == null
    }

    def "a malformed codec-backed root is a decode error"() {
        when:
        operation(ScalarCodec.using(Argument.of(Instant), MillisCodec)).decodeData(clientMapper, '{"moment":"x"}')

        then:
        GraphQLClientException e = thrown()
        e.code == GraphQLClientException.DECODE_ERROR
    }

    def "a mapped scalar without a codec keeps decoding directly"() {
        expect:
        operation(Argument.of(Instant)).decodeData(mapper, '{"moment":"2009-02-13T23:31:30Z"}') == Instant.parse('2009-02-13T23:31:30Z')
    }
}
