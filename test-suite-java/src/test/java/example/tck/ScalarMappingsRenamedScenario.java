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

import io.micronaut.context.annotation.Requires;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.tck.Tck;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.time.LocalDate;

/** Fixtures for the renamed standard scalar scenario. */
public final class ScalarMappingsRenamedScenario {

    private ScalarMappingsRenamedScenario() {
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = Tck.SCENARIO_PROPERTY, value = "scalar-mappings-renamed")
    public static class Queries {

        public LocalDate renamedDate(LocalDate date) {
            return date.plusDays(1);
        }

        public Instant renamedInstant(Instant value) {
            return value;
        }
    }
}
