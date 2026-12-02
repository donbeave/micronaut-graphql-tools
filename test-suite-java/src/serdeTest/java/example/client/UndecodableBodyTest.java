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

import com.sun.net.httpserver.HttpServer;
import io.micronaut.graphql.tools.client.GraphQLError;
import io.micronaut.graphql.tools.client.GraphQLHttpClient;
import io.micronaut.graphql.tools.client.GraphQLRequest;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import io.micronaut.graphql.tools.client.GraphQLSession;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.exceptions.GraphQLClientException;
import io.micronaut.graphql.tools.client.exceptions.GraphQLTransportException;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import io.micronaut.test.support.TestPropertyProvider;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@MicronautTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UndecodableBodyTest implements TestPropertyProvider {

    private HttpServer server;
    private volatile int status;
    private volatile String body;

    @Inject
    @GraphQLClient("proxy")
    GraphQLHttpClient client;

    @Override
    public Map<String, String> getProperties() {
        try {
            server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        server.createContext("/", exchange -> {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return Map.of("micronaut.server.port", "-1", "micronaut.http.services.proxy.read-timeout", "30s",
                "micronaut.http.services.proxy.url", "http://localhost:" + server.getAddress().getPort());
    }

    @AfterAll
    void stop() {
        server.stop(0);
    }

    private Throwable failureOfASessionCall(int answerStatus, String answerBody) throws Exception {
        status = answerStatus;
        body = answerBody;
        GraphQLSession session = client.newSession();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            ExecutionException e = assertThrows(ExecutionException.class,
                    () -> executor.submit(() -> session.executeBlocking(GraphQLRequest.builder().document("{ a }").build())).get(2, TimeUnit.SECONDS));
            return e.getCause();
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void aPlainTextBodyDeclaredAsJsonOnAFailureStatusIsATransportFailure() throws Exception {
        // tag::plain-body[]
        GraphQLTransportException e = assertInstanceOf(GraphQLTransportException.class, failureOfASessionCall(502, "Bad Gateway"));

        assertEquals(502, e.getStatus());
        assertEquals("Bad Gateway", e.getBody());
        assertTrue(e.getHeaders().get("Content-Type").startsWith("application/json"));
        // end::plain-body[]
    }

    @Test
    void theBodyOfAFailureIsBounded() throws Exception {
        GraphQLTransportException e = assertInstanceOf(GraphQLTransportException.class, failureOfASessionCall(502, "x".repeat(100_000)));

        assertEquals(GraphQLTransportException.MAX_BODY_LENGTH, e.getBody().length());
    }

    @Test
    void aSuccessStatusWithAnInvalidJsonBodyIsADecodeError() throws Exception {
        GraphQLClientException e = assertInstanceOf(GraphQLClientException.class, failureOfASessionCall(200, "{\"data\": nope}"));

        assertEquals("decode-error", e.getCode());
    }

    @Test
    void aSuccessStatusWithAPlainTextBodyIsATransportFailure() throws Exception {
        GraphQLTransportException e = assertInstanceOf(GraphQLTransportException.class, failureOfASessionCall(200, "OK"));

        assertEquals(200, e.getStatus());
        assertEquals("OK", e.getBody());
    }

    @Test
    void aGraphQLBodyOnAFailureStatusIsAResponse() {
        status = 502;
        body = "{\"errors\":[{\"message\":\"upstream\"}]}";

        GraphQLResponse<Map<String, Object>> response = client.executeBlocking(GraphQLRequest.builder().document("{ a }").build());

        assertEquals(502, response.httpResponse().code());
        assertEquals("upstream", response.errors().get(0).message());
    }

    @Test
    void aFailureStatusPreservesPartialDataAndGraphQLErrors() {
        status = 502;
        body = """
                {
                  "data": {"book": {"title": "The Odyssey"}, "featuredBook": null},
                  "errors": [{"message": "Featured book is unavailable", "path": ["featuredBook"]}]
                }
                """;

        GraphQLResponse<Map<String, Object>> response = client.executeBlocking(GraphQLRequest.builder()
                .document("{ book { title } featuredBook { title } }").build());

        assertEquals(502, response.httpResponse().code());
        assertEquals(Map.of("title", "The Odyssey"), response.data().get("book"));
        assertEquals(List.of(new GraphQLError("Featured book is unavailable", List.of(), List.of("featuredBook"), Map.of())), response.errors());
    }
}
