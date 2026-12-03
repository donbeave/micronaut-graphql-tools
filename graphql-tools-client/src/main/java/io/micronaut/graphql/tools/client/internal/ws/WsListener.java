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
package io.micronaut.graphql.tools.client.internal.ws;

import io.micronaut.core.annotation.Internal;
import io.micronaut.websocket.CloseReason;
import io.micronaut.websocket.WebSocketSession;

/**
 * Receives the events of one WebSocket connection, in order.
 */
@Internal
interface WsListener {

    /**
     * The handshake is complete.
     *
     * @param session the session of the connection
     */
    void onOpen(WebSocketSession session);

    /**
     * A text message arrived.
     *
     * @param message the text
     */
    void onMessage(String message);

    /**
     * The connection was closed.
     *
     * @param reason the close code and reason
     */
    void onClose(CloseReason reason);

    /**
     * The connection failed.
     *
     * @param failure the failure
     */
    void onError(Throwable failure);
}
