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
package example.tck;

import graphql.schema.DataFetchingEnvironment;
import graphql.schema.GraphQLNamedType;
import io.micronaut.context.annotation.Requires;
import io.micronaut.graphql.tools.annotation.GraphQLField;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

/** The fixtures of the TCK scenario {@code type-extensions}. */
public final class TypeExtensionsScenario {

    private TypeExtensionsScenario() {
    }

    @GraphQLType
    public static class ExtensionBook {
        @GraphQLField
        public String environment(DataFetchingEnvironment environment) {
            GraphQLNamedType parentType = (GraphQLNamedType) environment.getParentType();
            return parentType.getName() + "." + environment.getField().getName();
        }

        public String getTitle() {
            return "title";
        }

        public Integer getPages() {
            return 120;
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "type-extensions")
    public static class Queries {

        public String shelf() {
            return "shelf";
        }

        public ExtensionBook extensionBook() {
            return new ExtensionBook();
        }
    }

    @Singleton
    @GraphQLTypeResolver(ExtensionBook.class)
    @Requires(property = "tck.scenario", value = "type-extensions")
    public static class ExtensionBookResolver {

        public String author(ExtensionBook book) {
            return "resolved author";
        }
    }
}
