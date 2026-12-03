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
import io.micronaut.core.annotation.Nullable
import io.micronaut.graphql.tools.annotation.GraphQLField
import io.micronaut.graphql.tools.annotation.GraphQLInput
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
@GraphQLType
class DirectScalarValues {
    final String text = 'test'
    final boolean flag = true
    final Boolean boxedFlag = false
    final int number = Integer.MAX_VALUE
    final Integer boxedNumber = Integer.MIN_VALUE
    final float ratio = Float.MAX_VALUE
    final Float boxedRatio = Float.MIN_VALUE
    final String id = 'id'
    final long longValue = Long.MAX_VALUE
    final Long boxedLong = Long.MIN_VALUE
    final short shortValue = Short.MAX_VALUE
    final Short boxedShort = Short.MIN_VALUE
    final BigDecimal decimal = BigDecimal.ZERO
    final BigInteger integer = BigInteger.ONE

    @GraphQLField
    String requiredText(String text) { return text }

    @GraphQLField
    String standardArguments(@Nullable String optionalText,
                             boolean flag, Boolean boxedFlag, @Nullable Boolean optionalFlag,
                             int number, Integer boxedNumber, @Nullable Integer optionalNumber,
                             float ratio, Float boxedRatio, @Nullable Float optionalRatio,
                             @Nullable String id, String requiredId) {
        return ("$optionalText|$flag|$boxedFlag|$optionalFlag|$number|$boxedNumber|$optionalNumber|" +
                "$ratio|$boxedRatio|$optionalRatio|$id|$requiredId").toString()
    }

    @GraphQLField
    String extendedArguments(long longValue, Long boxedLong, @Nullable Long optionalLong,
                             short shortValue, Short boxedShort, @Nullable Short optionalShort,
                             BigDecimal decimal, @Nullable BigDecimal optionalDecimal,
                             @Nullable BigInteger integer, BigInteger requiredInteger) {
        return ("$longValue|$boxedLong|$optionalLong|$shortValue|$boxedShort|$optionalShort|" +
                "${decimal.toPlainString()}|${optionalDecimal?.toPlainString()}|$integer|$requiredInteger").toString()
    }

    @GraphQLField
    String standardInput(MappedStandardScalarInput input) {
        return input.text + '|' + standardArguments(input.optionalText,
                input.flag, input.boxedFlag, input.optionalFlag, input.number, input.boxedNumber,
                input.optionalNumber, input.ratio, input.boxedRatio, input.optionalRatio, input.id, input.requiredId)
    }

    @GraphQLField
    String extendedInput(ExtendedScalarInput input) {
        return extendedArguments(input.longValue, input.boxedLong, input.optionalLong,
                input.shortValue, input.boxedShort, input.optionalShort,
                input.decimal, input.optionalDecimal, input.integer, input.requiredInteger)
    }
}

@CompileStatic
@GraphQLType
class NullableDirectScalarValues {
    final String text = 'test'
    final boolean flag = true
    final Boolean boxedFlag = false
    final int number = Integer.MAX_VALUE
    final Integer boxedNumber = Integer.MIN_VALUE
    final float ratio = Float.MAX_VALUE
    final Float boxedRatio = Float.MIN_VALUE
    final String id = 'id'
    final long longValue = Long.MAX_VALUE
    final Long boxedLong = Long.MIN_VALUE
    final short shortValue = Short.MAX_VALUE
    final Short boxedShort = Short.MIN_VALUE
    final BigDecimal decimal = BigDecimal.ZERO
    final BigInteger integer = BigInteger.ONE
}

@CompileStatic
@GraphQLInput
class MappedStandardScalarInput {
    String text
    String optionalText
    boolean flag
    Boolean boxedFlag
    Boolean optionalFlag
    int number
    Integer boxedNumber
    Integer optionalNumber
    float ratio
    Float boxedRatio
    Float optionalRatio
    String id
    String requiredId
}

@CompileStatic
@GraphQLInput
class ExtendedScalarInput {
    long longValue
    Long boxedLong
    Long optionalLong
    short shortValue
    Short boxedShort
    Short optionalShort
    BigDecimal decimal
    BigDecimal optionalDecimal
    BigInteger integer
    BigInteger requiredInteger
}

@CompileStatic
@GraphQLType
class NullablePrimitiveScalars {
    @GraphQLField
    String arguments(boolean flag, int number, float ratio, long longValue, short shortValue) {
        return "$flag|$number|$ratio|$longValue|$shortValue".toString()
    }

    @GraphQLField
    String input(NullablePrimitiveScalarInput input) {
        return arguments(input.flag, input.number, input.ratio, input.longValue, input.shortValue)
    }
}

@CompileStatic
@GraphQLInput
class NullablePrimitiveScalarInput {
    boolean flag
    int number
    float ratio
    long longValue
    short shortValue
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'mapped-scalars')
class MappedScalarsQueries {
    AsyncScalarValues asyncScalarValues() { return new AsyncScalarValues() }
    NullableAsyncScalarValues nullableAsyncScalarValues() { return new NullableAsyncScalarValues() }
    DirectScalarValues directScalarValues() { return new DirectScalarValues() }
    NullableDirectScalarValues nullableDirectScalarValues() { return new NullableDirectScalarValues() }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'mapped-scalars-permissive')
class PermissiveMappedScalarsQueries {
    NullablePrimitiveScalars nullablePrimitiveScalars() { return new NullablePrimitiveScalars() }
}
