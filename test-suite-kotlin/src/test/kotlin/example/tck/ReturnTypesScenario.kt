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
import graphql.ErrorClassification
import graphql.ErrorType
import graphql.GraphQLError
import graphql.language.SourceLocation
import graphql.execution.DataFetcherResult
import graphql.schema.DataFetchingEnvironment
import io.micronaut.context.annotation.Requires
import io.micronaut.core.async.annotation.SingleResult
import io.micronaut.core.async.publisher.CompletableFuturePublisher
import io.micronaut.core.async.publisher.Publishers
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.reactivex.Completable
import io.reactivex.Maybe
import io.reactivex.Single
import io.reactivex.rxjava3.core.Completable as Rx3Completable
import io.reactivex.rxjava3.core.Maybe as Rx3Maybe
import io.reactivex.rxjava3.core.Single as Rx3Single
import org.reactivestreams.Publisher
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.util.Optional
import java.util.OptionalDouble
import java.util.OptionalInt
import java.util.OptionalLong
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

// The fixtures of the TCK scenario `return-types`.

@GraphQLType
class Greeting(val message: String) {
    val note: Optional<String> get() = Optional.of("a note")
    val missingNote: Optional<String> get() = Optional.empty()
}

@Singleton
@GraphQLTypeResolver(Greeting::class)
@Requires(property = "tck.scenario", value = "return-types")
class GreetingResolver {

    fun contextLabel(greeting: Greeting, environment: DataFetchingEnvironment): String =
        "${greeting.message}@${environment.getLocalContext<String>()}"
}

@GraphQLType
class Scalars {
    val count: Int get() = Int.MAX_VALUE
    val ratio: Double get() = 0.5
    val flag: Boolean get() = true
    val id: String get() = "9007199254740993"
    val big: Double? get() = null
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "return-types")
class ReturnTypesQueries {

    fun plain(): Greeting = Greeting("hello")

    fun present(): Optional<Greeting> = Optional.of(Greeting("present"))

    fun absent(): Optional<Greeting> = Optional.empty()

    fun optionalNames(): List<Optional<String>> = listOf(Optional.of("one"), Optional.empty(), Optional.of("three"))

    fun future(name: String): CompletionStage<Greeting> = CompletableFuture.supplyAsync { Greeting("hello $name") }

    fun futureList(): CompletionStage<List<Greeting>> = CompletableFuture.supplyAsync { listOf(Greeting("one"), Greeting("two")) }

    fun futureAbsent(): CompletionStage<Optional<Greeting>> = CompletableFuture.completedFuture(Optional.empty())

    fun result(): DataFetcherResult<Greeting> = greetingResult("from a data fetcher result", "field")

    fun futureResult(): CompletionStage<DataFetcherResult<Greeting>> =
        CompletableFuture.supplyAsync { greetingResult("async", "future") }

    fun listResults(): List<DataFetcherResult<Greeting>> =
        listOf(greetingResult("one", "first"), greetingResult("two", "second"))

    private fun greetingResult(message: String, context: String): DataFetcherResult<Greeting> =
        DataFetcherResult.newResult<Greeting>().data(Greeting(message)).localContext(context).build()

    fun optionalResult(present: Boolean): DataFetcherResult<Optional<String>> =
        DataFetcherResult.newResult<Optional<String>>()
            .data(if (present) Optional.of("wrapped") else Optional.empty())
            .build()

    fun partial(environment: DataFetchingEnvironment): DataFetcherResult<List<Greeting?>> =
        DataFetcherResult.newResult<List<Greeting?>>()
            .data(listOf(Greeting("loaded"), null))
            .error(dataFetchingError(environment, "the second element could not be loaded"))
            .build()

    fun nulls(): List<Int?> = listOf(1, null, 3)

    fun nothing(): String? = null

    fun scalars(): Scalars = Scalars()

    fun primitiveCount(): OptionalInt = OptionalInt.of(7)

    fun primitiveAbsentCount(): OptionalInt = OptionalInt.empty()

    fun primitiveRatio(): OptionalDouble = OptionalDouble.of(0.5)

    fun primitiveAbsentRatio(): OptionalDouble = OptionalDouble.empty()

    fun primitiveLong(): OptionalLong = OptionalLong.of(9_000_000_000L)

    fun primitiveAbsentLong(): OptionalLong = OptionalLong.empty()

    fun primitiveCounts(): List<OptionalInt> = listOf(OptionalInt.of(1), OptionalInt.empty(), OptionalInt.of(3))

    // tag::publisher-returns[]
    fun reactiveOne(name: String): Mono<Greeting> = Mono.just(Greeting("hello $name"))

    fun reactiveMany(): Flux<Greeting> = Flux.just(Greeting("one"), Greeting("two"))
    // end::publisher-returns[]

    fun reactiveAbsent(): Mono<Greeting> = Mono.empty()

    fun reactiveRequired(): Mono<Greeting> = Mono.empty()

    fun reactiveNone(): Flux<Greeting> = Flux.empty()

    fun reactiveFailing(): Mono<Greeting> = Mono.error(IllegalStateException("reactive boom"))

    fun reactiveManyFailing(): Flux<Greeting> =
        Flux.concat(Flux.just(Greeting("lost")), Flux.error<Greeting>(IllegalStateException("reactive boom")))

    fun reactiveList(): Mono<List<Greeting>> = Mono.just(listOf(Greeting("list-one"), Greeting("list-two")))

    fun reactiveNested(): Flux<List<Int>> = Flux.just(listOf(1, 2), listOf(3))

    fun rx2Single(): Single<String> = Single.just("rx2 single")

    fun rx2Maybe(): Maybe<String> = Maybe.just("rx2 maybe")

    fun rx2Completable(): Completable = Completable.complete()

    fun rx2Failing(): Single<String> = Single.error(IllegalStateException("rx2 publisher failed"))

    fun rx3Single(): Rx3Single<String> = Rx3Single.just("rx3 single")

    fun rx3Maybe(): Rx3Maybe<String> = Rx3Maybe.just("rx3 maybe")

    fun rx3EmptyMaybe(): Rx3Maybe<String> = Rx3Maybe.empty()

    fun rx3Completable(): Rx3Completable = Rx3Completable.complete()

    fun rx3Failing(): Rx3Single<String> = Rx3Single.error(IllegalStateException("rx3 publisher failed"))

    fun futurePublisher(): CompletableFuturePublisher<String> =
        Publishers.fromCompletableFuture(
            CompletableFuture.supplyAsync { "future publisher" }
        ) as CompletableFuturePublisher<String>

    fun futurePublisherFailing(): CompletableFuturePublisher<String> =
        Publishers.fromCompletableFuture(
            CompletableFuture.failedFuture<String>(IllegalStateException("future publisher failed"))
        ) as CompletableFuturePublisher<String>

    @SingleResult
    fun singleResultPublisher(): Publisher<String> = Flux.just("single publisher")

    @SingleResult
    fun singleResultFlux(): Flux<String> = Flux.just("first", "ignored")

    @SingleResult
    fun singleResultFailing(): Flux<String> = Flux.error(IllegalStateException("single publisher failed"))
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "return-types")
class ReturnTypesMutations {

    fun reactiveRename(name: String): Mono<Greeting> = Mono.just(Greeting(name))

    fun reactiveRenameAll(names: List<String>): Flux<Greeting> = Flux.fromIterable(names).map(::Greeting)
}

// GraphqlErrorBuilder.newError(environment) returns a recursive generic type that the Kotlin compiler cannot resolve against
// graphql-java 26 (StackOverflowError in compileTestKotlin), so the error that the builder would make is written out.
private fun dataFetchingError(environment: DataFetchingEnvironment, text: String): GraphQLError = object : GraphQLError {
    override fun getMessage(): String = text

    override fun getLocations(): List<SourceLocation>? = listOfNotNull(environment.field.sourceLocation)

    override fun getPath(): List<Any> = environment.executionStepInfo.path.toList()

    override fun getErrorType(): ErrorClassification = ErrorType.DataFetchingException
}
