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
package io.micronaut.graphql.tools.binding.internal.rules;

import graphql.language.FieldDefinition;
import graphql.language.ObjectTypeDefinition;
import graphql.language.SourceLocation;
import io.micronaut.core.annotation.Internal;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.binding.BindingCode;
import io.micronaut.graphql.tools.binding.internal.finding.Finding;
import io.micronaut.graphql.tools.binding.internal.finding.SchemaLocation;
import io.micronaut.graphql.tools.binding.internal.model.JClass;
import io.micronaut.graphql.tools.binding.internal.model.JProperty;
import io.micronaut.graphql.tools.binding.internal.model.TypeModel;
import io.micronaut.graphql.tools.binding.internal.schema.SchemaModel;
import io.micronaut.graphql.tools.binding.internal.schema.WrapperRules;

import java.util.ArrayList;
import java.util.List;

/**
 * The findings of the bean properties of a class that an object type can match by name.
 */
@Internal
public final class TypePropertyFindings {

    private TypePropertyFindings() {
    }

    /**
     * A property is read, never invoked, so the startup rejects a reactive type that a property holds: a
     * {@code Publisher} is only adapted from a method.
     *
     * @param schema     the schema
     * @param model      the type model
     * @param type       a class with a bean introspection
     * @param declared   the name that {@code @GraphQLType} declares, or empty
     * @param convention the naming convention of the type classes, or {@code null} for none
     * @return a finding for each property that holds a reactive type, for a field of an object type that the class matches
     */
    public static List<Finding> check(SchemaModel schema, TypeModel model, JClass type, String declared,
                                      @Nullable String convention) {
        List<Finding> findings = new ArrayList<>();
        String simpleName = type.name().substring(Math.max(type.name().lastIndexOf('.'), type.name().lastIndexOf('$')) + 1);
        for (ObjectTypeDefinition object : schema.registry().getTypes(ObjectTypeDefinition.class)) {
            if (schema.rootTypeNames().contains(object.getName()) || !matches(object.getName(), simpleName, declared, convention)) {
                continue;
            }
            for (JProperty property : type.readableProperties()) {
                FieldDefinition field = object.getFieldDefinitions().stream()
                        .filter(it -> it.getName().equals(property.name())).findFirst().orElse(null);
                if (field == null) {
                    continue;
                }
                ReturnVerdict verdict = ResolverClassRules.returnAdaptation(model, schema.registry(), property.type(),
                        field.getType(), true, false, false, false);
                if (verdict.failure() == null && verdict.reactive() != ReturnVerdict.Reactive.NONE) {
                    String coordinate = object.getName() + "." + property.name();
                    findings.add(new Finding(BindingCode.UNSUPPORTED_RETURN_TYPE.getCode(), coordinate,
                            "the return type of " + property.accessorText() + " cannot be bound to " + coordinate + ": "
                                    + WrapperRules.publisherOnProperty(), null, null, location(schema, coordinate), null));
                }
            }
        }
        return findings;
    }

    private static boolean matches(String typeName, String simpleName, String declared, @Nullable String convention) {
        if (!declared.isEmpty()) {
            return declared.equals(typeName);
        }
        return !TypeClassDerivation.matching(typeName, convention, List.of(
                new TypeClassDerivation.Candidate(simpleName, simpleName, ""))).isEmpty() || simpleName.equals(typeName);
    }

    @Nullable
    private static SchemaLocation location(SchemaModel schema, String coordinate) {
        SourceLocation at = schema.locationOf(coordinate).orElse(null);
        if (at != null && at.getLine() > 0) {
            return new SchemaLocation(at.getSourceName() == null ? "schema" : at.getSourceName(), at.getLine(), at.getColumn());
        }
        return null;
    }
}
