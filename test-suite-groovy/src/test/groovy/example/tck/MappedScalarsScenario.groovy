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

import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Requires
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton

import java.math.BigDecimal
import java.math.BigInteger
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

/** The fixtures of the TCK scenario `mapped-scalars`. */
@CompileStatic
@GraphQLType
class AsyncScalarValues {
    private final CompletionStage<String> textValue = CompletableFuture.completedFuture('test')
    private final CompletionStage<Boolean> flagValue = CompletableFuture.completedFuture(false)
    private final CompletionStage<Integer> intValue = CompletableFuture.completedFuture(Integer.MIN_VALUE)
    private final CompletionStage<Float> floatValue = CompletableFuture.completedFuture(Float.MIN_VALUE)
    private final CompletionStage<String> idValue = CompletableFuture.completedFuture('id')
    private final CompletionStage<Long> longValue = CompletableFuture.completedFuture(Long.MIN_VALUE)
    private final CompletionStage<Short> shortValue = CompletableFuture.completedFuture(Short.MIN_VALUE)
    private final CompletionStage<BigDecimal> decimalValue = CompletableFuture.completedFuture(BigDecimal.ZERO)
    private final CompletionStage<BigInteger> integerValue = CompletableFuture.completedFuture(BigInteger.ONE)

    CompletionStage<String> getText() { return textValue }
    CompletionStage<Boolean> getFlag() { return flagValue }
    CompletionStage<Integer> getInt() { return intValue }
    CompletionStage<Float> getFloat() { return floatValue }
    CompletionStage<String> getId() { return idValue }
    CompletionStage<Long> getLong() { return longValue }
    CompletionStage<Short> getShort() { return shortValue }
    CompletionStage<BigDecimal> getDecimal() { return decimalValue }
    CompletionStage<BigInteger> getInteger() { return integerValue }
}

@CompileStatic
@GraphQLType(name = 'NullableAsyncScalarValues')
class NullableAsyncScalarValues {
    private final CompletionStage<String> textValue = CompletableFuture.completedFuture('test')
    private final CompletionStage<Boolean> flagValue = CompletableFuture.completedFuture(false)
    private final CompletionStage<Integer> intValue = CompletableFuture.completedFuture(Integer.MIN_VALUE)
    private final CompletionStage<Float> floatValue = CompletableFuture.completedFuture(Float.MIN_VALUE)
    private final CompletionStage<String> idValue = CompletableFuture.completedFuture('id')
    private final CompletionStage<Long> longValue = CompletableFuture.completedFuture(Long.MIN_VALUE)
    private final CompletionStage<Short> shortValue = CompletableFuture.completedFuture(Short.MIN_VALUE)
    private final CompletionStage<BigDecimal> decimalValue = CompletableFuture.completedFuture(BigDecimal.ZERO)
    private final CompletionStage<BigInteger> integerValue = CompletableFuture.completedFuture(BigInteger.ONE)

    CompletionStage<String> getText() { return textValue }
    CompletionStage<Boolean> getFlag() { return flagValue }
    CompletionStage<Integer> getInt() { return intValue }
    CompletionStage<Float> getFloat() { return floatValue }
    CompletionStage<String> getId() { return idValue }
    CompletionStage<Long> getLong() { return longValue }
    CompletionStage<Short> getShort() { return shortValue }
    CompletionStage<BigDecimal> getDecimal() { return decimalValue }
    CompletionStage<BigInteger> getInteger() { return integerValue }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'mapped-scalars')
class MappedScalarsQueries {
    AsyncScalarValues asyncScalarValues() { return new AsyncScalarValues() }
    NullableAsyncScalarValues nullableAsyncScalarValues() { return new NullableAsyncScalarValues() }
}
