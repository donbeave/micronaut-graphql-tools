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

import io.micronaut.graphql.tools.codegen.Language;

import java.util.Locale;

/**
 * The name conversions of generated client code are the same in every style. {@link #of(String)} makes variable names valid Java
 * identifiers, so the wire name stays the name of the schema or of the document. {@link #operationMethodName(String)} keeps the
 * operation-derived method name for validation before the interface is emitted.
 */
public final class ClientIdentifiers {

    private ClientIdentifiers() {
    }

    /**
     * The identifier of a name.
     *
     * @param name the name in the schema or in the document
     * @return the name itself when it needs no change, else the escaped name
     */
    public static String of(String name) {
        String lowered = name;
        if (!name.isEmpty() && Character.isUpperCase(name.charAt(0))) {
            lowered = name.substring(0, 1).toLowerCase(Locale.ROOT) + name.substring(1);
        }
        return ReservedNames.languageOf(Language.JAVA, lowered) != null ? lowered + "_" : lowered;
    }

    /**
     * The method name of a generated client interface operation.
     *
     * @param operation the operation name
     * @return the operation name with its first character in lower case
     */
    public static String operationMethodName(String operation) {
        return !operation.isEmpty() && Character.isUpperCase(operation.charAt(0))
                ? operation.substring(0, 1).toLowerCase(Locale.ROOT) + operation.substring(1)
                : operation;
    }

    /**
     * Whether the identifier of a name differs from the name, so that the generated code must say the wire name.
     *
     * @param name the name in the schema or in the document
     * @return {@code true} when {@link #of(String)} changes the name
     */
    public static boolean renamed(String name) {
        return !of(name).equals(name);
    }
}
