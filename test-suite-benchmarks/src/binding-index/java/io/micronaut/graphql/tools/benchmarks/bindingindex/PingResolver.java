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
package io.micronaut.graphql.tools.benchmarks.bindingindex;

import io.micronaut.context.annotation.Requires;
import io.micronaut.graphql.tools.benchmarks.bindingindex.generated.resolver.PingQueryResolver;
import jakarta.inject.Singleton;

/**
 * Static benchmark fixture draft. The code-generation task must emit {@code PingQueryResolver} for both variants;
 * only the generated binding index is enabled in the indexed variant.
 */
@Requires(property = "benchmarks.binding-index.enabled", value = "true")
@Singleton
public final class PingResolver implements PingQueryResolver {

    @Override
    public String ping() {
        return "pong";
    }
}
