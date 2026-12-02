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
package io.micronaut.graphql.tools.client.internal.ws

import io.micronaut.context.ApplicationContext
import io.micronaut.graphql.tools.client.GraphQLResponse
import io.micronaut.graphql.tools.client.internal.serde.GraphQLCodec
import io.micronaut.scheduling.TaskScheduler
import io.micronaut.websocket.WebSocketSession
import org.reactivestreams.Subscriber
import spock.lang.AutoCleanup
import spock.lang.Shared
import spock.lang.Specification

import java.time.Duration
import java.util.concurrent.CompletableFuture
import java.util.function.Function

class SubscriptionConnectionSpec extends Specification {

    @Shared @AutoCleanup ApplicationContext context = ApplicationContext.run()
    @Shared GraphQLCodec codec = context.getBean(GraphQLCodec)

    void "a request of zero fails the subscriber even when results are queued and no demand was signalled"() {
        given:
        def subscriber = Mock(Subscriber)
        def session = Mock(WebSocketSession) {
            isOpen() >> true
            sendAsync(_) >> CompletableFuture.completedFuture(null)
        }
        Function decoder = { node -> new GraphQLResponse([:], true, [], [:], null) }
        def connection = new SubscriptionConnection(null, null, codec, Mock(TaskScheduler), Duration.ofSeconds(5), 'init', 'subscribe', decoder, subscriber)
        connection.onOpen(session)
        connection.onMessage('{"type":"connection_ack"}')
        connection.onMessage('{"id":"1","type":"next","payload":{"data":{}}}')

        when:
        connection.request(0)

        then:
        1 * subscriber.onError({ it instanceof IllegalArgumentException })
        0 * subscriber.onNext(_)
        0 * subscriber.onComplete()
        1 * session.sendAsync('{"id":"1","type":"complete"}')
        1 * session.close(_)
    }

    void "a request of zero supersedes completion when results are still queued"() {
        given:
        def subscriber = Mock(Subscriber)
        def session = Mock(WebSocketSession) {
            isOpen() >> true
            sendAsync(_) >> CompletableFuture.completedFuture(null)
        }
        Function decoder = { node -> new GraphQLResponse([:], true, [], [:], null) }
        def connection = new SubscriptionConnection(null, null, codec, Mock(TaskScheduler), Duration.ofSeconds(5), 'init', 'subscribe', decoder, subscriber)
        connection.onOpen(session)
        connection.onMessage('{"type":"connection_ack"}')
        connection.onMessage('{"id":"1","type":"next","payload":{"data":{}}}')
        connection.onMessage('{"id":"1","type":"complete"}')

        when:
        connection.request(0)

        then:
        1 * subscriber.onError({ it instanceof IllegalArgumentException })
        0 * subscriber.onNext(_)
        0 * subscriber.onComplete()
        0 * session.close(_)
    }

    void "cancelling a completed stream while draining its results does not close twice"() {
        given:
        def subscriber = Mock(Subscriber)
        def session = Mock(WebSocketSession) {
            isOpen() >> true
            sendAsync(_) >> CompletableFuture.completedFuture(null)
        }
        Function decoder = { node -> new GraphQLResponse([:], true, [], [:], null) }
        def connection = new SubscriptionConnection(null, null, codec, Mock(TaskScheduler), Duration.ofSeconds(5), 'init', 'subscribe', decoder, subscriber)
        connection.onOpen(session)
        connection.onMessage('{"type":"connection_ack"}')
        connection.onMessage('{"id":"1","type":"next","payload":{"data":{}}}')

        when:
        connection.onMessage('{"id":"1","type":"complete"}')
        connection.request(1)

        then:
        1 * subscriber.onNext(_) >> { connection.cancel() }
        0 * subscriber.onComplete()
        0 * subscriber.onError(_)
        1 * session.close(_)
    }
}
