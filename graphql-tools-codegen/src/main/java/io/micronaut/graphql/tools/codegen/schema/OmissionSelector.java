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
package io.micronaut.graphql.tools.codegen.schema;

/**
 * A selector of the option {@code omissionFields}: {@code Type.field}, where either part may be {@code *}.
 */
final class OmissionSelector {

    private OmissionSelector() {
    }

    static boolean matches(String selector, String type, String field) {
        int dot = selector.indexOf('.');
        return part(selector.substring(0, dot), type) && part(selector.substring(dot + 1), field);
    }

    private static boolean part(String pattern, String name) {
        return pattern.equals("*") || pattern.equals(name);
    }
}
