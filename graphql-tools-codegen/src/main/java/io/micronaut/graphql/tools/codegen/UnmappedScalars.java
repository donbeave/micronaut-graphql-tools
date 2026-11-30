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
 * What a client does with a custom scalar that has no Java class, the value of the {@code unmappedScalars} option.
 */
public enum UnmappedScalars {
    /** An unmapped custom scalar is the error {@code unmapped-scalar}. */
    ERROR,
    /** An unmapped custom scalar is {@code Object} and a {@code unmapped-scalar-object} warning names it. */
    OBJECT
}
