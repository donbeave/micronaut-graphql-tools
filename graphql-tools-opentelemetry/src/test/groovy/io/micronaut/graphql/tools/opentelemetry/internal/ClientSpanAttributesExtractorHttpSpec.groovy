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

import io.micronaut.context.annotation.Requires
import io.micronaut.context.env.PropertySource
import io.micronaut.graphql.tools.client.GraphQLHttpClient
import io.micronaut.graphql.tools.client.GraphQLRequest
import io.micronaut.graphql.tools.client.annotation.GraphQLClient
import io.micronaut.graphql.tools.opentelemetry.AbstractOpenTelemetrySpec
import io.micronaut.runtime.server.EmbeddedServer
import io.opentelemetry.api.OpenTelemetry
import io.opentelemetry.api.common.AttributeKey
import io.opentelemetry.api.trace.Span
import io.opentelemetry.api.trace.SpanKind
import io.opentelemetry.context.Scope
import jakarta.inject.Inject
import jakarta.inject.Singleton
import spock.util.concurrent.PollingConditions

class ClientSpanAttributesExtractorHttpSpec extends AbstractOpenTelemetrySpec {

    void "the client instrumenter adds operation attributes to its span and leaves its caller unchanged"() {
        given:
        startLoopback('OpenTelemetryClientAttributesHttp')
        Span caller = context.getBean(OpenTelemetry).getTracer('test').spanBuilder('caller').startSpan()
        String callerSpanId = caller.spanContext.spanId
        Scope scope = caller.makeCurrent()
        def namedResponse
        def anonymousResponse

        when:
        try {
            namedResponse = client().executeBlocking(GraphQLRequest.builder()
                    .document('query Lookup { hello }')
                    .operationName('Lookup')
                    .build())
            anonymousResponse = client().executeBlocking(GraphQLRequest.builder()
                    .document('{ hello }')
                    .build())
        } finally {
            scope.close()
            caller.end()
        }

        then:
        namedResponse.httpResponse().code() == 200
        namedResponse.dataOrThrow() == [hello: 'world']
        anonymousResponse.httpResponse().code() == 200
        anonymousResponse.dataOrThrow() == [hello: 'world']
        new PollingConditions(timeout: 5).eventually {
            def finishedSpans = finished()
            def callerSpan = finishedSpans.find { it.spanId == callerSpanId }
            def clientSpans = finishedSpans.findAll { it.kind == SpanKind.CLIENT && it.parentSpanId == callerSpanId }
            def namedClientSpan = clientSpans.find {
                it.attributes.get(AttributeKey.stringKey('graphql.operation.name')) == 'Lookup'
            }
            def anonymousClientSpan = clientSpans.find {
                it.attributes.get(AttributeKey.stringKey('graphql.operation.name')) == null
            }
            def serverSpans = finishedSpans.findAll { it.kind == SpanKind.SERVER }

            assert callerSpan != null
            assert callerSpan.attributes.get(AttributeKey.stringKey('graphql.operation.name')) == null
            assert callerSpan.attributes.get(AttributeKey.stringKey('graphql.operation.type')) == null
            assert clientSpans.size() == 2
            assert namedClientSpan != null
            assert namedClientSpan.attributes.get(AttributeKey.stringKey('graphql.operation.type')) == 'query'
            assert anonymousClientSpan != null
            assert anonymousClientSpan.attributes.get(AttributeKey.stringKey('graphql.operation.type')) == 'query'
            assert serverSpans.size() == 2
            assert serverSpans.every {
                it.attributes.get(AttributeKey.stringKey('graphql.operation.name')) == null &&
                        it.attributes.get(AttributeKey.stringKey('graphql.operation.type')) == null
            }
        }
    }

    void "an excluded HTTP client request does not add GraphQL attributes to its caller span"() {
        given:
        startLoopback('OpenTelemetryClientAttributesHttpExcluded', ['otel.exclusions': ['/graphql']])
        Span caller = context.getBean(OpenTelemetry).getTracer('test').spanBuilder('caller').startSpan()
        String callerSpanId = caller.spanContext.spanId
        Scope scope = caller.makeCurrent()

        when:
        def response
        try {
            response = client().executeBlocking(GraphQLRequest.builder()
                    .document('query Lookup { hello }')
                    .operationName('Lookup')
                    .build())
        } finally {
            scope.close()
            caller.end()
        }

        then:
        response.httpResponse().code() == 200
        response.dataOrThrow() == [hello: 'world']
        def finishedSpans = finished()
        def callerSpan = finishedSpans.find { it.spanId == callerSpanId }
        callerSpan != null
        callerSpan.attributes.get(AttributeKey.stringKey('graphql.operation.name')) == null
        callerSpan.attributes.get(AttributeKey.stringKey('graphql.operation.type')) == null
        !finishedSpans.any { it.kind == SpanKind.CLIENT }
    }

    private void startLoopback(String specName, Map config = [:]) {
        start(specName, ['micronaut.server.port': -1] + config)
        EmbeddedServer server = context.getBean(EmbeddedServer).start()
        context.environment.addPropertySource(PropertySource.of('graphql-loopback-address',
                ['micronaut.http.services.graphql-loopback.urls': server.URL.toString()]))
    }

    private GraphQLHttpClient client() {
        context.getBean(LoopbackClient).client
    }

    @Requires(property = 'spec.name', pattern = 'OpenTelemetryClientAttributesHttp.*')
    @Singleton
    static class LoopbackClient {
        @Inject
        @GraphQLClient('graphql-loopback')
        GraphQLHttpClient client
    }
}
