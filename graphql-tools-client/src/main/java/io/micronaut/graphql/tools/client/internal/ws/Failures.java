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
import io.micronaut.graphql.tools.client.exceptions.GraphQLClientException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLSubprotocolException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLTransportException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the failures of the WebSocket client into the exceptions of the GraphQL client.
 */
@Internal
final class Failures {

    private static final int MAX_CAUSES = 8;
    private static final Pattern SUBPROTOCOL = Pattern.compile("Invalid subprotocol\\. Actual: (.*?)\\. Expected one of");
    private static final Pattern STATUS = Pattern.compile("Invalid handshake response getStatus: (\\d{3})");

    private Failures() {
    }

    static GraphQLClientException transport(Throwable failure) {
        if (failure instanceof GraphQLClientException e) {
            return e;
        }
        boolean timeout = false;
        Throwable cause = failure;
        for (int i = 0; i < MAX_CAUSES && cause != null && !timeout; i++, cause = cause.getCause()) {
            timeout = cause.getClass().getSimpleName().endsWith("TimeoutException");
        }
        String message = failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
        return new GraphQLTransportException((timeout ? "The connection timed out: " : "The connection failed: ") + message,
                GraphQLTransportException.NO_STATUS, null, timeout, failure);
    }

    /**
     * Turns the failure of a handshake into an exception. The Netty client fails a handshake whose subprotocol is not the offered one
     * with a message that names the subprotocol that the server answered, and one whose status is not 101 with a message that names the status.
     *
     * @param failure the failure of the connection
     * @return the exception
     */
    static GraphQLClientException handshake(Throwable failure) {
        Throwable cause = failure;
        for (int i = 0; i < MAX_CAUSES && cause != null; i++, cause = cause.getCause()) {
            String message = cause.getMessage();
            if (message == null) {
                continue;
            }
            Matcher subprotocol = SUBPROTOCOL.matcher(message);
            if (subprotocol.find()) {
                return new GraphQLSubprotocolException(GraphQLWsEndpoint.SUBPROTOCOL, "null".equals(subprotocol.group(1)) ? null : subprotocol.group(1), failure);
            }
            Matcher status = STATUS.matcher(message);
            if (status.find()) {
                return new GraphQLTransportException("The server did not upgrade the connection to a WebSocket: " + message, Integer.parseInt(status.group(1)),
                        null, false, failure);
            }
        }
        return transport(failure);
    }
}
