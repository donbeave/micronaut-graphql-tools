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

import java.util.OptionalDouble
import java.util.OptionalInt
import java.util.OptionalLong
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

    Optional<String> getNote() {
        return Optional.of('a note')
    }

    Optional<String> getMissingNote() {
        return Optional.empty()
    }
}

@CompileStatic
@Singleton
@GraphQLTypeResolver(Greeting)
@Requires(property = 'tck.scenario', value = 'return-types')
class GreetingResolver {

    String contextLabel(Greeting greeting, DataFetchingEnvironment environment) {
        return greeting.message + '@' + environment.getLocalContext()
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
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'return-types')
class ReturnTypesQueries {

    Greeting plain() {
        return new Greeting('hello')
    }

    Optional<Greeting> present() {
        return Optional.of(new Greeting('present'))
    }

    Optional<Greeting> absent() {
        return Optional.empty()
    }

    List<Optional<String>> optionalNames() {
        return [Optional.of('one'), Optional.<String> empty(), Optional.of('three')]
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
        return greetingResult('from a data fetcher result', 'field')
    }

    CompletionStage<DataFetcherResult<Greeting>> futureResult() {
        return CompletableFuture.supplyAsync { greetingResult('async', 'future') }
    }

    List<DataFetcherResult<Greeting>> listResults() {
        return [greetingResult('one', 'first'), greetingResult('two', 'second')]
    }

    private static DataFetcherResult<Greeting> greetingResult(String message, String context) {
        return DataFetcherResult.<Greeting> newResult().data(new Greeting(message)).localContext(context).build()
    }

    DataFetcherResult<Optional<String>> optionalResult(boolean present) {
        return DataFetcherResult.<Optional<String>> newResult()
                .data(present ? Optional.of('wrapped') : Optional.<String> empty())
                .build()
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

    OptionalDouble primitiveAbsentRatio() {
        return OptionalDouble.empty()
    }

    OptionalLong primitiveLong() {
        return OptionalLong.of(9_000_000_000L)
    }

    OptionalLong primitiveAbsentLong() {
        return OptionalLong.empty()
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

    Mono<Greeting> reactiveRequired() {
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

    Mono<List<Greeting>> reactiveList() {
        return Mono.just([new Greeting('list-one'), new Greeting('list-two')])
    }

    Flux<List<Integer>> reactiveNested() {
        return Flux.just([1, 2], [3])
    }

    Single<String> rx2Single() {
        return Single.just('rx2 single')
    }

    Maybe<String> rx2Maybe() {
        return Maybe.just('rx2 maybe')
    }

    Completable rx2Completable() {
        return Completable.complete()
    }

    Single<String> rx2Failing() {
        return Single.error(new IllegalStateException('rx2 publisher failed'))
    }

    Rx3Single<String> rx3Single() {
        return Rx3Single.just('rx3 single')
    }

    Rx3Maybe<String> rx3Maybe() {
        return Rx3Maybe.just('rx3 maybe')
    }

    Rx3Maybe<String> rx3EmptyMaybe() {
        return Rx3Maybe.empty()
    }

    Rx3Completable rx3Completable() {
        return Rx3Completable.complete()
    }

    Rx3Single<String> rx3Failing() {
        return Rx3Single.error(new IllegalStateException('rx3 publisher failed'))
    }

    CompletableFuturePublisher<String> futurePublisher() {
        return (CompletableFuturePublisher<String>) Publishers.fromCompletableFuture(
                CompletableFuture.<String> supplyAsync { 'future publisher' })
    }

    CompletableFuturePublisher<String> futurePublisherFailing() {
        return (CompletableFuturePublisher<String>) Publishers.fromCompletableFuture(
                CompletableFuture.<String> failedFuture(new IllegalStateException('future publisher failed')))
    }

    @SingleResult
    Publisher<String> singleResultPublisher() {
        return Flux.just('single publisher')
    }

    @SingleResult
    Flux<String> singleResultFlux() {
        return Flux.just('first', 'ignored')
    }

    @SingleResult
    Flux<String> singleResultFailing() {
        return Flux.error(new IllegalStateException('single publisher failed'))
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'return-types')
class ReturnTypesMutations {

    Mono<Greeting> reactiveRename(String name) {
        return Mono.just(new Greeting(name))
    }

    Flux<Greeting> reactiveRenameAll(List<String> names) {
        return Flux.fromIterable(names).map { new Greeting(it) }
    }
}
