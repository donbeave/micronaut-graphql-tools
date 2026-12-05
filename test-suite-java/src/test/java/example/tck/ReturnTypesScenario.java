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
import io.micronaut.core.async.annotation.SingleResult;
import io.micronaut.core.async.publisher.CompletableFuturePublisher;
import io.micronaut.core.async.publisher.Publishers;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import io.reactivex.Completable;
import io.reactivex.Maybe;
import io.reactivex.Single;
import org.reactivestreams.Publisher;
import io.micronaut.core.annotation.Introspected;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Queue;
import java.util.Set;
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

        public Optional<String> getNote() {
            return Optional.of("a note");
        }

        public Optional<String> getMissingNote() {
            return Optional.empty();
        }
    }

    @Singleton
    @GraphQLTypeResolver(Greeting.class)
    @Requires(property = "tck.scenario", value = "return-types")
    public static class GreetingResolver {

        public String contextLabel(Greeting greeting, DataFetchingEnvironment environment) {
            return greeting.getMessage() + "@" + environment.getLocalContext();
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

    @Introspected
    public static class IntrospectedPayload {
        private final String username;

        public IntrospectedPayload(String username) {
            this.username = username;
        }

        public String getUsername() { return username; }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "return-types")
    public static class Queries {

        public String standardString() {
            return "test";
        }

        public String standardStringNonNull() {
            return "test";
        }

        public boolean standardBooleanPrimitive() {
            return true;
        }

        public Boolean standardBooleanBoxed() {
            return false;
        }

        public boolean standardBooleanPrimitiveNullable() {
            return true;
        }

        public Boolean standardBooleanBoxedNonNull() {
            return false;
        }

        public int standardIntPrimitive() {
            return Integer.MAX_VALUE;
        }

        public Integer standardIntBoxed() {
            return Integer.MIN_VALUE;
        }

        public int standardIntPrimitiveNullable() {
            return Integer.MAX_VALUE;
        }

        public Integer standardIntBoxedNonNull() {
            return Integer.MIN_VALUE;
        }

        public float standardFloatPrimitive() {
            return Float.MAX_VALUE;
        }

        public Float standardFloatBoxed() {
            return Float.MIN_VALUE;
        }

        public float standardFloatPrimitiveNullable() {
            return Float.MAX_VALUE;
        }

        public Float standardFloatBoxedNonNull() {
            return Float.MIN_VALUE;
        }

        public String standardId() {
            return "id";
        }

        public String standardIdNonNull() {
            return "id";
        }

        public long testLong1Nullable() {
            return Long.MAX_VALUE;
        }

        public Long testLong2Nullable() {
            return Long.MIN_VALUE;
        }

        public short testShort1Nullable() {
            return Short.MAX_VALUE;
        }

        public Short testShort2Nullable() {
            return Short.MIN_VALUE;
        }

        public BigDecimal testBigDecimalNullable() {
            return BigDecimal.ZERO;
        }

        public BigInteger testBigIntegerNullable() {
            return BigInteger.ONE;
        }

        public long testLong1NonNull() {
            return Long.MAX_VALUE;
        }

        public Long testLong2NonNull() {
            return Long.MIN_VALUE;
        }

        public short testShort1NonNull() {
            return Short.MAX_VALUE;
        }

        public Short testShort2NonNull() {
            return Short.MIN_VALUE;
        }

        public BigDecimal testBigDecimalNonNull() {
            return BigDecimal.ZERO;
        }

        public BigInteger testBigIntegerNonNull() {
            return BigInteger.ONE;
        }

        public List<String> testStringNullable() {
            return List.of("test1", "test2");
        }

        public List<Boolean> testBooleanNullable() {
            return List.of(false, true);
        }

        public List<Integer> testIntNullable() {
            return List.of(Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        public List<Float> testFloatNullable() {
            return List.of(Float.MIN_VALUE, Float.MAX_VALUE);
        }

        public List<String> testIdNullable() {
            return List.of("id1", "id2");
        }

        public List<String> testStringNonNullElements() {
            return List.of("test1", "test2");
        }

        public List<Boolean> testBooleanNonNullElements() {
            return List.of(false, true);
        }

        public List<Integer> testIntNonNullElements() {
            return List.of(Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        public List<Float> testFloatNonNullElements() {
            return List.of(Float.MIN_VALUE, Float.MAX_VALUE);
        }

        public List<String> testIdNonNullElements() {
            return List.of("id1", "id2");
        }

        public List<String> testStringNonNullList() {
            return List.of("test1", "test2");
        }

        public List<Boolean> testBooleanNonNullList() {
            return List.of(false, true);
        }

        public List<Integer> testIntNonNullList() {
            return List.of(Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        public List<Float> testFloatNonNullList() {
            return List.of(Float.MIN_VALUE, Float.MAX_VALUE);
        }

        public List<String> testIdNonNullList() {
            return List.of("id1", "id2");
        }

        public List<String> testStringNonNullListAndElements() {
            return List.of("test1", "test2");
        }

        public List<Boolean> testBooleanNonNullListAndElements() {
            return List.of(false, true);
        }

        public List<Integer> testIntNonNullListAndElements() {
            return List.of(Integer.MIN_VALUE, Integer.MAX_VALUE);
        }

        public List<Float> testFloatNonNullListAndElements() {
            return List.of(Float.MIN_VALUE, Float.MAX_VALUE);
        }

        public List<String> testIdNonNullListAndElements() {
            return List.of("id1", "id2");
        }

        public List<String> testList() {
            return List.of("test1", "test2");
        }

        public Set<String> testSet() {
            return new LinkedHashSet<>(List.of("test1", "test2"));
        }

        public Queue<String> testQueue() {
            return new LinkedList<>(List.of("test1", "test2"));
        }

        public Iterable<String> testIterable() {
            return List.of("test1", "test2");
        }

        public Iterator<String> testIterator() {
            return List.of("test1", "test2").iterator();
        }

        public Greeting plain() {
            return new Greeting("hello");
        }

        public Greeting plainAgain() {
            return new Greeting("goodbye");
        }

        public Optional<Greeting> present() {
            return Optional.of(new Greeting("present"));
        }

        public Optional<Greeting> absent() {
            return Optional.empty();
        }

        public List<Optional<String>> optionalNames() {
            return List.of(Optional.of("one"), Optional.empty(), Optional.of("three"));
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

        public CompletionStage<String> futureStandardStringNullable() { return CompletableFuture.completedFuture("test"); }
        public CompletionStage<String> futureStandardStringNonNull() { return CompletableFuture.completedFuture("test"); }
        public CompletionStage<Boolean> futureStandardBooleanNullable() { return CompletableFuture.completedFuture(false); }
        public CompletionStage<Boolean> futureStandardBooleanNonNull() { return CompletableFuture.completedFuture(false); }
        public CompletionStage<Integer> futureStandardIntNullable() { return CompletableFuture.completedFuture(Integer.MIN_VALUE); }
        public CompletionStage<Integer> futureStandardIntNonNull() { return CompletableFuture.completedFuture(Integer.MIN_VALUE); }
        public CompletionStage<Float> futureStandardFloatNullable() { return CompletableFuture.completedFuture(Float.MIN_VALUE); }
        public CompletionStage<Float> futureStandardFloatNonNull() { return CompletableFuture.completedFuture(Float.MIN_VALUE); }
        public CompletionStage<String> futureStandardIdNullable() { return CompletableFuture.completedFuture("id"); }
        public CompletionStage<String> futureStandardIdNonNull() { return CompletableFuture.completedFuture("id"); }
        public CompletionStage<Long> futureLongNullable() { return CompletableFuture.completedFuture(Long.MIN_VALUE); }
        public CompletionStage<Long> futureLongNonNull() { return CompletableFuture.completedFuture(Long.MIN_VALUE); }
        public CompletionStage<Short> futureShortNullable() { return CompletableFuture.completedFuture(Short.MIN_VALUE); }
        public CompletionStage<Short> futureShortNonNull() { return CompletableFuture.completedFuture(Short.MIN_VALUE); }
        public CompletionStage<BigDecimal> futureBigDecimalNullable() { return CompletableFuture.completedFuture(BigDecimal.ZERO); }
        public CompletionStage<BigDecimal> futureBigDecimalNonNull() { return CompletableFuture.completedFuture(BigDecimal.ZERO); }
        public CompletionStage<BigInteger> futureBigIntegerNullable() { return CompletableFuture.completedFuture(BigInteger.ONE); }
        public CompletionStage<BigInteger> futureBigIntegerNonNull() { return CompletableFuture.completedFuture(BigInteger.ONE); }

        public IntrospectedPayload introspectedPayload() {
            return new IntrospectedPayload("test");
        }

        public DataFetcherResult<Greeting> result() {
            return greetingResult("from a data fetcher result", "field");
        }

        public CompletionStage<DataFetcherResult<Greeting>> futureResult() {
            return CompletableFuture.supplyAsync(() -> greetingResult("async", "future"));
        }

        public List<DataFetcherResult<Greeting>> listResults() {
            return List.of(greetingResult("one", "first"), greetingResult("two", "second"));
        }

        private static DataFetcherResult<Greeting> greetingResult(String message, String context) {
            return DataFetcherResult.<Greeting>newResult().data(new Greeting(message)).localContext(context).build();
        }

        public DataFetcherResult<Optional<String>> optionalResult(boolean present) {
            return DataFetcherResult.<Optional<String>>newResult()
                    .data(present ? Optional.of("wrapped") : Optional.empty())
                    .build();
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

        public OptionalDouble primitiveAbsentRatio() {
            return OptionalDouble.empty();
        }

        public OptionalLong primitiveLong() {
            return OptionalLong.of(9_000_000_000L);
        }

        public OptionalLong primitiveAbsentLong() {
            return OptionalLong.empty();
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

        public Mono<Greeting> reactiveRequired() {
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

        public Single<String> rx2Single() {
            return Single.just("rx2 single");
        }

        public Maybe<String> rx2Maybe() {
            return Maybe.just("rx2 maybe");
        }

        public Completable rx2Completable() {
            return Completable.complete();
        }

        public Single<String> rx2Failing() {
            return Single.error(new IllegalStateException("rx2 publisher failed"));
        }

        public io.reactivex.rxjava3.core.Single<String> rx3Single() {
            return io.reactivex.rxjava3.core.Single.just("rx3 single");
        }

        public io.reactivex.rxjava3.core.Maybe<String> rx3Maybe() {
            return io.reactivex.rxjava3.core.Maybe.just("rx3 maybe");
        }

        public io.reactivex.rxjava3.core.Maybe<String> rx3EmptyMaybe() {
            return io.reactivex.rxjava3.core.Maybe.empty();
        }

        public io.reactivex.rxjava3.core.Completable rx3Completable() {
            return io.reactivex.rxjava3.core.Completable.complete();
        }

        public io.reactivex.rxjava3.core.Single<String> rx3Failing() {
            return io.reactivex.rxjava3.core.Single.error(new IllegalStateException("rx3 publisher failed"));
        }

        public CompletableFuturePublisher<String> futurePublisher() {
            return (CompletableFuturePublisher<String>) Publishers.fromCompletableFuture(
                    CompletableFuture.supplyAsync(() -> "future publisher"));
        }

        public CompletableFuturePublisher<String> futurePublisherFailing() {
            return (CompletableFuturePublisher<String>) Publishers.fromCompletableFuture(
                    CompletableFuture.<String>failedFuture(new IllegalStateException("future publisher failed")));
        }

        @SingleResult
        public Publisher<String> singleResultPublisher() {
            return Flux.just("single publisher");
        }

        @SingleResult
        public Flux<String> singleResultFlux() {
            return Flux.just("first", "ignored");
        }

        @SingleResult
        public Flux<String> singleResultFailing() {
            return Flux.error(new IllegalStateException("single publisher failed"));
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
