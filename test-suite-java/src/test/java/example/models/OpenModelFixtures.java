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
package example.models;

import graphql.schema.idl.SchemaParser;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.AccessorsStyle;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import io.micronaut.graphql.tools.customizer.GraphQLTypeDefinitionRegistryCustomizer;
import jakarta.inject.Singleton;

import java.util.List;

// The open model interface that the generator writes for an object type that interfaceTypes selects (#123): implemented by a
// hand-written class and by a record.
@Factory
public class OpenModelFixtures {

    // the marker directive is listed as inert, so the startup accepts it
    public static final String OPEN = "open-model";
    // the marker directive is not listed
    public static final String UNLISTED = "open-model-unlisted";
    // a field that the implementation declares is moved to a type resolver
    public static final String RESOLVED = "open-model-resolved";

    @Bean
    @Singleton
    @Requires(env = {OPEN, UNLISTED})
    GraphQLTypeDefinitionRegistryCustomizer schema() {
        return registry -> registry.merge(new SchemaParser().parse(
                "directive @open on OBJECT\n"
                        + "type Entity @open { id: ID! name: String! nickname: String tags: [String!]! }\n"
                        + "extend type Query { entities: [Entity!]! }\n"));
    }

    @Bean
    @Singleton
    @Requires(env = RESOLVED)
    GraphQLTypeDefinitionRegistryCustomizer resolvedSchema() {
        return registry -> registry.merge(new SchemaParser().parse(
                "directive @open on OBJECT\n"
                        + "type Entity @open { id: ID! name: String! nickname: String tags: [String!]! source: String! }\n"
                        + "extend type Query { entities: [Entity!]! }\n"));
    }

    // tag::interface[]
    // what the generator writes for `type Entity @open { ... }` with interfaceTypes = ["@open"]
    @Introspected
    @AccessorsStyle(readPrefixes = "")
    public interface Entity {
        String id();

        String name();

        @Nullable String nickname();

        List<String> tags();
    }
    // end::interface[]

    // tag::hand-written-class[]
    // a class of your own that wraps another object: it implements the interface and keeps its own members
    public static final class Wrapper implements Entity {
        private final String id;

        public Wrapper(String id) {
            this.id = id;
        }

        @Override
        public String id() {
            return id;
        }

        @Override
        public String name() {
            return "wrapped " + id;
        }

        @Override
        public @Nullable String nickname() {
            return null;
        }

        @Override
        public List<String> tags() {
            return List.of("wrapped");
        }

        // not a property of the GraphQL type: the interface does not declare it
        public String source() {
            return "remote";
        }
    }
    // end::hand-written-class[]

    // tag::record[]
    public record Snapshot(String id, String name, @Nullable String nickname, List<String> tags) implements Entity {
    }
    // end::record[]

    // tag::resolver[]
    @Singleton
    @Requires(env = {OPEN, UNLISTED, RESOLVED})
    @GraphQLRootResolver
    public static class EntityQuery {

        public List<Entity> entities() {
            return List.of(new Wrapper("w-1"), new Snapshot("s-1", "snap", "sn", List.of("a", "b")));
        }

    }
    // end::resolver[]

    // tag::type-resolver[]
    @Singleton
    @Requires(env = RESOLVED)
    @GraphQLTypeResolver(Entity.class)
    public static class EntitySource {

        public String source(Entity entity) {
            return entity instanceof Wrapper wrapper ? wrapper.source() : "local";
        }

    }
    // end::type-resolver[]

}
