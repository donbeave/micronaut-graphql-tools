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

import jakarta.inject.Singleton;
import graphql.GraphqlErrorBuilder;
import graphql.execution.DataFetcherResult;
import graphql.schema.DataFetchingEnvironment;
import io.micronaut.context.annotation.Requires;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * The fixtures of the TCK scenario {@code return-types}.
 */
public final class ReturnTypesScenario {

    private ReturnTypesScenario() {
    }

    @GraphQLType
    public static class Greeting {
        private final String message;

        public Greeting(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    @GraphQLType
    public static class Scalars {
        public int getCount() {
            return Integer.MAX_VALUE;
        }

        public double getRatio() {
            return 0.5;
        }

        public boolean isFlag() {
            return true;
        }

        public String getId() {
            return "9007199254740993";
        }

        public Double getBig() {
            return null;
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "return-types")
    public static class Queries {

        public Greeting plain() {
            return new Greeting("hello");
        }

        public Optional<Greeting> present() {
            return Optional.of(new Greeting("present"));
        }

        public Optional<Greeting> absent() {
            return Optional.empty();
        }

        public CompletionStage<Greeting> future(String name) {
            return CompletableFuture.supplyAsync(() -> new Greeting("hello " + name));
        }

        public CompletionStage<List<Greeting>> futureList() {
            return CompletableFuture.supplyAsync(() -> List.of(new Greeting("one"), new Greeting("two")));
        }

        public CompletionStage<Optional<Greeting>> futureAbsent() {
            return CompletableFuture.completedFuture(Optional.empty());
        }

        public DataFetcherResult<Greeting> result() {
            return DataFetcherResult.<Greeting>newResult().data(new Greeting("from a data fetcher result")).build();
        }

        public DataFetcherResult<List<Greeting>> partial(DataFetchingEnvironment environment) {
            return DataFetcherResult.<List<Greeting>>newResult()
                    .data(Arrays.asList(new Greeting("loaded"), null))
                    .error(GraphqlErrorBuilder.newError(environment).message("the second element could not be loaded").build())
                    .build();
        }

        public List<Integer> nulls() {
            return Arrays.asList(1, null, 3);
        }

        public String nothing() {
            return null;
        }

        public Scalars scalars() {
            return new Scalars();
        }

        public OptionalInt primitiveCount() {
            return OptionalInt.of(7);
        }

        public OptionalInt primitiveAbsentCount() {
            return OptionalInt.empty();
        }

        public OptionalDouble primitiveRatio() {
            return OptionalDouble.of(0.5);
        }

        public List<OptionalInt> primitiveCounts() {
            return List.of(OptionalInt.of(1), OptionalInt.empty(), OptionalInt.of(3));
        }

        // tag::publisher-returns[]
        public Mono<Greeting> reactiveOne(String name) {
            return Mono.just(new Greeting("hello " + name));
        }

        public Flux<Greeting> reactiveMany() {
            return Flux.just(new Greeting("one"), new Greeting("two"));
        }
        // end::publisher-returns[]

        public Mono<Greeting> reactiveAbsent() {
            return Mono.empty();
        }

        public Flux<Greeting> reactiveNone() {
            return Flux.empty();
        }

        public Mono<Greeting> reactiveFailing() {
            return Mono.error(new IllegalStateException("reactive boom"));
        }

        public Flux<Greeting> reactiveManyFailing() {
            return Flux.concat(Flux.just(new Greeting("lost")), Flux.error(new IllegalStateException("reactive boom")));
        }

        public Mono<List<Greeting>> reactiveList() {
            return Mono.just(List.of(new Greeting("list-one"), new Greeting("list-two")));
        }

        public Flux<List<Integer>> reactiveNested() {
            return Flux.just(List.of(1, 2), List.of(3));
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "return-types")
    public static class Mutations {

        public Mono<Greeting> reactiveRename(String name) {
            return Mono.just(new Greeting(name));
        }

        public Flux<Greeting> reactiveRenameAll(List<String> names) {
            return Flux.fromIterable(names).map(Greeting::new);
        }
    }

}
