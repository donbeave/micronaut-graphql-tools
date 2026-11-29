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
package example.models

import graphql.schema.idl.SchemaParser
import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.AccessorsStyle
import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.customizer.GraphQLTypeDefinitionRegistryCustomizer
import jakarta.inject.Singleton

// The open model interface that the generator writes for an object type that interfaceTypes selects (#123): implemented by a
// hand-written class and by a data class.

// the marker directive is listed as inert, so the startup accepts it
const val OPEN_MODEL = "open-model"

// the marker directive is not listed
const val OPEN_MODEL_UNLISTED = "open-model-unlisted"

// a field that the implementation declares is moved to a type resolver
const val OPEN_MODEL_RESOLVED = "open-model-resolved"

@Factory
class OpenModelFixtures {

    @Bean
    @Singleton
    @Requires(env = [OPEN_MODEL_RESOLVED])
    fun resolvedSchema() = GraphQLTypeDefinitionRegistryCustomizer { registry ->
        registry.merge(
            SchemaParser().parse(
                "directive @open on OBJECT\n" +
                    "type Entity @open { id: ID! name: String! nickname: String tags: [String!]! source: String! }\n" +
                    "extend type Query { entities: [Entity!]! }\n"
            )
        )
    }

    @Bean
    @Singleton
    @Requires(env = [OPEN_MODEL, OPEN_MODEL_UNLISTED])
    fun schema() = GraphQLTypeDefinitionRegistryCustomizer { registry ->
        registry.merge(
            SchemaParser().parse(
                "directive @open on OBJECT\n" +
                    "type Entity @open { id: ID! name: String! nickname: String tags: [String!]! }\n" +
                    "extend type Query { entities: [Entity!]! }\n"
            )
        )
    }
}

// tag::interface[]
// what the generator writes for `type Entity @open { ... }` with interfaceTypes = ["@open"]
@Introspected
@AccessorsStyle(readPrefixes = [""])
interface Entity {
    fun id(): String

    fun name(): String

    fun nickname(): String?

    fun tags(): List<String>
}
// end::interface[]

// tag::hand-written-class[]
// a class of your own that wraps another object: it implements the interface and keeps its own members
class Wrapper(private val id: String) : Entity {
    override fun id(): String = id

    override fun name(): String = "wrapped $id"

    override fun nickname(): String? = null

    override fun tags(): List<String> = listOf("wrapped")

    // not a property of the GraphQL type: the interface does not declare it
    fun source(): String = "remote"
}
// end::hand-written-class[]

// tag::record[]
data class Snapshot(
    private val id: String,
    private val name: String,
    private val nickname: String?,
    private val tags: List<String>
) : Entity {
    override fun id(): String = id

    override fun name(): String = name

    override fun nickname(): String? = nickname

    override fun tags(): List<String> = tags
}
// end::record[]

// tag::resolver[]
@Singleton
@Requires(env = [OPEN_MODEL, OPEN_MODEL_UNLISTED, OPEN_MODEL_RESOLVED])
@GraphQLRootResolver
class EntityQuery {

    fun entities(): List<Entity> = listOf(Wrapper("w-1"), Snapshot("s-1", "snap", "sn", listOf("a", "b")))
}
// end::resolver[]

// tag::type-resolver[]
@Singleton
@Requires(env = [OPEN_MODEL_RESOLVED])
@GraphQLTypeResolver(Entity::class)
class EntitySource {

    fun source(entity: Entity): String = if (entity is Wrapper) entity.source() else "local"
}
// end::type-resolver[]
