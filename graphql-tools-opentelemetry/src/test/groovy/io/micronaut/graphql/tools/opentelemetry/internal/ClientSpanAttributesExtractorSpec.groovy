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
package io.micronaut.graphql.tools.opentelemetry.internal

import io.micronaut.graphql.tools.client.GraphQLClientAttributes
import io.micronaut.graphql.tools.client.OperationType
import io.micronaut.graphql.tools.opentelemetry.AbstractOpenTelemetrySpec
import io.micronaut.http.HttpRequest
import io.opentelemetry.api.common.AttributeKey
import io.opentelemetry.api.common.Attributes
import io.opentelemetry.context.Context

class ClientSpanAttributesExtractorSpec extends AbstractOpenTelemetrySpec {

    void "the client extractor adds only operation metadata to its span"() {
        given:
        start('OpenTelemetryClientAttributes')
        def request = HttpRequest.POST('/graphql', '')
                .setAttribute(GraphQLClientAttributes.OPERATION_NAME, 'Lookup')
                .setAttribute(GraphQLClientAttributes.OPERATION_TYPE, OperationType.MUTATION)
                .setAttribute('graphql.document', 'mutation Lookup { privateValue }')
        def attributes = Attributes.builder()

        when:
        context.getBean(ClientSpanAttributesExtractor).onStart(attributes, Context.root(), request)
        Attributes extracted = attributes.build()

        then:
        extracted.get(AttributeKey.stringKey('graphql.operation.name')) == 'Lookup'
        extracted.get(AttributeKey.stringKey('graphql.operation.type')) == 'mutation'
        extracted.get(AttributeKey.stringKey('graphql.document')) == null
    }

    void "an anonymous client operation has no operation name attribute"() {
        given:
        start('OpenTelemetryClientAttributesAnonymous')
        def request = HttpRequest.POST('/graphql', '')
                .setAttribute(GraphQLClientAttributes.OPERATION_TYPE, OperationType.QUERY)
        def attributes = Attributes.builder()

        when:
        context.getBean(ClientSpanAttributesExtractor).onStart(attributes, Context.root(), request)
        Attributes extracted = attributes.build()

        then:
        extracted.get(AttributeKey.stringKey('graphql.operation.name')) == null
        extracted.get(AttributeKey.stringKey('graphql.operation.type')) == 'query'
    }
}
