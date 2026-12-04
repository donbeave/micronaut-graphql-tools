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
package example.tck

import graphql.schema.FieldCoordinates
import graphql.schema.StaticDataFetcher
import graphql.schema.idl.RuntimeWiring
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Order
import io.micronaut.graphql.tools.customizer.GraphQLRuntimeWiringCustomizer
import jakarta.inject.Singleton
import java.util.concurrent.CopyOnWriteArrayList

// The fixtures of the TCK scenario `runtime-wiring`: two runtime wiring customizers that each claim a field and
// register its data fetcher, and record the order in which they ran.

@Singleton
@Requires(property = "tck.scenario", value = "runtime-wiring")
class WiringCalls {
    val names: MutableList<String> = CopyOnWriteArrayList()
}

@Singleton
@Order(2)
@Requires(property = "tck.scenario", value = "runtime-wiring")
class SecondWiring(private val calls: WiringCalls) : GraphQLRuntimeWiringCustomizer {

    override fun customize(builder: RuntimeWiring.Builder) {
        calls.names.add("second")
        builder.type("Query") { type -> type.dataFetcher("customizerOrder") { calls.names.joinToString(",") } }
    }

    override fun getClaimedFields(): Set<FieldCoordinates> = setOf(FieldCoordinates.coordinates("Query", "customizerOrder"))
}

@Singleton
@Order(1)
@Requires(property = "tck.scenario", value = "runtime-wiring")
class FirstWiring(private val calls: WiringCalls) : GraphQLRuntimeWiringCustomizer {

    override fun customize(builder: RuntimeWiring.Builder) {
        calls.names.add("first")
        builder.type("Query") { type -> type.dataFetcher("customizerValue", StaticDataFetcher("customized")) }
    }

    override fun getClaimedFields(): Set<FieldCoordinates> = setOf(FieldCoordinates.coordinates("Query", "customizerValue"))
}
