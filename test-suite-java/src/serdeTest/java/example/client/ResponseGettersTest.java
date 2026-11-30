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

import io.micronaut.graphql.tools.client.GraphQLError;
import io.micronaut.graphql.tools.client.GraphQLResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The JavaBean getters of the response: the same values as the record accessors, with no errors as null.
 */
class ResponseGettersTest {

    @Test
    void theGettersReadTheDataAndTheErrors() {
        GraphQLResponse<String> ok = new GraphQLResponse<>("value", true, List.of(), Map.of(), null);
        assertEquals("value", ok.getData());
        assertNull(ok.getErrors());
        assertTrue(ok.errors().isEmpty());

        GraphQLResponse<String> failed = new GraphQLResponse<>(null, true, List.of(new GraphQLError("boom", List.of(), List.of(), Map.of())), Map.of(), null);
        assertNull(failed.getData());
        assertEquals(1, failed.getErrors().size());
        assertEquals(failed.errors(), failed.getErrors());
    }
}
