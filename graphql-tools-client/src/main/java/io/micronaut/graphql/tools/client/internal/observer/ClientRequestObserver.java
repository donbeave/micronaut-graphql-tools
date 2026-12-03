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
package io.micronaut.graphql.tools.client.internal.observer;

import io.micronaut.core.annotation.Internal;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.client.OperationType;

/**
 * Observes one client call from dispatch through response classification.
 */
@Internal
public interface ClientRequestObserver {

    /**
     * Called immediately before the HTTP exchange starts.
     *
     * @param operationName the operation name, or null for an anonymous operation
     * @param operationType the operation type
     * @return a token passed to {@link #end(Object, String, OperationType, ClientRequestOutcome)}
     */
    Object start(@Nullable String operationName, OperationType operationType);

    /**
     * Called once when the call returns a response, fails or is cancelled.
     *
     * @param token the value returned by {@link #start(String, OperationType)}
     * @param operationName the operation name, or null for an anonymous operation
     * @param operationType the operation type
     * @param outcome the response or failure outcome
     */
    void end(Object token, @Nullable String operationName, OperationType operationType, ClientRequestOutcome outcome);
}
