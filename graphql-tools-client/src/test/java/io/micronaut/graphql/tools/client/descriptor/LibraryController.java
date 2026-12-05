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
package io.micronaut.graphql.tools.client.descriptor;

import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.MediaType;
import io.micronaut.http.annotation.Body;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Post;

import java.util.Map;

/**
 * A GraphQL server of a library schema that answers by operation name and keeps the last request body.
 */
@Controller("/library")
public class LibraryController {

    private volatile Map<String, Object> last;
    private volatile String cookie;

    public Map<String, Object> last() {
        return last;
    }

    public String cookie() {
        return cookie;
    }

    @Post("/graphql")
    public HttpResponse<String> post(HttpRequest<?> request, @Body Map<String, Object> body) {
        last = body;
        cookie = request.getHeaders().get("Cookie");
        String operation = String.valueOf(body.get("operationName"));
        @SuppressWarnings("unchecked")
        Map<String, Object> variables = (Map<String, Object>) body.getOrDefault("variables", Map.of());
        String json;
        int status = 200;
        switch (operation) {
            case "FindBook" -> {
                String id = String.valueOf(variables.get("id"));
                json = "missing".equals(id)
                        ? "{\"data\":{\"book\":null},\"errors\":[{\"message\":\"No book " + id + "\",\"path\":[\"book\"],\"extensions\":{\"code\":\"NOT_FOUND\"}}]}"
                        : "{\"data\":{\"book\":{\"id\":\"" + id + "\",\"title\":\"Dune\",\"genre\":\"NOVEL\",\"tags\":[\"a\",null]}}}";
            }
            case "AddBook" -> {
                @SuppressWarnings("unchecked")
                Map<String, Object> input = (Map<String, Object>) variables.get("input");
                json = "{\"data\":{\"addBook\":{\"id\":\"7\",\"title\":\"" + input.get("title") + "\",\"genre\":\"" + input.get("genre")
                        + "\",\"tags\":null}},\"extensions\":{\"cost\":2,\"dryRun\":" + variables.containsKey("dryRun") + "}}";
            }
            case "ShelfSummary" -> {
                json = "{\"data\":{\"books\":3,\"latest\":null}}";
            }
            default -> {
                status = 400;
                json = "{\"errors\":[{\"message\":\"Unknown operation\"}]}";
            }
        }
        return HttpResponse.status(io.micronaut.http.HttpStatus.valueOf(status)).header("X-Library", "yes").contentType(MediaType.APPLICATION_JSON_TYPE).body(json);
    }
}
