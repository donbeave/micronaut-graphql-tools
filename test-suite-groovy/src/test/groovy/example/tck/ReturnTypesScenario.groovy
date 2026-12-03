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

import jakarta.inject.Singleton
import graphql.GraphqlErrorBuilder
import graphql.execution.DataFetcherResult
import graphql.schema.DataFetchingEnvironment
import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType

import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

import java.util.OptionalDouble
import java.util.OptionalInt
import java.math.BigDecimal
import java.math.BigInteger
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

// The fixtures of the TCK scenario `return-types`.

@CompileStatic
@GraphQLType
class Greeting {
    final String message

    Greeting(String message) {
        this.message = message
    }
}

@CompileStatic
@GraphQLType
class Scalars {
    int getCount() {
        return Integer.MAX_VALUE
    }

    double getRatio() {
        return 0.5d
    }

    boolean isFlag() {
        return true
    }

    String getId() {
        return '9007199254740993'
    }

    Double getBig() {
        return null
    }
}

@CompileStatic
@Introspected
class IntrospectedPayload {
    String username
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'return-types')
class ReturnTypesQueries {

    String standardString() { 'test' }
    String standardStringNonNull() { 'test' }
    boolean standardBooleanPrimitive() { true }
    Boolean standardBooleanBoxed() { false }
    boolean standardBooleanPrimitiveNullable() { true }
    Boolean standardBooleanBoxedNonNull() { false }
    int standardIntPrimitive() { Integer.MAX_VALUE }
    Integer standardIntBoxed() { Integer.MIN_VALUE }
    int standardIntPrimitiveNullable() { Integer.MAX_VALUE }
    Integer standardIntBoxedNonNull() { Integer.MIN_VALUE }
    float standardFloatPrimitive() { Float.MAX_VALUE }
    Float standardFloatBoxed() { Float.MIN_VALUE }
    float standardFloatPrimitiveNullable() { Float.MAX_VALUE }
    Float standardFloatBoxedNonNull() { Float.MIN_VALUE }
    String standardId() { 'id' }
    String standardIdNonNull() { 'id' }

    long testLong1Nullable() { Long.MAX_VALUE }
    Long testLong2Nullable() { Long.MIN_VALUE }
    short testShort1Nullable() { Short.MAX_VALUE }
    Short testShort2Nullable() { Short.MIN_VALUE }
    BigDecimal testBigDecimalNullable() { BigDecimal.ZERO }
    BigInteger testBigIntegerNullable() { BigInteger.ONE }

    long testLong1NonNull() { Long.MAX_VALUE }
    Long testLong2NonNull() { Long.MIN_VALUE }
    short testShort1NonNull() { Short.MAX_VALUE }
    Short testShort2NonNull() { Short.MIN_VALUE }
    BigDecimal testBigDecimalNonNull() { BigDecimal.ZERO }
    BigInteger testBigIntegerNonNull() { BigInteger.ONE }

    List<String> testStringNullable() { ['test1', 'test2'] }
    List<Boolean> testBooleanNullable() { [false, true] }
    List<Integer> testIntNullable() { [Integer.MIN_VALUE, Integer.MAX_VALUE] }
    List<Float> testFloatNullable() { [Float.MIN_VALUE, Float.MAX_VALUE] }
    List<String> testIdNullable() { ['id1', 'id2'] }

    List<String> testStringNonNullElements() { ['test1', 'test2'] }
    List<Boolean> testBooleanNonNullElements() { [false, true] }
    List<Integer> testIntNonNullElements() { [Integer.MIN_VALUE, Integer.MAX_VALUE] }
    List<Float> testFloatNonNullElements() { [Float.MIN_VALUE, Float.MAX_VALUE] }
    List<String> testIdNonNullElements() { ['id1', 'id2'] }

    List<String> testStringNonNullList() { ['test1', 'test2'] }
    List<Boolean> testBooleanNonNullList() { [false, true] }
    List<Integer> testIntNonNullList() { [Integer.MIN_VALUE, Integer.MAX_VALUE] }
    List<Float> testFloatNonNullList() { [Float.MIN_VALUE, Float.MAX_VALUE] }
    List<String> testIdNonNullList() { ['id1', 'id2'] }

    List<String> testStringNonNullListAndElements() { ['test1', 'test2'] }
    List<Boolean> testBooleanNonNullListAndElements() { [false, true] }
    List<Integer> testIntNonNullListAndElements() { [Integer.MIN_VALUE, Integer.MAX_VALUE] }
    List<Float> testFloatNonNullListAndElements() { [Float.MIN_VALUE, Float.MAX_VALUE] }
    List<String> testIdNonNullListAndElements() { ['id1', 'id2'] }

    List<String> testList() {
        return ['test1', 'test2']
    }

    Set<String> testSet() {
        return ['test1', 'test2'].toSet()
    }

    Queue<String> testQueue() {
        return new LinkedList<>(['test1', 'test2'])
    }

    Iterable<String> testIterable() {
        return ['test1', 'test2']
    }

    Iterator<String> testIterator() {
        return ['test1', 'test2'].iterator()
    }

    Greeting plain() {
        return new Greeting('hello')
    }

    Greeting plainAgain() {
        return new Greeting('goodbye')
    }

    Optional<Greeting> present() {
        return Optional.of(new Greeting('present'))
    }

    Optional<Greeting> absent() {
        return Optional.empty()
    }

    CompletionStage<Greeting> future(String name) {
        return CompletableFuture.supplyAsync { new Greeting("hello $name".toString()) }
    }

    CompletionStage<List<Greeting>> futureList() {
        return CompletableFuture.supplyAsync { [new Greeting('one'), new Greeting('two')] as List<Greeting> }
    }

    CompletionStage<Optional<Greeting>> futureAbsent() {
        return CompletableFuture.completedFuture(Optional.<Greeting> empty())
    }

    DataFetcherResult<Greeting> result() {
        return DataFetcherResult.<Greeting> newResult().data(new Greeting('from a data fetcher result')).build()
    }

    DataFetcherResult<List<Greeting>> partial(DataFetchingEnvironment environment) {
        return DataFetcherResult.<List<Greeting>> newResult()
                .data([new Greeting('loaded'), null] as List<Greeting>)
                .error(GraphqlErrorBuilder.newError(environment).message('the second element could not be loaded').build())
                .build()
    }

    List<Integer> nulls() {
        return [1, null, 3] as List<Integer>
    }

    String nothing() {
        return null
    }

    Scalars scalars() {
        return new Scalars()
    }

    OptionalInt primitiveCount() {
        return OptionalInt.of(7)
    }

    OptionalInt primitiveAbsentCount() {
        return OptionalInt.empty()
    }

    OptionalDouble primitiveRatio() {
        return OptionalDouble.of(0.5d)
    }

    List<OptionalInt> primitiveCounts() {
        return [OptionalInt.of(1), OptionalInt.empty(), OptionalInt.of(3)]
    }

    // tag::publisher-returns[]
    Mono<Greeting> reactiveOne(String name) {
        return Mono.just(new Greeting("hello $name".toString()))
    }

    Flux<Greeting> reactiveMany() {
        return Flux.just(new Greeting('one'), new Greeting('two'))
    }
    // end::publisher-returns[]

    Mono<Greeting> reactiveAbsent() {
        return Mono.empty()
    }

    Flux<Greeting> reactiveNone() {
        return Flux.empty()
    }

    Mono<Greeting> reactiveFailing() {
        return Mono.error(new IllegalStateException('reactive boom'))
    }

    Flux<Greeting> reactiveManyFailing() {
        return Flux.concat(Flux.just(new Greeting('lost')), Flux.<Greeting> error(new IllegalStateException('reactive boom')))
    }

    CompletionStage<String> futureStandardStringNullable() { CompletableFuture.completedFuture('test') }
    CompletionStage<String> futureStandardStringNonNull() { CompletableFuture.completedFuture('test') }
    CompletionStage<Boolean> futureStandardBooleanNullable() { CompletableFuture.completedFuture(false) }
    CompletionStage<Boolean> futureStandardBooleanNonNull() { CompletableFuture.completedFuture(false) }
    CompletionStage<Integer> futureStandardIntNullable() { CompletableFuture.completedFuture(Integer.MIN_VALUE) }
    CompletionStage<Integer> futureStandardIntNonNull() { CompletableFuture.completedFuture(Integer.MIN_VALUE) }
    CompletionStage<Float> futureStandardFloatNullable() { CompletableFuture.completedFuture(Float.MIN_VALUE) }
    CompletionStage<Float> futureStandardFloatNonNull() { CompletableFuture.completedFuture(Float.MIN_VALUE) }
    CompletionStage<String> futureStandardIdNullable() { CompletableFuture.completedFuture('id') }
    CompletionStage<String> futureStandardIdNonNull() { CompletableFuture.completedFuture('id') }
    CompletionStage<Long> futureLongNullable() { CompletableFuture.completedFuture(Long.MIN_VALUE) }
    CompletionStage<Long> futureLongNonNull() { CompletableFuture.completedFuture(Long.MIN_VALUE) }
    CompletionStage<Short> futureShortNullable() { CompletableFuture.completedFuture(Short.MIN_VALUE) }
    CompletionStage<Short> futureShortNonNull() { CompletableFuture.completedFuture(Short.MIN_VALUE) }
    CompletionStage<BigDecimal> futureBigDecimalNullable() { CompletableFuture.completedFuture(BigDecimal.ZERO) }
    CompletionStage<BigDecimal> futureBigDecimalNonNull() { CompletableFuture.completedFuture(BigDecimal.ZERO) }
    CompletionStage<BigInteger> futureBigIntegerNullable() { CompletableFuture.completedFuture(BigInteger.ONE) }
    CompletionStage<BigInteger> futureBigIntegerNonNull() { CompletableFuture.completedFuture(BigInteger.ONE) }

    IntrospectedPayload introspectedPayload() {
        new IntrospectedPayload(username: 'test')
    }
}
