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
 * The emitters of the languages that have one. A language without an emitter produces no source file yet.
 */
final class Emitters {

    private Emitters() {
    }

    /**
     * Finds the emitter of a language.
     *
     * @param language the value of the {@code language} option
     * @return the emitter, or {@code null} when the language has none yet
     */
    static Emitter forLanguage(Language language) {
        return forLanguage(language, null);
    }

    static Emitter forLanguage(Language language, JavaLangCollisions collisions) {
        return switch (language) {
            case JAVA -> new JavaEmitter(false, collisions);
            case KOTLIN -> new KotlinEmitter();
            case GROOVY -> new JavaEmitter(true, collisions);
            default -> null;
        };
    }
}
