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
 * The shapes of a generated client, the value of the {@code clientStyle} option. A style copies shapes only: the generated code never
 * imports or implements a type of another client library. One generation writes one style, into one package.
 */
public enum ClientStyle {
    /** The record style: flat names, one variables record for each operation and the payload of the operation as its result. */
    DEFAULT,
    /**
     * The shapes of the older generated-types client libraries: a request class named {@code <Operation>Query},
     * {@code <Operation>Mutation} or {@code <Operation>Subscription} that holds the types of its operation as nested types, with the
     * variables in {@code Variables} and the {@code data} object in {@code Data}.
     */
    APOLLO_LEGACY
}
