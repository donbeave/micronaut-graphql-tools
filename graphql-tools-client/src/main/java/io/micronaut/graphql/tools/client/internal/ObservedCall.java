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
import io.micronaut.graphql.tools.client.OperationType;
import io.micronaut.graphql.tools.client.internal.observer.ClientRequestObserver;
import io.micronaut.graphql.tools.client.internal.observer.ClientRequestOutcome;
import io.micronaut.graphql.tools.client.internal.serde.GraphQLCodec;
import io.micronaut.http.HttpHeaders;

import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A call with observers. The source future has no dependents; its terminal state is committed before observer notification, and
 * the public future is completed only after that notification returns.
 *
 * @param <R> the type of the result
 */
@Internal
final class ObservedCall<R> extends Call<R> {

    private final ClientCallObservation observation;
    private final ResultFuture resultFuture = new ResultFuture();
    private final Object sourceMonitor = new Object();
    private boolean sourceTerminalClaimed;
    private boolean cancellationClaimed;
    private boolean publicCompletionPublished;
    private boolean replacementPending;
    private boolean replacementExceptional;
    private R replacementValue;
    private Throwable replacementFailure;

    ObservedCall(GraphQLCodec codec, Argument<?> responseType, boolean unwrap, Outcome outcome,
                 @Nullable Consumer<HttpHeaders> responseHeadersObserver, ClientRequestObserver[] observers,
                 @Nullable String operationName, @Nullable OperationType operationType) {
        this(codec, responseType, unwrap, outcome,
                ClientCallObservation.start(observers, operationName, operationType, responseHeadersObserver));
    }

    private ObservedCall(GraphQLCodec codec, Argument<?> responseType, boolean unwrap, Outcome outcome,
                         ClientCallObservation observation) {
        super(codec, responseType, unwrap, outcome, observation);
        this.observation = observation;
    }

    @Override
    CompletableFuture<R> resultFuture() {
        return resultFuture;
    }

    @Override
    boolean completeResponse(R result, ClientRequestOutcome requestOutcome) {
        return completeSourceValue(result, requestOutcome);
    }

    @Override
    public boolean complete(R result) {
        return completeSourceValue(result, ClientRequestOutcome.ERROR);
    }

    @Override
    public boolean completeExceptionally(Throwable failure) {
        return completeSourceFailure(Objects.requireNonNull(failure, "failure"));
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        if (resultFuture.isDone()) {
            return resultFuture.isCancelled();
        }
        if (!claimSourceTerminal(true)) {
            synchronized (sourceMonitor) {
                return cancellationClaimed;
            }
        }
        CancellationException cancellation = new CancellationException();
        boolean accepted = super.completeExceptionally(cancellation);
        if (!accepted) {
            return false;
        }
        try {
            publish(null, cancellation, ClientRequestOutcome.ERROR);
        } finally {
            cancelSubscription();
        }
        return true;
    }

    private boolean completeSourceValue(R result, ClientRequestOutcome outcome) {
        if (!claimSourceTerminal(false)) {
            return false;
        }
        if (!super.complete(result)) {
            return false;
        }
        publish(result, null, outcome);
        return true;
    }

    private boolean completeSourceFailure(Throwable failure) {
        if (!claimSourceTerminal(false)) {
            return false;
        }
        if (!super.completeExceptionally(failure)) {
            return false;
        }
        publish(null, failure, ClientRequestOutcome.ERROR);
        return true;
    }

    private boolean claimSourceTerminal(boolean cancellation) {
        synchronized (sourceMonitor) {
            if (sourceTerminalClaimed) {
                return false;
            }
            sourceTerminalClaimed = true;
            cancellationClaimed = cancellation;
            return true;
        }
    }

    private boolean sourceTerminalClaimed() {
        synchronized (sourceMonitor) {
            return sourceTerminalClaimed;
        }
    }

    private void publish(@Nullable R value, @Nullable Throwable failure, ClientRequestOutcome outcome) {
        try {
            observation.end(outcome);
        } finally {
            try {
                if (failure == null) {
                    resultFuture.publishValue(value);
                } else {
                    resultFuture.publishFailure(failure);
                }
            } finally {
                drainReplacements();
            }
        }
    }

    private void applyObtrudedValue(R value) {
        if (claimSourceTerminal(false)) {
            if (super.complete(value)) {
                publish(value, null, ClientRequestOutcome.ERROR);
                return;
            }
        }
        queueOrApplyReplacement(value, null, false);
    }

    private void applyObtrudedException(Throwable failure) {
        Objects.requireNonNull(failure, "failure");
        if (claimSourceTerminal(false)) {
            if (super.completeExceptionally(failure)) {
                publish(null, failure, ClientRequestOutcome.ERROR);
                return;
            }
        }
        queueOrApplyReplacement(null, failure, true);
    }

    private void queueOrApplyReplacement(@Nullable R value, @Nullable Throwable failure, boolean exceptional) {
        synchronized (sourceMonitor) {
            if (!publicCompletionPublished) {
                replacementPending = true;
                replacementExceptional = exceptional;
                replacementValue = value;
                replacementFailure = failure;
                return;
            }
        }
        applyReplacement(value, failure, exceptional);
    }

    private void drainReplacements() {
        while (true) {
            R value;
            Throwable failure;
            boolean exceptional;
            synchronized (sourceMonitor) {
                if (!replacementPending) {
                    publicCompletionPublished = true;
                    return;
                }
                value = replacementValue;
                failure = replacementFailure;
                exceptional = replacementExceptional;
                replacementPending = false;
                replacementValue = null;
                replacementFailure = null;
            }
            applyReplacement(value, failure, exceptional);
        }
    }

    private void applyReplacement(@Nullable R value, @Nullable Throwable failure, boolean exceptional) {
        if (exceptional) {
            resultFuture.applyObtrusion(failure);
        } else {
            resultFuture.applyObtrusion(value);
        }
    }

    private final class ResultFuture extends CompletableFuture<R> {

        @Override
        public boolean complete(R value) {
            return ObservedCall.this.complete(value);
        }

        @Override
        public boolean completeExceptionally(Throwable failure) {
            return ObservedCall.this.completeExceptionally(failure);
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            return ObservedCall.this.cancel(mayInterruptIfRunning);
        }

        @Override
        public CompletableFuture<R> completeAsync(Supplier<? extends R> supplier) {
            return completeAsync(supplier, defaultExecutor());
        }

        @Override
        public CompletableFuture<R> completeAsync(Supplier<? extends R> supplier, Executor executor) {
            Objects.requireNonNull(supplier, "supplier");
            Objects.requireNonNull(executor, "executor");
            executor.execute(() -> {
                if (sourceTerminalClaimed()) {
                    return;
                }
                R value;
                try {
                    value = supplier.get();
                } catch (Throwable failure) {
                    completeExceptionally(failure instanceof CompletionException ? failure : new CompletionException(failure));
                    return;
                }
                complete(value);
            });
            return this;
        }

        @Override
        public void obtrudeValue(R value) {
            ObservedCall.this.applyObtrudedValue(value);
        }

        @Override
        public void obtrudeException(Throwable failure) {
            ObservedCall.this.applyObtrudedException(failure);
        }

        private void publishValue(@Nullable R value) {
            super.complete(value);
        }

        private void publishFailure(Throwable failure) {
            super.completeExceptionally(failure);
        }

        private void applyObtrusion(@Nullable R value) {
            super.obtrudeValue(value);
        }

        private void applyObtrusion(Throwable failure) {
            super.obtrudeException(failure);
        }
    }
}
