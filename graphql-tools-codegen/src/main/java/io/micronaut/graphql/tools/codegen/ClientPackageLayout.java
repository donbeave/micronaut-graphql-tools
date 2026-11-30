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
 * Where the generated types of a client are written, the value of the {@code clientPackageLayout} option. It applies to the client
 * style {@link ClientStyle#APOLLO_LEGACY} only; the other styles write one package.
 */
public enum ClientPackageLayout {
    /** One package: the request classes, the inputs, the enums, the scalar codecs and the fragments are in {@code modelPackage}. */
    FLAT,
    /**
     * Three packages: the request classes (see {@link OperationPackages}) are in {@code modelPackage}, the inputs, the enums and the
     * scalar codecs are in {@code typePackage}, and the fragments are in {@code fragmentPackage}.
     */
    SPLIT
}
