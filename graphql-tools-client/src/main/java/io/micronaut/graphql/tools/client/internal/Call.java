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
import io.micronaut.core.type.Argument;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.graphql.tools.client.exceptions.GraphQLTransportException;
import io.micronaut.graphql.tools.client.internal.serde.GraphQLCodec;
import io.micronaut.graphql.tools.client.internal.observer.ClientRequestObserver;
import io.micronaut.graphql.tools.client.internal.observer.ClientRequestOutcome;
import io.micronaut.http.HttpHeaders;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.client.exceptions.HttpClientResponseException;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * One call: it subscribes to the single HTTP response, classifies it and completes with what its {@link Outcome} says, or with the
 * exception that {@link GraphQLResponse#dataOrThrow()} throws. Cancelling it cancels the HTTP call.
 *
 * @param <R> the type of the result
 */
@Internal
final class Call<R> extends CompletableFuture<R> implements Subscriber<HttpResponse<byte[]>> {

    private final GraphQLCodec codec;
    private final Argument<?> responseType;
    private final boolean unwrap;
    private final Outcome outcome;
    private final Consumer<HttpHeaders> observer;
    private volatile Subscription subscription;

    Call(GraphQLCodec codec, Argument<?> responseType, boolean unwrap, Outcome outcome, @Nullable Consumer<HttpHeaders> observer) {
        this.observer = observer;
        this.codec = codec;
        this.responseType = responseType;
        this.unwrap = unwrap;
        this.outcome = outcome;
    }

    Call(GraphQLCodec codec, Argument<?> responseType, boolean unwrap, Outcome outcome, @Nullable Consumer<HttpHeaders> observer,
         ClientRequestObserver[] observers, @Nullable String operationName, @Nullable OperationType operationType) {
        this.observer = observers == null || observers.length == 0 ? observer
                : ClientCallObservation.start(observers, operationName, operationType, observer);
        this.codec = codec;
        this.responseType = responseType;
        this.unwrap = unwrap;
        this.outcome = outcome;
        ClientCallObservation callObservation = clientCallObservation();
        if (callObservation != null) {
            super.whenComplete((result, failure) -> {
                synchronized (this) {
                    callObservation.end(ClientRequestOutcome.ERROR);
                }
            });
        }
    }

    @Override
    public boolean complete(R result) {
        ClientCallObservation observation = clientCallObservation();
        if (observation == null) {
            return super.complete(result);
        }
        synchronized (this) {
            boolean completed = super.complete(result);
            if (completed) {
                observation.end(ClientRequestOutcome.ERROR);
            }
            return completed;
        }
    }

    @Override
    public boolean completeExceptionally(Throwable failure) {
        ClientCallObservation observation = clientCallObservation();
        if (observation == null) {
            return super.completeExceptionally(failure);
        }
        synchronized (this) {
            boolean completed = super.completeExceptionally(failure);
            if (completed) {
                observation.end(ClientRequestOutcome.ERROR);
            }
            return completed;
        }
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        ClientCallObservation observation = clientCallObservation();
        boolean cancelled;
        if (observation == null) {
            cancelled = super.cancel(mayInterruptIfRunning);
        } else {
            synchronized (this) {
                if (isDone()) {
                    return false;
                }
                observation.end(ClientRequestOutcome.ERROR);
                cancelled = super.cancel(mayInterruptIfRunning);
            }
        }
        Subscription current = subscription;
        if (cancelled && current != null) {
            current.cancel();
        }
        return cancelled;
    }

    @Override
    public void onSubscribe(Subscription s) {
        subscription = s;
        if (isDone()) {
            s.cancel();
        } else {
            s.request(1);
        }
    }

    @Override
    public void onNext(HttpResponse<byte[]> response) {
        try {
            observe(response);
            if (isDone()) {
                return;
            }
            finish(ResponseClassifier.classify(codec, responseType, unwrap, response, response.body()));
        } catch (Throwable e) {
            fail(e);
        }
    }

    @Override
    public void onError(Throwable failure) {
        try {
            if (failure instanceof HttpClientResponseException e && e.getResponse() != null) {
                HttpResponse<?> response = e.getResponse();
                observe(response);
                if (isDone()) {
                    return;
                }
                byte[] body = response.getBody(byte[].class).orElse(null);
                finish(ResponseClassifier.classify(codec, responseType, unwrap, response, body));
            } else {
                if (isDone()) {
                    return;
                }
                fail(ResponseClassifier.transportFailure(failure));
            }
        } catch (Throwable e) {
            fail(e);
        }
    }

    private void observe(HttpResponse<?> response) {
        if (observer != null) {
            observer.accept(response.getHeaders());
        }
    }

    void failSynchronously(Throwable failure) {
        if (!fail(failure)) {
            return;
        }
        Subscription current = subscription;
        if (current != null) {
            try {
                current.cancel();
            } catch (Throwable cancelFailure) {
                if (cancelFailure != failure) {
                    failure.addSuppressed(cancelFailure);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void finish(GraphQLResponse<?> response) {
        Object result = switch (outcome) {
            case RESPONSE -> response;
            case DATA -> response.dataOrThrow();
            case NOTHING -> {
                response.dataOrThrow();
                yield null;
            }
        };
        completeObserved((R) result, response.errors().isEmpty() ? ClientRequestOutcome.SUCCESS : ClientRequestOutcome.ERROR);
    }

    @Override
    public void onComplete() {
        if (isDone()) {
            return;
        }
        fail(new GraphQLTransportException("The server sent no response", GraphQLTransportException.NO_STATUS, null, false, null));
    }

    private void completeObserved(R result, ClientRequestOutcome outcome) {
        ClientCallObservation observation = clientCallObservation();
        if (observation == null) {
            super.complete(result);
            return;
        }
        synchronized (this) {
            if (isDone()) {
                return;
            }
            observation.end(outcome);
            super.complete(result);
        }
    }

    private boolean fail(Throwable failure) {
        ClientCallObservation observation = clientCallObservation();
        if (observation == null) {
            return super.completeExceptionally(failure);
        }
        synchronized (this) {
            if (isDone()) {
                return false;
            }
            observation.end(ClientRequestOutcome.ERROR);
            return super.completeExceptionally(failure);
        }
    }

    private @Nullable ClientCallObservation clientCallObservation() {
        return observer instanceof ClientCallObservation observation ? observation : null;
    }
}
