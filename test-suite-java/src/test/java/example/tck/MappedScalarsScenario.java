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
import io.micronaut.graphql.tools.annotation.GraphQLType;
import jakarta.inject.Singleton;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/** The fixtures of the TCK scenario {@code mapped-scalars}. */
public final class MappedScalarsScenario {

    private MappedScalarsScenario() {
    }

    @GraphQLType
    public static class AsyncScalarValues {
        public CompletionStage<String> getText() { return CompletableFuture.completedFuture("test"); }
        public CompletionStage<Boolean> getFlag() { return CompletableFuture.completedFuture(Boolean.FALSE); }
        public CompletionStage<Integer> getInt() { return CompletableFuture.completedFuture(Integer.MIN_VALUE); }
        public CompletionStage<Float> getFloat() { return CompletableFuture.completedFuture(Float.MIN_VALUE); }
        public CompletionStage<String> getId() { return CompletableFuture.completedFuture("id"); }
        public CompletionStage<Long> getLong() { return CompletableFuture.completedFuture(Long.MIN_VALUE); }
        public CompletionStage<Short> getShort() { return CompletableFuture.completedFuture(Short.MIN_VALUE); }
        public CompletionStage<BigDecimal> getDecimal() { return CompletableFuture.completedFuture(BigDecimal.ZERO); }
        public CompletionStage<BigInteger> getInteger() { return CompletableFuture.completedFuture(BigInteger.ONE); }
    }

    @GraphQLType(name = "NullableAsyncScalarValues")
    public static class NullableAsyncScalarValues {
        public CompletionStage<String> getText() { return CompletableFuture.completedFuture("test"); }
        public CompletionStage<Boolean> getFlag() { return CompletableFuture.completedFuture(Boolean.FALSE); }
        public CompletionStage<Integer> getInt() { return CompletableFuture.completedFuture(Integer.MIN_VALUE); }
        public CompletionStage<Float> getFloat() { return CompletableFuture.completedFuture(Float.MIN_VALUE); }
        public CompletionStage<String> getId() { return CompletableFuture.completedFuture("id"); }
        public CompletionStage<Long> getLong() { return CompletableFuture.completedFuture(Long.MIN_VALUE); }
        public CompletionStage<Short> getShort() { return CompletableFuture.completedFuture(Short.MIN_VALUE); }
        public CompletionStage<BigDecimal> getDecimal() { return CompletableFuture.completedFuture(BigDecimal.ZERO); }
        public CompletionStage<BigInteger> getInteger() { return CompletableFuture.completedFuture(BigInteger.ONE); }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "mapped-scalars")
    public static class Queries {
        public AsyncScalarValues asyncScalarValues() { return new AsyncScalarValues(); }
        public NullableAsyncScalarValues nullableAsyncScalarValues() { return new NullableAsyncScalarValues(); }
    }
}
