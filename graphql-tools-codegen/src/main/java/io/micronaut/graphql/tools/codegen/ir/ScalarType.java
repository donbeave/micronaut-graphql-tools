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
package io.micronaut.graphql.tools.codegen.ir;

import io.micronaut.graphql.tools.codegen.Origin;
import io.micronaut.graphql.tools.codegen.ScalarWireForm;
import io.micronaut.graphql.tools.codegen.ir.shared.AppliedDirective;
import io.micronaut.graphql.tools.codegen.ir.shared.Docs;
import io.micronaut.graphql.tools.codegen.ir.shared.Names;

import java.util.List;
import java.util.Objects;

/**
 * A custom scalar that the {@code typeMappings} option maps to a class. A scalar without a mapping is a diagnostic and has no
 * node. No source file is generated for a scalar; the node carries its name for the name constants and its documentation.
 *
 * @param names      the SDL name and the name in the model package
 * @param docs       the description and the deprecation
 * @param className  the qualified name of the class that the scalar is mapped to
 * @param wire       the wire form of the scalar in mode {@code CLIENT}, or {@code null} when it has none
 * @param codec      the qualified name of the {@code scalarCodecs} class that reads and writes the scalar, or {@code null}
 * @param directives the applied directives, without {@code @deprecated}
 * @param origin     where the scalar is defined
 */
public record ScalarType(Names names, Docs docs, String className, ScalarWireForm wire, String codec,
                         List<AppliedDirective> directives, Origin origin) {

    /** The suffix of the name of the class that reads and writes the scalar when it has a wire form. */
    public static final String CODEC_SUFFIX = "Wire";

    /**
     * Creates a scalar type that has no wire form.
     *
     * @param names      the SDL name and the name in the model package
     * @param docs       the description and the deprecation
     * @param className  the qualified name of the class that the scalar is mapped to
     * @param directives the applied directives, without {@code @deprecated}
     * @param origin     where the scalar is defined
     */
    public ScalarType(Names names, Docs docs, String className, List<AppliedDirective> directives, Origin origin) {
        this(names, docs, className, null, null, directives, origin);
    }

    /**
     * Creates a scalar type, keeping an immutable copy of the list.
     */
    public ScalarType {
        Objects.requireNonNull(names, "names");
        Objects.requireNonNull(docs, "docs");
        Objects.requireNonNull(className, "className");
        Objects.requireNonNull(origin, "origin");
        directives = List.copyOf(directives);
    }

    /**
     * Whether a class reads and writes the scalar: the generated codec of its wire form or the {@code scalarCodecs} class.
     *
     * @return whether the scalar has a codec
     */
    public boolean hasCodec() {
        return wire != null || codec != null;
    }

    /**
     * The simple name of the class that reads and writes the scalar, in the package of {@link #names()}.
     *
     * @return the name
     */
    public String codecName() {
        return names.simpleName() + CODEC_SUFFIX;
    }
}
