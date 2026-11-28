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
 * How a generated input type shows that a nullable field was left out of a request, the value of the {@code inputOmission} option.
 */
public enum InputOmission {
    /** A nullable field is a component of its own type, annotated as nullable; a left-out field and an explicit {@code null} are both {@code null}. */
    NONE,
    /** A selected nullable field is an {@code ArgumentValue} component, which tells a left-out field from an explicit {@code null}. */
    ARGUMENT_VALUE
}
