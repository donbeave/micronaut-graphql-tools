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
@file:Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")

package example.tck

import io.micronaut.context.annotation.Requires
import io.micronaut.graphql.tools.annotation.GraphQLField
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import jakarta.inject.Singleton
import java.math.BigDecimal
import java.math.BigInteger
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.lang.Boolean as BoxedBoolean
import java.lang.Float as BoxedFloat
import java.lang.Integer as BoxedInteger
import java.lang.Long as BoxedLong
import java.lang.Short as BoxedShort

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

@GraphQLType
class DirectScalarValues {
    val text: String = "test"
    val flag: Boolean = true
    val boxedFlag: BoxedBoolean = BoxedBoolean::class.java.cast(false)
    val number: Int = Int.MAX_VALUE
    val boxedNumber: BoxedInteger = BoxedInteger::class.java.cast(Int.MIN_VALUE)
    val ratio: Float = Float.MAX_VALUE
    val boxedRatio: BoxedFloat = BoxedFloat::class.java.cast(Float.MIN_VALUE)
    val id: String = "id"
    val longValue: Long = Long.MAX_VALUE
    val boxedLong: BoxedLong = BoxedLong::class.java.cast(Long.MIN_VALUE)
    val shortValue: Short = Short.MAX_VALUE
    val boxedShort: BoxedShort = BoxedShort::class.java.cast(Short.MIN_VALUE)
    val decimal: BigDecimal = BigDecimal.ZERO
    val integer: BigInteger = BigInteger.ONE

    @GraphQLField
    fun requiredText(text: String): String = text

    @GraphQLField
    fun standardArguments(
        optionalText: String?,
        flag: Boolean, boxedFlag: Boolean?, optionalFlag: Boolean?,
        number: Int, boxedNumber: Int?, optionalNumber: Int?,
        ratio: Float, boxedRatio: Float?, optionalRatio: Float?,
        id: String?, requiredId: String,
    ): String =
        "$optionalText|$flag|$boxedFlag|$optionalFlag|$number|$boxedNumber|$optionalNumber|" +
            "$ratio|$boxedRatio|$optionalRatio|$id|$requiredId"

    @GraphQLField
    fun extendedArguments(
        longValue: Long, boxedLong: Long?, optionalLong: Long?,
        shortValue: Short, boxedShort: Short?, optionalShort: Short?,
        decimal: BigDecimal, optionalDecimal: BigDecimal?,
        integer: BigInteger?, requiredInteger: BigInteger,
    ): String =
        "$longValue|$boxedLong|$optionalLong|$shortValue|$boxedShort|$optionalShort|" +
            "${decimal.toPlainString()}|${optionalDecimal?.toPlainString()}|$integer|$requiredInteger"

    @GraphQLField
    fun standardInput(input: MappedStandardScalarInput): String =
        "${input.text}|" + standardArguments(
            input.optionalText, input.flag, input.boxedFlag, input.optionalFlag,
            input.number, input.boxedNumber, input.optionalNumber, input.ratio, input.boxedRatio,
            input.optionalRatio, input.id, input.requiredId,
        )

    @GraphQLField
    fun extendedInput(input: ExtendedScalarInput): String =
        extendedArguments(
            input.longValue, input.boxedLong, input.optionalLong, input.shortValue, input.boxedShort,
            input.optionalShort, input.decimal, input.optionalDecimal, input.integer, input.requiredInteger,
        )
}

@GraphQLType
class NullableDirectScalarValues {
    val text: String? = "test"
    val flag: Boolean = true
    val boxedFlag: Boolean? = false
    val number: Int = Int.MAX_VALUE
    val boxedNumber: Int? = Int.MIN_VALUE
    val ratio: Float = Float.MAX_VALUE
    val boxedRatio: Float? = Float.MIN_VALUE
    val id: String? = "id"
    val longValue: Long = Long.MAX_VALUE
    val boxedLong: Long? = Long.MIN_VALUE
    val shortValue: Short = Short.MAX_VALUE
    val boxedShort: Short? = Short.MIN_VALUE
    val decimal: BigDecimal? = BigDecimal.ZERO
    val integer: BigInteger? = BigInteger.ONE
}

@GraphQLInput
class MappedStandardScalarInput {
    lateinit var text: String
    var optionalText: String? = null
    var flag: Boolean = false
    var boxedFlag: Boolean? = null
    var optionalFlag: Boolean? = null
    var number: Int = 0
    var boxedNumber: Int? = null
    var optionalNumber: Int? = null
    var ratio: Float = 0f
    var boxedRatio: Float? = null
    var optionalRatio: Float? = null
    var id: String? = null
    lateinit var requiredId: String
}

@GraphQLInput
class ExtendedScalarInput {
    var longValue: Long = 0
    var boxedLong: Long? = null
    var optionalLong: Long? = null
    var shortValue: Short = 0
    var boxedShort: Short? = null
    var optionalShort: Short? = null
    lateinit var decimal: BigDecimal
    var optionalDecimal: BigDecimal? = null
    var integer: BigInteger? = null
    lateinit var requiredInteger: BigInteger
}

@GraphQLType
class NullablePrimitiveScalars {
    @GraphQLField
    fun arguments(flag: Boolean, number: Int, ratio: Float, longValue: Long, shortValue: Short): String? =
        "$flag|$number|$ratio|$longValue|$shortValue"

    @GraphQLField
    fun input(input: NullablePrimitiveScalarInput): String? =
        arguments(input.flag, input.number, input.ratio, input.longValue, input.shortValue)
}

@GraphQLInput
class NullablePrimitiveScalarInput {
    var flag: Boolean = false
    var number: Int = 0
    var ratio: Float = 0f
    var longValue: Long = 0
    var shortValue: Short = 0
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "mapped-scalars")
class MappedScalarsQueries {
    fun asyncScalarValues(): AsyncScalarValues = AsyncScalarValues()
    fun nullableAsyncScalarValues(): NullableAsyncScalarValues = NullableAsyncScalarValues()
    fun directScalarValues(): DirectScalarValues = DirectScalarValues()
    fun nullableDirectScalarValues(): NullableDirectScalarValues = NullableDirectScalarValues()
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "mapped-scalars-permissive")
class PermissiveMappedScalarsQueries {
    fun nullablePrimitiveScalars(): NullablePrimitiveScalars = NullablePrimitiveScalars()
}
