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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.util.Optional
import java.util.OptionalDouble
import java.util.OptionalInt
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

// The fixtures of the TCK scenario `return-types`.

@GraphQLType
class Greeting(val message: String)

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

    fun future(name: String): CompletionStage<Greeting> = CompletableFuture.supplyAsync { Greeting("hello $name") }

    fun futureList(): CompletionStage<List<Greeting>> = CompletableFuture.supplyAsync { listOf(Greeting("one"), Greeting("two")) }

    fun futureAbsent(): CompletionStage<Optional<Greeting>> = CompletableFuture.completedFuture(Optional.empty())

    fun result(): DataFetcherResult<Greeting> = DataFetcherResult.newResult<Greeting>().data(Greeting("from a data fetcher result")).build()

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

    fun primitiveCounts(): List<OptionalInt> = listOf(OptionalInt.of(1), OptionalInt.empty(), OptionalInt.of(3))

    // tag::publisher-returns[]
    fun reactiveOne(name: String): Mono<Greeting> = Mono.just(Greeting("hello $name"))

    fun reactiveMany(): Flux<Greeting> = Flux.just(Greeting("one"), Greeting("two"))
    // end::publisher-returns[]

    fun reactiveAbsent(): Mono<Greeting> = Mono.empty()

    fun reactiveNone(): Flux<Greeting> = Flux.empty()

    fun reactiveFailing(): Mono<Greeting> = Mono.error(IllegalStateException("reactive boom"))

    fun reactiveManyFailing(): Flux<Greeting> =
        Flux.concat(Flux.just(Greeting("lost")), Flux.error<Greeting>(IllegalStateException("reactive boom")))

    fun reactiveList(): Mono<List<Greeting>> = Mono.just(listOf(Greeting("list-one"), Greeting("list-two")))

    fun reactiveNested(): Flux<List<Int>> = Flux.just(listOf(1, 2), listOf(3))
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
