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
package io.micronaut.graphql.tools.codegen;

/**
 * Rewrites the Java source of an annotation member value, as an annotation option states it, into Groovy source with the same meaning:
 * the array initializer {@code {a, b}} is the list {@code [a, b]}, and a {@code $} in a double-quoted string is escaped, because Groovy
 * reads {@code "$name"} as an interpolation.
 */
final class GroovyAnnotationValue {

    private GroovyAnnotationValue() {
    }

    static String of(String java) {
        StringBuilder out = new StringBuilder(java.length());
        char quote = 0;
        for (int i = 0; i < java.length(); i++) {
            char c = java.charAt(i);
            if (quote != 0) {
                if (c == '\\' && i + 1 < java.length()) {
                    out.append(c).append(java.charAt(++i));
                    continue;
                }
                if (c == '$' && quote == '"') {
                    out.append('\\');
                } else if (c == quote) {
                    quote = 0;
                }
                out.append(c);
                continue;
            }
            switch (c) {
                case '"', '\'' -> {
                    quote = c;
                    out.append(c);
                }
                case '{' -> out.append('[');
                case '}' -> out.append(']');
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
