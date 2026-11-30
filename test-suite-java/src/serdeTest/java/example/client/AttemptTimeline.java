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
package example.client;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.RequestFilter;
import io.micronaut.http.annotation.ResponseFilter;
import io.micronaut.http.annotation.ServerFilter;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.opentest4j.AssertionFailedError;

/**
 * Records every request and response of the GraphQL endpoint with its time and thread, so that a failed test explains itself:
 * {@link #diagnose} rethrows a failure with the timeline of the attempts, the time the test took and the state of the
 * event loop and executor threads.
 */
@ServerFilter("/graphql")
public class AttemptTimeline {

    private static final long DEADLINE_SECONDS = 60;

    private final ConcurrentLinkedQueue<String> events = new ConcurrentLinkedQueue<>();
    private volatile long started = System.nanoTime();

    @RequestFilter
    public void request(HttpRequest<?> request) {
        events.add(stamp() + " server received " + request.getMethodName() + " " + request.getPath());
    }

    @ResponseFilter
    public void response(HttpResponse<?> response) {
        events.add(stamp() + " server answered " + response.status().getCode());
    }

    public <T> T diagnose(String test, Supplier<T> body) {
        events.clear();
        started = System.nanoTime();
        try {
            return CompletableFuture.supplyAsync(body).get(DEADLINE_SECONDS, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            throw failed(test, e.getCause());
        } catch (Throwable failure) {
            throw failed(test, failure);
        }
    }

    private AssertionFailedError failed(String test, Throwable failure) {
        return new AssertionFailedError(test + " failed after " + elapsed() + " ms: " + failure
                + "\nserver timeline:\n" + String.join("\n", events) + "\nthreads:\n" + threads(), failure);
    }

    public void diagnose(String test, Runnable body) {
        diagnose(test, () -> {
            body.run();
            return null;
        });
    }

    private String stamp() {
        return String.format("%6d ms [%s]", elapsed(), Thread.currentThread().getName());
    }

    private long elapsed() {
        return (System.nanoTime() - started) / 1_000_000;
    }

    private static String threads() {
        List<String> lines = Thread.getAllStackTraces().entrySet().stream()
                .filter(e -> e.getKey().getName().matches(".*(EventLoop|executor|Test worker|scheduled|ForkJoinPool|pool).*"))
                .map(e -> e.getKey().getName() + " " + e.getKey().getState() + " " + java.util.Arrays.stream(e.getValue()).limit(14)
                        .map(StackTraceElement::toString).collect(Collectors.joining(" < ")))
                .sorted()
                .collect(Collectors.toList());
        return String.join("\n", lines);
    }

}
