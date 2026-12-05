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

import com.squareup.kotlinpoet.ClassName;
import com.squareup.kotlinpoet.ParameterizedTypeName;
import com.squareup.kotlinpoet.TypeName;
import io.micronaut.graphql.tools.codegen.internal.KotlinJvmTypes;
import io.micronaut.graphql.tools.codegen.ir.ContractMethod;
import io.micronaut.graphql.tools.codegen.ir.Field;
import io.micronaut.graphql.tools.codegen.ir.shared.ResultShape;
import io.micronaut.graphql.tools.codegen.ir.shared.TypeRef;

import java.util.List;

/**
 * The Kotlin type of an IR type reference. Nullability is the Kotlin {@code ?}: a nullable position is {@code T?}, everything else
 * is {@code T}, so a non-null {@code Int}, {@code Float} or {@code Boolean} in a direct value position is a primitive on the JVM
 * and every list element and type argument is a reference type, as in the Java output. A list is a {@code kotlin.collections.List}.
 */
final class KotlinTypes {

    static final ClassName STRING = new ClassName("kotlin", "String");
    static final ClassName ANY = new ClassName("kotlin", "Any");
    static final ClassName INT = new ClassName("kotlin", "Int");
    static final ClassName DOUBLE = new ClassName("kotlin", "Double");
    static final ClassName BOOLEAN = new ClassName("kotlin", "Boolean");
    static final ClassName LIST = new ClassName("kotlin.collections", "List");
    static final ClassName DATA_FETCHER_RESULT = new ClassName("graphql.execution", "DataFetcherResult");
    static final ClassName OPTIONAL = new ClassName("java.util", "Optional");

    /**
     * The type of a value in a direct position.
     *
     * @param type the type of the value
     * @return the Kotlin type
     */
    TypeName component(TypeRef type) {
        return reference(type, type.isNullable());
    }

    /**
     * The type of a model property: the type of the field, with the value, or each element of a list, in a
     * {@code DataFetcherResult} when a {@code dataFetcherResultFields} entry selects the field.
     *
     * @param field the field
     * @return the Kotlin type
     */
    TypeName component(Field field) {
        TypeRef type = field.type();
        if (field.result() == ResultShape.ELEMENTS) {
            TypeRef.ListOf list = (TypeRef.ListOf) type;
            return ParameterizedTypeName.get(LIST, ParameterizedTypeName.get(DATA_FETCHER_RESULT, component(list.element())))
                    .copy(type.isNullable(), List.of());
        }
        if (field.result() == ResultShape.VALUE) {
            return ParameterizedTypeName.get(DATA_FETCHER_RESULT, component(type)).copy(false, List.of());
        }
        return component(type);
    }

    /**
     * The type that a contract method returns before the wrapper of the method: the nullable type in an {@code Optional} when the
     * method asks for it, and the value, or each element of a list, in a {@code DataFetcherResult}.
     *
     * @param method the method
     * @return the Kotlin type
     */
    TypeName returned(ContractMethod method) {
        TypeRef type = method.returns();
        TypeName value;
        if (method.result() == ResultShape.ELEMENTS) {
            TypeRef.ListOf list = (TypeRef.ListOf) type;
            value = ParameterizedTypeName.get(LIST, ParameterizedTypeName.get(DATA_FETCHER_RESULT, component(list.element())));
            value = value.copy(type.isNullable() && !method.optional(), List.of());
        } else {
            value = method.optional() ? wrapped(type) : component(type);
        }
        if (method.optional()) {
            value = ParameterizedTypeName.get(OPTIONAL, value);
        }
        return method.result() == ResultShape.VALUE ? ParameterizedTypeName.get(DATA_FETCHER_RESULT, value) : value;
    }

    /**
     * The type that a generic wrapper or an {@code ArgumentValue} holds: the value without the nullability of the outermost level,
     * because the wrapper tells the states apart, and with the nullability of every list element.
     *
     * @param type the type of the position
     * @return the Kotlin type
     */
    TypeName wrapped(TypeRef type) {
        return reference(type, false);
    }

    /**
     * The type of a type argument that is not a position of the model: not nullable at any level.
     *
     * @param type the type
     * @return the Kotlin type
     */
    TypeName plain(TypeRef type) {
        if (type instanceof TypeRef.ListOf list) {
            return ParameterizedTypeName.get(LIST, plain(list.element()));
        }
        return erased(type).copy(false, List.of());
    }

    private TypeName reference(TypeRef type, boolean nullable) {
        TypeName name = type instanceof TypeRef.ListOf list
                ? ParameterizedTypeName.get(LIST, reference(list.element(), list.element().isNullable()))
                : erased(type);
        return name.copy(nullable, List.of());
    }

    static ClassName className(String packageName, String simpleName) {
        String[] path = simpleName.split("\\.");
        return new ClassName(packageName, path);
    }

    static ClassName of(String qualifiedName) {
        return className(KotlinJvmTypes.kotlinName(qualifiedName));
    }

    /**
     * The class of a configured qualified name. KotlinPoet infers nested types from uppercase name segments; when that inference fails
     * for a lowercase simple name, the final segment is the class name and the preceding segments are its package.
     *
     * @param qualifiedName the qualified name of the class
     * @return the class
     */
    static ClassName className(String qualifiedName) {
        try {
            return ClassName.bestGuess(qualifiedName);
        } catch (IllegalArgumentException exception) {
            int separator = qualifiedName.lastIndexOf('.');
            if (separator <= 0 || separator == qualifiedName.length() - 1) {
                throw exception;
            }
            return new ClassName(qualifiedName.substring(0, separator), qualifiedName.substring(separator + 1));
        }
    }

    private static ClassName erased(TypeRef type) {
        if (type instanceof TypeRef.Builtin builtin) {
            return switch (builtin.scalar()) {
                case ID, STRING -> STRING;
                case INT -> INT;
                case FLOAT -> DOUBLE;
                case BOOLEAN -> BOOLEAN;
            };
        } else if (type instanceof TypeRef.Mapped mapped) {
            return of(mapped.className());
        }
        TypeRef.Reference reference = (TypeRef.Reference) type;
        return className(reference.target().packageName(), reference.target().simpleName());
    }
}
