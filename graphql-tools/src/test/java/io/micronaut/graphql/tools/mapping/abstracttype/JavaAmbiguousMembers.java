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
package io.micronaut.graphql.tools.mapping.abstracttype;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLType;

/** Types whose members are ambiguous between GraphQL type markers. */
public final class JavaAmbiguousMembers {

    private JavaAmbiguousMembers() {
    }

    /** An interface with a label getter that the markers extend. */
    public interface Wrapped {
        String getLabel();
    }

    /** A GraphQL type marker that extends Wrapped. */
    @GraphQLType
    public interface Boxed extends Wrapped {
    }

    /** A second GraphQL type marker that extends Wrapped. */
    @GraphQLType
    public interface Bagged extends Wrapped {
    }

    /** A class that implements both markers. */
    @Introspected
    public static class BoxedAndBagged implements Boxed, Bagged {
        @Override
        public String getLabel() {
            return "both";
        }
    }

    /** A class that implements only Boxed. */
    @Introspected
    public static class OnlyBoxed implements Boxed {
        @Override
        public String getLabel() {
            return "boxed";
        }
    }

    /** A GraphQL type marker that extends Wrapped and names the type of MarkedAndStamped. */
    @GraphQLType
    public interface Marked extends Wrapped {
    }

    /** A second GraphQL type marker that extends Wrapped. */
    @GraphQLType
    public interface Stamped extends Wrapped {
    }

    /** A class that implements Marked and Stamped, with its type set to Marked. */
    @GraphQLType(Marked.class)
    @Introspected
    public static class MarkedAndStamped implements Marked, Stamped {
        @Override
        public String getLabel() {
            return "exact";
        }
    }

}
