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
package example.eager;

import example.graphql.type.Error;
import io.micronaut.context.annotation.Requires;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

@Singleton
@GraphQLRootResolver
@Requires(env = ReturnTypeContractFactory.ENVIRONMENT)
@Requires(property = ReturnTypeContractFactory.CASE_PROPERTY, notEquals = "iterable-domain")
public class ReturnTypeContractQuery {

    public CompletionStage<List<Error>> listMismatch() {
        return CompletableFuture.completedFuture(List.of());
    }

    public CompletionStage<Integer> scalarMismatch() {
        return CompletableFuture.completedFuture(1);
    }

    public CompletionStage<Integer> scalarMatch() {
        return CompletableFuture.completedFuture(1);
    }

}
