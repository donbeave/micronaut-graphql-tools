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
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType

import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

import java.util.OptionalDouble
import java.util.OptionalInt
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

    Mono<List<Greeting>> reactiveList() {
        return Mono.just([new Greeting('list-one'), new Greeting('list-two')])
    }

    Flux<List<Integer>> reactiveNested() {
        return Flux.just([1, 2], [3])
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
