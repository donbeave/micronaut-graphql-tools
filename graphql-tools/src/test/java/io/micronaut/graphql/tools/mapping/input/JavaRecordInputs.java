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
package io.micronaut.graphql.tools.mapping.input;

import io.micronaut.graphql.tools.input.ArgumentValue;
import io.micronaut.graphql.tools.annotation.GraphQLInput;

import java.util.List;

/** Record inputs with plain and ArgumentValue fields, and a helper that describes an ArgumentValue. */
public final class JavaRecordInputs {

    private JavaRecordInputs() {
    }

    /**
     * A record input with a required and an optional field.
     *
     * @param name the name
     * @param count the count
     * @param limit the limit
     */
    @GraphQLInput
    public record Plain(String name, int count, Integer limit) {
    }

    /**
     * A record input with an ArgumentValue note.
     *
     * @param sku the sku
     * @param note the note
     */
    @GraphQLInput
    public record Line(String sku, ArgumentValue<String> note) {
    }

    /**
     * A record input that nests a Line and a list of Lines.
     *
     * @param id the id
     * @param first the first
     * @param lines the lines
     * @param memo the memo
     */
    @GraphQLInput
    public record Order(String id, Line first, List<Line> lines, ArgumentValue<String> memo) {
    }

    public static String show(ArgumentValue<String> value) {
        return value.isOmitted() ? "omitted" : value.isNull() ? "null" : "value(" + value.getRequired() + ")";
    }

}
