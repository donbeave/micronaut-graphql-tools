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
package io.micronaut.graphql.tools.mapping.model;

import io.micronaut.core.annotation.AccessorsStyle;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLInput;
import io.micronaut.graphql.tools.annotation.GraphQLType;

import java.util.List;

/** Model shapes that the mapping specs use: records, sealed types and classes. */
public final class JavaModelShapes {

    private JavaModelShapes() {
    }

    /**
     * An author with a name.
     *
     * @param name the name
     */
    @Introspected
    public record Author(String name) {
    }

    /**
     * A book with a title, a page count, an author and tags.
     *
     * @param title the title
     * @param pages the pages
     * @param author the author
     * @param tags the tags
     */
    @Introspected
    public record Book(String title, int pages, Author author, List<String> tags) {
    }

    /**
     * An input filter for books.
     *
     * @param title the title
     * @param minPages the min pages
     * @param tags the tags
     */
    @GraphQLInput
    public record BookFilter(String title, Integer minPages, List<String> tags) {
    }

    /** A sealed result type with a receipt and a failure. */
    public sealed interface Payload permits Receipt, Failure {
    }

    /**
     * The successful member of Payload.
     *
     * @param code the code
     */
    @Introspected
    @GraphQLType
    public record Receipt(String code) implements Payload {
    }

    /** The failure member of Payload, a sealed interface of timeouts and denials. */
    @Introspected
    @AccessorsStyle(readPrefixes = "")
    public sealed interface Failure extends Payload permits Timeout, Denied {
        String reason();
    }

    /**
     * A failure in which a request ran out of time.
     *
     * @param reason the reason
     * @param seconds the seconds
     */
    @Introspected
    public record Timeout(String reason, int seconds) implements Failure {
    }

    /**
     * A failure in which a request was refused.
     *
     * @param reason the reason
     */
    @Introspected
    public record Denied(String reason) implements Failure {
    }

    /** A sealed interface whose members are Circle and Square. */
    @Introspected
    @AccessorsStyle(readPrefixes = "")
    public sealed interface Shape permits Circle, Square {
        String name();
    }

    /** A sealed interface with a single member, BareMember. */
    @Introspected
    public sealed interface Bare permits BareMember {
        String reason();
    }

    /**
     * The only member of Bare.
     *
     * @param reason the reason
     */
    @Introspected
    public record BareMember(String reason) implements Bare {
    }

    /**
     * A round shape.
     *
     * @param name the name
     * @param radius the radius
     */
    @Introspected
    public record Circle(String name, double radius) implements Shape {
    }

    /**
     * A square shape.
     *
     * @param name the name
     * @param side the side
     */
    @Introspected
    public record Square(String name, double side) implements Shape {
    }

    /** A non-sealed interface that extends Labelled. */
    @Introspected
    @AccessorsStyle(readPrefixes = "")
    public non-sealed interface Named extends Labelled {
        String name();
    }

    /** A sealed interface that only Named extends. */
    public sealed interface Labelled permits Named {
    }

    /**
     * A record that implements Named.
     *
     * @param name the name
     * @param rank the rank
     */
    @Introspected
    public record RecordNamed(String name, int rank) implements Named {
    }

    /** A class that implements Named and has an extra accessor. */
    @Introspected
    public static final class ClassNamed implements Named {
        private final String name;

        public ClassNamed(String name) {
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        public String extra() {
            return "extra-" + name;
        }
    }

}
