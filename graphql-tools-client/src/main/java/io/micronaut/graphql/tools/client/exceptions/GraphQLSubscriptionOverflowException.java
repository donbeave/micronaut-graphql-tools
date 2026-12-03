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
package io.micronaut.graphql.tools.client.exceptions;

/**
 * A subscription received a result when its queue of results awaiting delivery was already at the configured limit. The client closes
 * the WebSocket with policy violation code {@value #CLOSE_CODE} and fails the stream.
 *
 * @since 1.0.0
 */
public final class GraphQLSubscriptionOverflowException extends GraphQLSubscriptionException {

    /** The code of this exception. */
    public static final String CODE = "subscription-overflow";

    /** The WebSocket close code used when the pending result limit is exceeded. */
    public static final int CLOSE_CODE = 1008;

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception for a subscription that exceeded its pending result limit.
     *
     * @param maxPendingResults the configured result count limit
     */
    public GraphQLSubscriptionOverflowException(int maxPendingResults) {
        super(CODE, "The pending subscription result limit of " + maxPendingResults + " was exceeded", CLOSE_CODE,
                "Pending result limit exceeded", null);
    }
}
