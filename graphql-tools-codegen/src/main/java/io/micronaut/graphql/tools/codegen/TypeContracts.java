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
 * How the resolver contracts of the object types are grouped, the value of the {@code typeContracts} option.
 */
public enum TypeContracts {
    /** One contract for each object type, with a method for every resolver field. */
    PER_TYPE,
    /** One contract for each resolver field of an object type. */
    PER_FIELD,
    /** No contract. */
    NONE
}
