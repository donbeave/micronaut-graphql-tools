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
package io.micronaut.graphql.tools.gradle.options;

/**
 * Which name constants are generated. The constant names are the values of the generator's option of the same name.
 */
public enum NameConstants {

    /** No constants. */
    NONE,
    /** Constants for the type names. */
    TYPES,
    /** Constants for the type and field names, the default. */
    FIELDS
}
