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

import graphql.schema.DataFetcher
import graphql.schema.FieldCoordinates
import graphql.schema.StaticDataFetcher
import graphql.schema.idl.RuntimeWiring
import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Order
import io.micronaut.graphql.tools.customizer.GraphQLRuntimeWiringCustomizer
import jakarta.inject.Singleton

import java.util.concurrent.CopyOnWriteArrayList

// The fixtures of the TCK scenario `runtime-wiring`: two runtime wiring customizers that each claim a field and
// register its data fetcher, and record the order in which they ran.

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'runtime-wiring')
class WiringCalls {
    final List<String> names = new CopyOnWriteArrayList<String>()
}

@CompileStatic
@Singleton
@Order(2)
@Requires(property = 'tck.scenario', value = 'runtime-wiring')
class SecondWiring implements GraphQLRuntimeWiringCustomizer {

    private final WiringCalls calls

    SecondWiring(WiringCalls calls) {
        this.calls = calls
    }

    @Override
    void customize(RuntimeWiring.Builder builder) {
        calls.names.add('second')
        DataFetcher<String> fetcher = { env -> calls.names.join(',') } as DataFetcher<String>
        builder.type('Query') { type -> type.dataFetcher('customizerOrder', fetcher) }
    }

    @Override
    Set<FieldCoordinates> getClaimedFields() {
        return [FieldCoordinates.coordinates('Query', 'customizerOrder')] as Set<FieldCoordinates>
    }
}

@CompileStatic
@Singleton
@Order(1)
@Requires(property = 'tck.scenario', value = 'runtime-wiring')
class FirstWiring implements GraphQLRuntimeWiringCustomizer {

    private final WiringCalls calls

    FirstWiring(WiringCalls calls) {
        this.calls = calls
    }

    @Override
    void customize(RuntimeWiring.Builder builder) {
        calls.names.add('first')
        builder.type('Query') { type -> type.dataFetcher('customizerValue', new StaticDataFetcher('customized')) }
    }

    @Override
    Set<FieldCoordinates> getClaimedFields() {
        return [FieldCoordinates.coordinates('Query', 'customizerValue')] as Set<FieldCoordinates>
    }
}
