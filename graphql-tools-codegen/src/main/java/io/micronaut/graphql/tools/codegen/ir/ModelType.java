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
import io.micronaut.graphql.tools.codegen.ir.shared.AppliedDirective;
import io.micronaut.graphql.tools.codegen.ir.shared.Docs;
import io.micronaut.graphql.tools.codegen.ir.shared.Names;

import java.util.List;
import java.util.Objects;

/**
 * An object type that is generated as a model (a record or a bean). The root operation types are not models: they are
 * {@link ResolverContract}s.
 *
 * @param names       the SDL name and the generated name
 * @param docs        the description and the deprecation
 * @param fields      the fields in schema order, the fields of an extension after those of the base definition
 * @param memberOf    the unions that list this type as a member, in schema order; only the unions that are generated
 * @param implemented the interfaces that the type implements, in schema order; only the interfaces that are generated
 * @param directives  the applied directives, without {@code @deprecated}
 * @param origin      where the type is defined
 * @param fragments   the record that holds the fragments of a client result, or {@code null} when the type spreads none: the type has
 *                    a component of that type, which the reply does not hold, and the emitter reads the fragment records of the
 *                    holder from the same object as the other components
 */
public record ModelType(Names names, Docs docs, List<Field> fields, List<Names> memberOf, List<Names> implemented,
                        List<AppliedDirective> directives, Origin origin, Names fragments) {

    /**
     * Creates a model type that has no fragment holder.
     *
     * @param names       the SDL name and the generated name
     * @param docs        the description and the deprecation
     * @param fields      the fields
     * @param memberOf    the unions that list this type as a member
     * @param implemented the interfaces that the type implements
     * @param directives  the applied directives
     * @param origin      where the type is defined
     */
    public ModelType(Names names, Docs docs, List<Field> fields, List<Names> memberOf, List<Names> implemented,
                     List<AppliedDirective> directives, Origin origin) {
        this(names, docs, fields, memberOf, implemented, directives, origin, null);
    }

    /**
     * Creates a model type, keeping immutable copies of the lists.
     */
    public ModelType {
        Objects.requireNonNull(names, "names");
        Objects.requireNonNull(docs, "docs");
        Objects.requireNonNull(origin, "origin");
        fields = List.copyOf(fields);
        memberOf = List.copyOf(memberOf);
        implemented = List.copyOf(implemented);
        directives = List.copyOf(directives);
    }
}
