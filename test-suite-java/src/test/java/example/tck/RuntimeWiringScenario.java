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

import graphql.schema.FieldCoordinates;
import graphql.schema.StaticDataFetcher;
import graphql.schema.idl.RuntimeWiring;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Order;
import io.micronaut.graphql.tools.customizer.GraphQLRuntimeWiringCustomizer;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The fixtures of the TCK scenario {@code runtime-wiring}: two runtime wiring customizers that each claim a field and
 * register its data fetcher, and record the order in which they ran.
 */
public final class RuntimeWiringScenario {

    private static final String SCENARIO = "runtime-wiring";

    private RuntimeWiringScenario() {
    }

    @Singleton
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Calls {
        final List<String> names = new CopyOnWriteArrayList<>();
    }

    @Singleton
    @Order(2)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class Second implements GraphQLRuntimeWiringCustomizer {

        private final Calls calls;

        public Second(Calls calls) {
            this.calls = calls;
        }

        @Override
        public void customize(RuntimeWiring.Builder builder) {
            calls.names.add("second");
            builder.type("Query", type -> type.dataFetcher("customizerOrder", environment -> String.join(",", calls.names)));
        }

        @Override
        public Set<FieldCoordinates> getClaimedFields() {
            return Set.of(FieldCoordinates.coordinates("Query", "customizerOrder"));
        }
    }

    @Singleton
    @Order(1)
    @Requires(property = "tck.scenario", value = SCENARIO)
    public static class First implements GraphQLRuntimeWiringCustomizer {

        private final Calls calls;

        public First(Calls calls) {
            this.calls = calls;
        }

        @Override
        public void customize(RuntimeWiring.Builder builder) {
            calls.names.add("first");
            builder.type("Query", type -> type.dataFetcher("customizerValue", new StaticDataFetcher("customized")));
        }

        @Override
        public Set<FieldCoordinates> getClaimedFields() {
            return Set.of(FieldCoordinates.coordinates("Query", "customizerValue"));
        }
    }
}
