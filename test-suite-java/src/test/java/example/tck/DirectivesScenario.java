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
import jakarta.inject.Singleton;

/**
 * The fixtures of the TCK scenario {@code directives}: a field that the schema extension marks with the named
 * {@code @upper} directive of the example application.
 */
public final class DirectivesScenario {

    private DirectivesScenario() {
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "directives")
    public static class Queries {

        public String tckWired() {
            return "quiet";
        }
    }
}
