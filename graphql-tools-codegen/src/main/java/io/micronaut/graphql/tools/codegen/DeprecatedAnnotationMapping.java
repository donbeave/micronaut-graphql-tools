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

import io.micronaut.graphql.tools.codegen.ir.shared.AppliedDirective;

import java.util.List;

/**
 * Checks whether an applied {@code @deprecated} directive maps to the language's built-in deprecation annotation.
 */
final class DeprecatedAnnotationMapping {

    static final String JAVA_ANNOTATION = "java.lang.Deprecated";
    static final String KOTLIN_ANNOTATION = "kotlin.Deprecated";

    private static final String DIRECTIVE = "deprecated";

    private DeprecatedAnnotationMapping() {
    }

    static boolean mapsTo(List<AppliedDirective> directives, Options options, String annotationClassName) {
        String text = options.directiveAnnotations().get(DIRECTIVE);
        if (text == null) {
            return false;
        }
        for (AppliedDirective directive : directives) {
            if (directive.name().equals(DIRECTIVE)) {
                return AnnotationTemplate.parse(text).getClassName().equals(annotationClassName);
            }
        }
        return false;
    }
}
