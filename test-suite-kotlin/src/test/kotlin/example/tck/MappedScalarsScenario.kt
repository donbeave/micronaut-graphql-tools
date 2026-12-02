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

import io.micronaut.context.annotation.Requires
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton
import java.math.BigDecimal
import java.math.BigInteger
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

/** The fixtures of the TCK scenario `mapped-scalars`. */
@GraphQLType
class AsyncScalarValues {
    val text: CompletionStage<String> = CompletableFuture.completedFuture("test")
    val flag: CompletionStage<Boolean> = CompletableFuture.completedFuture(false)
    val int: CompletionStage<Int> = CompletableFuture.completedFuture(Int.MIN_VALUE)
    val float: CompletionStage<Float> = CompletableFuture.completedFuture(Float.MIN_VALUE)
    val id: CompletionStage<String> = CompletableFuture.completedFuture("id")
    val long: CompletionStage<Long> = CompletableFuture.completedFuture(Long.MIN_VALUE)
    val short: CompletionStage<Short> = CompletableFuture.completedFuture(Short.MIN_VALUE)
    val decimal: CompletionStage<BigDecimal> = CompletableFuture.completedFuture(BigDecimal.ZERO)
    val integer: CompletionStage<BigInteger> = CompletableFuture.completedFuture(BigInteger.ONE)
}

@GraphQLType(name = "NullableAsyncScalarValues")
class NullableAsyncScalarValues {
    val text: CompletionStage<String> = CompletableFuture.completedFuture("test")
    val flag: CompletionStage<Boolean> = CompletableFuture.completedFuture(false)
    val int: CompletionStage<Int> = CompletableFuture.completedFuture(Int.MIN_VALUE)
    val float: CompletionStage<Float> = CompletableFuture.completedFuture(Float.MIN_VALUE)
    val id: CompletionStage<String> = CompletableFuture.completedFuture("id")
    val long: CompletionStage<Long> = CompletableFuture.completedFuture(Long.MIN_VALUE)
    val short: CompletionStage<Short> = CompletableFuture.completedFuture(Short.MIN_VALUE)
    val decimal: CompletionStage<BigDecimal> = CompletableFuture.completedFuture(BigDecimal.ZERO)
    val integer: CompletionStage<BigInteger> = CompletableFuture.completedFuture(BigInteger.ONE)
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "mapped-scalars")
class MappedScalarsQueries {
    fun asyncScalarValues(): AsyncScalarValues = AsyncScalarValues()
    fun nullableAsyncScalarValues(): NullableAsyncScalarValues = NullableAsyncScalarValues()
}
