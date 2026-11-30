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
 * The package of the request classes of a client, the value of the {@code operationPackages} option. It applies to the client style
 * {@link ClientStyle#APOLLO_LEGACY} only.
 */
public enum OperationPackages {
    /** Every request class is in {@code modelPackage}. */
    MODEL,
    /**
     * A request class is in {@code modelPackage} followed by the dotted directory of its document relative to its operation directory:
     * {@code query/FindBook.graphql} gives {@code <modelPackage>.query}. A document at the root of the operation directory stays in
     * {@code modelPackage}.
     */
    SOURCE
}
