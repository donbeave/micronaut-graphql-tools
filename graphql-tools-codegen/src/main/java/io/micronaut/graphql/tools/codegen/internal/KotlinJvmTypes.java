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
package io.micronaut.graphql.tools.codegen.internal;

import io.micronaut.graphql.tools.codegen.ir.shared.TypeRef;
import io.micronaut.graphql.tools.codegen.ir.shared.BuiltinScalar;

import java.util.Map;

/** Kotlin scalar name translation and direct JVM slot widths shared by lowering and emission. */
public final class KotlinJvmTypes {

    private static final Map<String, String> JAVA_LANG = Map.ofEntries(
            Map.entry("java.lang.String", "kotlin.String"),
            Map.entry("java.lang.Object", "kotlin.Any"),
            Map.entry("java.lang.Integer", "kotlin.Int"),
            Map.entry("java.lang.Long", "kotlin.Long"),
            Map.entry("java.lang.Short", "kotlin.Short"),
            Map.entry("java.lang.Byte", "kotlin.Byte"),
            Map.entry("java.lang.Double", "kotlin.Double"),
            Map.entry("java.lang.Float", "kotlin.Float"),
            Map.entry("java.lang.Boolean", "kotlin.Boolean"),
            Map.entry("java.lang.Character", "kotlin.Char"),
            Map.entry("java.lang.Number", "kotlin.Number"),
            Map.entry("java.lang.CharSequence", "kotlin.CharSequence"));

    private KotlinJvmTypes() {
    }

    /**
     * Translates a Java language type to its Kotlin name when Kotlin has a corresponding built-in type.
     *
     * @param qualifiedName the qualified name of the class
     * @return the Kotlin name, or the name itself when there is no built-in type
     */
    public static String kotlinName(String qualifiedName) {
        return JAVA_LANG.getOrDefault(qualifiedName, qualifiedName);
    }

    /**
     * The JVM parameter width of a Kotlin position whose outer nullability is preserved by the emitter.
     *
     * @param type the type of the position
     * @return the number of JVM parameter slots, one or two
     */
    public static int positionSlots(TypeRef type) {
        if (type.isNullable()) {
            return 1;
        }
        if (type instanceof TypeRef.Builtin builtin) {
            return builtin.scalar() == BuiltinScalar.FLOAT ? 2 : 1;
        }
        if (type instanceof TypeRef.Mapped mapped) {
            String kotlinName = kotlinName(mapped.className());
            return kotlinName.equals("kotlin.Long") || kotlinName.equals("kotlin.Double") ? 2 : 1;
        }
        return 1;
    }
}
