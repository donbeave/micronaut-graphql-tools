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
package io.micronaut.graphql.tools.client.internal;

import io.micronaut.core.annotation.Internal;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.graphql.tools.client.internal.observer.ClientRequestObserver;
import io.micronaut.graphql.tools.client.internal.observer.ClientRequestOutcome;
import io.micronaut.http.HttpHeaders;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * The per-call tokens of the optional observers. It also carries the response-header callback of a session so that an unobserved
 * call keeps the same single callback field and allocates no observation state.
 */
@Internal
final class ClientCallObservation implements Consumer<HttpHeaders> {

    private static final Object FAILED_START = new Object();

    private final ClientRequestObserver[] observers;
    private final Object[] tokens;
    private final @Nullable String operationName;
    private final OperationType operationType;
    private final @Nullable Consumer<HttpHeaders> responseHeadersObserver;
    private int completing;
    private boolean completionSeen;
    private boolean ended;

    private ClientCallObservation(ClientRequestObserver[] observers, Object[] tokens, @Nullable String operationName,
                                 OperationType operationType, @Nullable Consumer<HttpHeaders> responseHeadersObserver) {
        this.observers = observers;
        this.tokens = tokens;
        this.operationName = operationName;
        this.operationType = operationType;
        this.responseHeadersObserver = responseHeadersObserver;
    }

    static @Nullable Consumer<HttpHeaders> start(@Nullable ClientRequestObserver[] observers, @Nullable String operationName,
                                                 @Nullable OperationType operationType,
                                                 @Nullable Consumer<HttpHeaders> responseHeadersObserver) {
        if (observers == null || observers.length == 0) {
            return responseHeadersObserver;
        }
        OperationType requiredType = Objects.requireNonNull(operationType, "operationType");
        Object[] tokens = new Object[observers.length];
        for (int i = 0; i < observers.length; i++) {
            try {
                tokens[i] = Objects.requireNonNull(observers[i].start(operationName, requiredType), "observer token");
            } catch (RuntimeException failure) {
                tokens[i] = FAILED_START;
                log("A GraphQL client request observer failed to start", failure);
            }
        }
        return new ClientCallObservation(observers, tokens, operationName, requiredType, responseHeadersObserver);
    }

    void beginCompletion() {
        synchronized (this) {
            completing++;
        }
    }

    void finishCompletion(boolean accepted, ClientRequestOutcome outcome) {
        boolean notify = false;
        ClientRequestOutcome completedOutcome = outcome;
        synchronized (this) {
            completing--;
            if (accepted) {
                notify = claimEnd();
            } else if (completionSeen && completing == 0 && claimEnd()) {
                completedOutcome = ClientRequestOutcome.ERROR;
                notify = true;
            }
        }
        if (notify) {
            notifyObservers(completedOutcome);
        }
    }

    void completionObserved() {
        boolean notify;
        synchronized (this) {
            completionSeen = true;
            notify = completing == 0 && claimEnd();
        }
        if (notify) {
            notifyObservers(ClientRequestOutcome.ERROR);
        }
    }

    private boolean claimEnd() {
        if (ended) {
            return false;
        }
        ended = true;
        return true;
    }

    private void notifyObservers(ClientRequestOutcome outcome) {
        for (int i = 0; i < observers.length; i++) {
            if (tokens[i] == FAILED_START) {
                continue;
            }
            try {
                observers[i].end(tokens[i], operationName, operationType, outcome);
            } catch (RuntimeException failure) {
                log("A GraphQL client request observer failed to finish", failure);
            }
        }
    }

    private static void log(String message, RuntimeException failure) {
        ObserverLogger.LOG.log(System.Logger.Level.WARNING, message, failure);
    }

    @Override
    public void accept(HttpHeaders headers) {
        if (responseHeadersObserver != null) {
            responseHeadersObserver.accept(headers);
        }
    }

    private static final class ObserverLogger {

        private static final System.Logger LOG = System.getLogger(ClientCallObservation.class.getName());
    }
}
