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

import io.micronaut.serde.ObjectMapper
import io.micronaut.websocket.CloseReason
import io.micronaut.websocket.WebSocketSession
import io.micronaut.websocket.annotation.OnClose
import io.micronaut.websocket.annotation.OnMessage
import io.micronaut.websocket.annotation.ServerWebSocket

import java.util.concurrent.CopyOnWriteArrayList

/**
 * A synthetic server of the graphql-transport-ws protocol. The token of the connection_init payload decides what it does: {@code secret}
 * authenticates, {@code silent} never acknowledges, {@code expired} closes with 4401, and any other token or none closes with 4403. A
 * subscription streams the ticks 1 to 3 and completes, unless its variable {@code hang} is true.
 */
@ServerWebSocket(value = '/subscriptions', subprotocols = 'graphql-transport-ws')
class SubscriptionServer {

    static final List<String> RECEIVED = new CopyOnWriteArrayList<>()
    static final List<Integer> CLOSES = new CopyOnWriteArrayList<>()

    private final ObjectMapper mapper

    SubscriptionServer(ObjectMapper mapper) {
        this.mapper = mapper
    }

    static void reset() {
        RECEIVED.clear()
        CLOSES.clear()
    }

    @OnMessage
    void onMessage(String message, WebSocketSession session) {
        RECEIVED.add(message)
        Map<String, Object> root = mapper.readValue(message, Map)
        Map<String, Object> payload = (Map<String, Object>) root.get('payload')
        switch (root.get('type')) {
            case 'connection_init':
                String token = payload == null ? '' : String.valueOf(payload.get('token'))
                switch (token) {
                    case 'secret':
                        session.sendSync('{"type":"connection_ack"}')
                        break
                    case 'silent':
                        break
                    case 'expired':
                        session.close(new CloseReason(4401, 'Unauthorized'))
                        break
                    default:
                        session.close(new CloseReason(4403, 'Forbidden'))
                }
                break
            case 'subscribe':
                Map<String, Object> variables = (Map<String, Object>) payload.get('variables')
                for (int i = 1; i <= 3; i++) {
                    session.sendSync('{"id":"' + root.get('id') + '","type":"next","payload":{"data":{"ticks":' + i + '}}}')
                }
                if (variables == null || variables.get('hang') != Boolean.TRUE) {
                    session.sendSync('{"id":"' + root.get('id') + '","type":"complete"}')
                }
                break
        }
    }

    @OnClose
    void onClose(CloseReason reason) {
        CLOSES.add(reason.code)
    }

    /**
     * A server that speaks the legacy subprotocol.
     */
    @ServerWebSocket(value = '/legacy-subscriptions', subprotocols = 'graphql-ws')
    static class Legacy {

        @OnMessage
        void onMessage(String message) {
        }
    }
}
