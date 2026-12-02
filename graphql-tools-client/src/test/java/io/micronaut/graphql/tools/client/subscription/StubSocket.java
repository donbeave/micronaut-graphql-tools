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
package io.micronaut.graphql.tools.client.subscription;

import io.micronaut.serde.ObjectMapper;
import io.micronaut.websocket.CloseReason;
import io.micronaut.websocket.WebSocketSession;
import io.micronaut.websocket.annotation.OnClose;
import io.micronaut.websocket.annotation.OnMessage;
import io.micronaut.websocket.annotation.ServerWebSocket;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A synthetic server of the graphql-transport-ws protocol. The {@code mode} of the connection_init payload and the {@code end} of the
 * subscribe variables decide how it behaves.
 */
@ServerWebSocket(value = "/subscriptions", subprotocols = "graphql-transport-ws")
public class StubSocket {

    public static final List<String> RECEIVED = new CopyOnWriteArrayList<>();
    public static final List<Integer> CLOSES = new CopyOnWriteArrayList<>();
    public static final List<Object> INITS = new CopyOnWriteArrayList<>();

    private final ObjectMapper mapper;

    public StubSocket(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public static void reset() {
        RECEIVED.clear();
        CLOSES.clear();
        INITS.clear();
    }

    @OnMessage
    @SuppressWarnings("unchecked")
    public void onMessage(String message, WebSocketSession session) throws IOException {
        RECEIVED.add(message);
        Map<String, Object> root = mapper.readValue(message, Map.class);
        String type = (String) root.get("type");
        Map<String, Object> payload = (Map<String, Object>) root.get("payload");
        switch (type) {
            case "connection_init" -> {
                INITS.add(payload == null ? "none" : payload);
                String mode = payload == null ? "" : String.valueOf(payload.get("mode"));
                if (mode.equals("silent")) {
                    return;
                }
                if (mode.equals("reject")) {
                    session.close(new CloseReason(4403, "Forbidden"));
                } else if (mode.startsWith("close:")) {
                    session.close(new CloseReason(Integer.parseInt(mode.substring(6)), "closed"));
                } else if (mode.equals("unknown")) {
                    session.sendSync("{\"type\":\"surprise\"}");
                } else {
                    session.sendSync("{\"type\":\"connection_ack\"}");
                    if (mode.equals("ping")) {
                        session.sendSync("{\"type\":\"ping\"}");
                    }
                }
            }
            case "subscribe" -> {
                String id = (String) root.get("id");
                Map<String, Object> variables = (Map<String, Object>) payload.get("variables");
                int count = variables == null || variables.get("count") == null ? 3 : ((Number) variables.get("count")).intValue();
                String end = variables == null || variables.get("end") == null ? "complete" : (String) variables.get("end");
                for (int i = 1; i <= count; i++) {
                    session.sendSync("{\"id\":\"" + id + "\",\"type\":\"next\",\"payload\":{\"data\":{\"ticks\":" + i + "}}}");
                }
                switch (end) {
                    case "complete" -> session.sendSync("{\"id\":\"" + id + "\",\"type\":\"complete\"}");
                    case "error" -> session.sendSync("{\"id\":\"" + id + "\",\"type\":\"error\",\"payload\":[{\"message\":\"boom\"}]}");
                    case "close" -> session.close(new CloseReason(1000, "done"));
                    default -> {
                    }
                }
            }
            default -> {
            }
        }
    }

    @OnClose
    public void onClose(CloseReason reason) {
        CLOSES.add(reason.getCode());
    }
}
