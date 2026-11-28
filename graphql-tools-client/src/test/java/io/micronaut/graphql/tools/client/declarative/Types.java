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
package io.micronaut.graphql.tools.client.declarative;

import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;

import java.util.List;

/**
 * The types of the declarative client specs.
 */
public final class Types {

    private Types() {
    }

    @Serdeable
    public record Book(String title, int pages, Long id) {
    }

    @Serdeable
    public record Pair(int a, int b) {
    }

    @Serdeable
    public record Filter(String name, List<String> tags) {
    }

    @Serdeable
    public record Patch(InputValue<String> name, InputValue<Integer> pages, InputValue<List<String>> tags, InputValue<Patch> nested) {
    }

    @Serdeable
    public enum Sort {
        TITLE, PAGES
    }
}
