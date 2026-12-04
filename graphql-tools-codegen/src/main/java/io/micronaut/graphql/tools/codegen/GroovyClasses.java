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

import io.micronaut.graphql.tools.codegen.ir.Field;
import io.micronaut.graphql.tools.codegen.ir.InputField;
import io.micronaut.graphql.tools.codegen.ir.InputType;
import io.micronaut.graphql.tools.codegen.ir.ModelType;
import io.micronaut.graphql.tools.codegen.ir.shared.AppliedDirective;
import io.micronaut.graphql.tools.codegen.ir.shared.Docs;
import io.micronaut.graphql.tools.codegen.ir.shared.Names;
import io.micronaut.sourcegen.javapoet.AnnotationSpec;
import io.micronaut.sourcegen.javapoet.ClassName;
import io.micronaut.sourcegen.javapoet.CodeBlock;
import io.micronaut.sourcegen.javapoet.FieldSpec;
import io.micronaut.sourcegen.javapoet.TypeName;
import io.micronaut.sourcegen.javapoet.TypeSpec;

import javax.lang.model.element.Modifier;
import java.util.List;

/**
 * The Groovy classes with properties that the Groovy emitter writes where Java has a record that the introspection cannot use.
 * Micronaut's Groovy introspection reads the components of a Groovy {@code record} but finds no constructor arguments for it, so
 * an input, which the library builds through the introspection, and a {@code BEAN} model are {@code @Canonical} classes with
 * properties. A property is a field with no modifier: Groovy writes the accessors and {@code @Canonical} the constructors, the
 * equality and the text form. {@code @Canonical} has no member: Micronaut's Groovy annotation reader fails on one.
 */
final class GroovyClasses {

    private static final ClassName CANONICAL = ClassName.get("groovy.transform", "Canonical");

    private GroovyClasses() {
    }

    static TypeSpec.Builder model(ModelType type, Options options, boolean mutable) {
        Names names = type.names();
        TypeSpec.Builder spec = TypeSpec.classBuilder(names.simpleName()).addModifiers(Modifier.PUBLIC, Modifier.FINAL);
        JavaEmitter.generated(spec, options);
        spec.addAnnotation(JavaEmitter.INTROSPECTED);
        JavaEmitter.annotateModel(spec, type.directives(), options);
        if (!names.sdlName().equals(names.simpleName())) {
            spec.addAnnotation(AnnotationSpec.builder(JavaEmitter.GRAPHQL_TYPE).addMember("name", "$S", names.sdlName()).build());
        }
        spec.addAnnotation(CANONICAL);
        JavaEmitter.documentation(spec, type.docs());
        for (Names implemented : type.implemented()) {
            spec.addSuperinterface(ClassName.get(implemented.packageName(), implemented.simpleName()));
        }
        for (Names member : type.memberOf()) {
            spec.addSuperinterface(ClassName.get(member.packageName(), member.simpleName()));
        }
        JavaTypes types = new JavaTypes(options.nullableAnnotation());
        for (Field field : type.fields()) {
            if (field.arguments().isEmpty()) {
                property(spec, field.name(), field.sdlName(), types.component(field), mutable, field.docs(), field.directives(), options);
            }
        }
        return spec;
    }

    static TypeSpec.Builder input(InputType type, Options options) {
        Names names = type.names();
        TypeSpec.Builder spec = TypeSpec.classBuilder(names.simpleName()).addModifiers(Modifier.PUBLIC, Modifier.FINAL);
        JavaEmitter.generated(spec, options);
        spec.addAnnotation(JavaEmitter.INTROSPECTED);
        JavaEmitter.annotateModel(spec, type.directives(), options);
        spec.addAnnotation(CANONICAL);
        JavaEmitter.documentation(spec, type.docs());
        JavaTypes types = new JavaTypes(options.nullableAnnotation());
        for (InputField field : type.fields()) {
            TypeName propertyType = field.omission() ? JavaEmitter.omissionValue(types, field.type()) : types.component(field.type(), false);
            property(spec, field.name(), field.sdlName(), propertyType, true, field.docs(), field.directives(), options);
        }
        return spec;
    }

    private static void property(TypeSpec.Builder spec, String name, String sdlName, TypeName type, boolean mutable, Docs docs,
                                 List<AppliedDirective> directives, Options options) {
        FieldSpec.Builder property = mutable ? FieldSpec.builder(type, name) : FieldSpec.builder(type, name, Modifier.FINAL);
        if (docs.description() != null) {
            property.addJavadoc(CodeBlock.of("$L\n", docs.description()));
        }
        if (docs.deprecation() != null) {
            if (!DeprecatedAnnotationMapping.mapsTo(directives, options, DeprecatedAnnotationMapping.JAVA_ANNOTATION)) {
                property.addAnnotation(JavaEmitter.DEPRECATED);
            }
            if (docs.description() != null) {
                property.addJavadoc(CodeBlock.of("\n"));
            }
            property.addJavadoc(CodeBlock.of("@deprecated $L\n", docs.deprecation().reason()));
        }
        if (!sdlName.equals(name)) {
            property.addAnnotation(JavaEmitter.graphQlField(sdlName));
        }
        JavaEmitter.directiveAnnotations(directives, options).forEach(property::addAnnotation);
        spec.addField(property.build());
    }
}
