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

import graphql.schema.DataFetchingEnvironment
import graphql.schema.GraphQLNamedType
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton
import java.math.BigDecimal
import java.math.BigInteger
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

/** The fixtures of the TCK scenario `type-resolver`. */
interface ResolverSubject {
    fun getUsername(): String
}

@GraphQLType(ResolverSubject::class)
class ResolverSubjectBean(private val label: String) : ResolverSubject {
    override fun getUsername(): String = label
}

@GraphQLType
class ResolverClassSubject {
    val username: String = "riley"
}

@Introspected
class ResolverIntrospectedUser {
    val username: String = "test"
}

@GraphQLType
data class ResolverPaymentMethod(val number: String)

@GraphQLInput
data class ResolverStandardInput(
    val testString: String?,
    val testBoolean1: Boolean,
    val testBoolean2: Boolean?,
    val testInt1: Int,
    val testInt2: Int?,
    val testFloat1: Float,
    val testFloat2: Float?,
    val testID: String?,
)

@GraphQLInput
data class ResolverRequiredStandardInput(
    val testString: String,
    val testBoolean1: Boolean,
    val testBoolean2: Boolean,
    val testInt1: Int,
    val testInt2: Int,
    val testFloat1: Float,
    val testFloat2: Float,
    val testID: String,
)

@GraphQLInput
data class ResolverExtendedInput(
    val testLong1: Long,
    val testLong2: Long?,
    val testShort1: Short,
    val testShort2: Short?,
    val testBigDecimal: BigDecimal?,
    val testBigInteger: BigInteger?,
)

@GraphQLInput
data class ResolverRequiredExtendedInput(
    val testLong1: Long,
    val testLong2: Long,
    val testShort1: Short,
    val testShort2: Short,
    val testBigDecimal: BigDecimal,
    val testBigInteger: BigInteger,
)

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "type-resolver")
class TypeResolverQueries {
    fun resolverSubject(): ResolverSubject = ResolverSubjectBean("taylor")

    fun resolverClassSubject(): ResolverClassSubject = ResolverClassSubject()

    fun resolverIntrospectedUser(): ResolverIntrospectedUser = ResolverIntrospectedUser()
}

@Singleton
@GraphQLTypeResolver(ResolverSubject::class)
@Requires(property = "tck.scenario", value = "type-resolver")
class SubjectResolver {
    fun avatar(subject: ResolverSubject): String = "${subject.getUsername()}.png"

    fun sourceAndField(subject: ResolverSubject, environment: DataFetchingEnvironment): String =
        "${subject.getUsername()}:${(environment.parentType as GraphQLNamedType).name}:${environment.fieldDefinition.name}"

    fun paymentMethodList(subject: ResolverSubject, environment: DataFetchingEnvironment): List<ResolverPaymentMethod> {
        check((environment.parentType as GraphQLNamedType).name == "ResolverSubject")
        check(environment.field.name == "paymentMethodList")
        return listOf(ResolverPaymentMethod("123"), ResolverPaymentMethod("456"))
    }
}

@Singleton
@GraphQLTypeResolver(ResolverClassSubject::class)
@Requires(property = "tck.scenario", value = "type-resolver")
class ClassSubjectResolver {
    fun avatar(subject: ResolverClassSubject): String = "${subject.username}.png"

    fun testString(subject: ResolverClassSubject): String = "test"

    fun testBoolean1(subject: ResolverClassSubject): Boolean = true

    fun testBoolean2(subject: ResolverClassSubject): Boolean? = false

    fun testInt1(subject: ResolverClassSubject): Int = Int.MAX_VALUE

    fun testInt2(subject: ResolverClassSubject): Int? = Int.MIN_VALUE

    fun testFloat1(subject: ResolverClassSubject): Float = Float.MAX_VALUE

    fun testFloat2(subject: ResolverClassSubject): Float? = Float.MIN_VALUE

    fun testID(subject: ResolverClassSubject): String = "id"

    fun asyncTestString(subject: ResolverClassSubject): CompletionStage<String> =
        CompletableFuture.completedFuture("test")

    fun asyncTestBoolean(subject: ResolverClassSubject): CompletionStage<Boolean> =
        CompletableFuture.completedFuture(false)

    fun asyncTestInt(subject: ResolverClassSubject): CompletionStage<Int> =
        CompletableFuture.completedFuture(Int.MIN_VALUE)

    fun asyncTestFloat(subject: ResolverClassSubject): CompletionStage<Float> =
        CompletableFuture.completedFuture(Float.MIN_VALUE)

    fun asyncTestID(subject: ResolverClassSubject): CompletionStage<String> =
        CompletableFuture.completedFuture("id")

    fun extendedLong1(subject: ResolverClassSubject): Long = Long.MAX_VALUE

    fun extendedLong2(subject: ResolverClassSubject): Long? = Long.MIN_VALUE

    fun extendedShort1(subject: ResolverClassSubject): Short = Short.MAX_VALUE

    fun extendedShort2(subject: ResolverClassSubject): Short? = Short.MIN_VALUE

    fun extendedBigDecimal(subject: ResolverClassSubject): BigDecimal = BigDecimal.ZERO

    fun extendedBigInteger(subject: ResolverClassSubject): BigInteger = BigInteger.ONE

    fun extendedAsyncLong(subject: ResolverClassSubject): CompletionStage<Long> =
        CompletableFuture.completedFuture(Long.MIN_VALUE)

    fun extendedAsyncShort(subject: ResolverClassSubject): CompletionStage<Short> =
        CompletableFuture.completedFuture(Short.MIN_VALUE)

    fun extendedAsyncBigDecimal(subject: ResolverClassSubject): CompletionStage<BigDecimal> =
        CompletableFuture.completedFuture(BigDecimal.ZERO)

    fun extendedAsyncBigInteger(subject: ResolverClassSubject): CompletionStage<BigInteger> =
        CompletableFuture.completedFuture(BigInteger.ONE)

    fun standardScalarArguments(
        subject: ResolverClassSubject,
        testString: String?, testBoolean1: Boolean, testBoolean2: Boolean?, testInt1: Int, testInt2: Int?,
        testFloat1: Float, testFloat2: Float?, testID: String?,
        requiredTestString: String, requiredTestBoolean1: Boolean, requiredTestBoolean2: Boolean,
        requiredTestInt1: Int, requiredTestInt2: Int, requiredTestFloat1: Float,
        requiredTestFloat2: Float, requiredTestID: String,
    ): String = if (standardValues(testString, testBoolean1, testBoolean2, testInt1, testInt2, testFloat1, testFloat2, testID) &&
        standardValues(requiredTestString, requiredTestBoolean1, requiredTestBoolean2, requiredTestInt1,
            requiredTestInt2, requiredTestFloat1, requiredTestFloat2, requiredTestID)
    ) "valid" else "invalid"

    fun standardScalarInputs(
        subject: ResolverClassSubject,
        input: ResolverStandardInput?,
        requiredInput: ResolverRequiredStandardInput,
    ): String = if (input != null &&
        standardValues(input.testString, input.testBoolean1, input.testBoolean2, input.testInt1, input.testInt2,
            input.testFloat1, input.testFloat2, input.testID) &&
        standardValues(requiredInput.testString, requiredInput.testBoolean1, requiredInput.testBoolean2,
            requiredInput.testInt1, requiredInput.testInt2, requiredInput.testFloat1, requiredInput.testFloat2,
            requiredInput.testID)
    ) "valid" else "invalid"

    fun extendedScalarArguments(
        subject: ResolverClassSubject,
        testLong1: Long, testLong2: Long?, testShort1: Short, testShort2: Short?,
        testBigDecimal: BigDecimal?, testBigInteger: BigInteger?,
        requiredTestLong1: Long, requiredTestLong2: Long, requiredTestShort1: Short, requiredTestShort2: Short,
        requiredTestBigDecimal: BigDecimal, requiredTestBigInteger: BigInteger?,
    ): String = if (extendedValues(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger) &&
        extendedValues(requiredTestLong1, requiredTestLong2, requiredTestShort1, requiredTestShort2,
            requiredTestBigDecimal, requiredTestBigInteger)
    ) "valid" else "invalid"

    fun extendedScalarInputs(
        subject: ResolverClassSubject,
        input: ResolverExtendedInput?,
        requiredInput: ResolverRequiredExtendedInput,
    ): String = if (input != null &&
        extendedValues(input.testLong1, input.testLong2, input.testShort1, input.testShort2,
            input.testBigDecimal, input.testBigInteger) &&
        extendedValues(requiredInput.testLong1, requiredInput.testLong2, requiredInput.testShort1,
            requiredInput.testShort2, requiredInput.testBigDecimal, requiredInput.testBigInteger)
    ) "valid" else "invalid"

}

@GraphQLType
class ResolverRequiredScalarSubject

@GraphQLType
class ResolverRequiredSubject(val username: String?)

@GraphQLType
class ResolverRequiredEnvironmentSubject(val username: String)

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "type-resolver-required")
class RequiredScalarQueries {
    fun resolverRequiredScalarSubject(): ResolverRequiredScalarSubject = ResolverRequiredScalarSubject()

    fun resolverRequiredSubject(): ResolverRequiredSubject = ResolverRequiredSubject("test")

    fun resolverRequiredEnvironmentSubject(): ResolverRequiredEnvironmentSubject = ResolverRequiredEnvironmentSubject("test")

    fun resolverIntrospectedUser(): ResolverIntrospectedUser = ResolverIntrospectedUser()
}

@Singleton
@GraphQLTypeResolver(ResolverRequiredScalarSubject::class)
@Requires(property = "tck.scenario", value = "type-resolver-required")
class RequiredScalarResolver {
    fun testString(subject: ResolverRequiredScalarSubject): String = "test"

    fun testBoolean1(subject: ResolverRequiredScalarSubject): Boolean = true

    fun testBoolean2(subject: ResolverRequiredScalarSubject): Boolean? = false

    fun testInt1(subject: ResolverRequiredScalarSubject): Int = Int.MAX_VALUE

    fun testInt2(subject: ResolverRequiredScalarSubject): Int? = Int.MIN_VALUE

    fun testFloat1(subject: ResolverRequiredScalarSubject): Float = Float.MAX_VALUE

    fun testFloat2(subject: ResolverRequiredScalarSubject): Float? = Float.MIN_VALUE

    fun testID(subject: ResolverRequiredScalarSubject): String = "id"

    fun asyncTestString(subject: ResolverRequiredScalarSubject): CompletionStage<String> =
        CompletableFuture.completedFuture("test")

    fun asyncTestBoolean(subject: ResolverRequiredScalarSubject): CompletionStage<Boolean> =
        CompletableFuture.completedFuture(false)

    fun asyncTestInt(subject: ResolverRequiredScalarSubject): CompletionStage<Int> =
        CompletableFuture.completedFuture(Int.MIN_VALUE)

    fun asyncTestFloat(subject: ResolverRequiredScalarSubject): CompletionStage<Float> =
        CompletableFuture.completedFuture(Float.MIN_VALUE)

    fun asyncTestID(subject: ResolverRequiredScalarSubject): CompletionStage<String> =
        CompletableFuture.completedFuture("id")

    fun extendedLong1(subject: ResolverRequiredScalarSubject): Long = Long.MAX_VALUE

    fun extendedLong2(subject: ResolverRequiredScalarSubject): Long? = Long.MIN_VALUE

    fun extendedShort1(subject: ResolverRequiredScalarSubject): Short = Short.MAX_VALUE

    fun extendedShort2(subject: ResolverRequiredScalarSubject): Short? = Short.MIN_VALUE

    fun extendedBigDecimal(subject: ResolverRequiredScalarSubject): BigDecimal = BigDecimal.ZERO

    fun extendedBigInteger(subject: ResolverRequiredScalarSubject): BigInteger = BigInteger.ONE

    fun extendedAsyncLong(subject: ResolverRequiredScalarSubject): CompletionStage<Long> =
        CompletableFuture.completedFuture(Long.MIN_VALUE)

    fun extendedAsyncShort(subject: ResolverRequiredScalarSubject): CompletionStage<Short> =
        CompletableFuture.completedFuture(Short.MIN_VALUE)

    fun extendedAsyncBigDecimal(subject: ResolverRequiredScalarSubject): CompletionStage<BigDecimal> =
        CompletableFuture.completedFuture(BigDecimal.ZERO)

    fun extendedAsyncBigInteger(subject: ResolverRequiredScalarSubject): CompletionStage<BigInteger> =
        CompletableFuture.completedFuture(BigInteger.ONE)

    fun standardScalarArguments(
        subject: ResolverRequiredScalarSubject,
        testString: String, testBoolean1: Boolean, testBoolean2: Boolean?, testInt1: Int,
        testInt2: Int?, testFloat1: Float, testFloat2: Float?, testID: String,
    ): String = if (standardValues(testString, testBoolean1, testBoolean2, testInt1, testInt2,
        testFloat1, testFloat2, testID)
    ) "valid" else "invalid"

    fun standardScalarInputs(
        subject: ResolverRequiredScalarSubject,
        input: ResolverRequiredStandardInput,
    ): String = if (standardValues(input.testString, input.testBoolean1, input.testBoolean2,
        input.testInt1, input.testInt2, input.testFloat1, input.testFloat2, input.testID)
    ) "valid" else "invalid"

    fun extendedScalarArguments(
        subject: ResolverRequiredScalarSubject,
        testLong1: Long, testLong2: Long, testShort1: Short, testShort2: Short,
        testBigDecimal: BigDecimal, testBigInteger: BigInteger?,
    ): String = if (extendedValues(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger)
    ) "valid" else "invalid"

    fun extendedScalarInputs(
        subject: ResolverRequiredScalarSubject,
        input: ResolverRequiredExtendedInput,
    ): String = if (extendedValues(input.testLong1, input.testLong2, input.testShort1, input.testShort2,
        input.testBigDecimal, input.testBigInteger)
    ) "valid" else "invalid"
}

@Singleton
@GraphQLTypeResolver(ResolverRequiredSubject::class)
@Requires(property = "tck.scenario", value = "type-resolver-required")
class RequiredSubjectResolver {
    fun avatar(subject: ResolverRequiredSubject): String {
        checkNotNull(subject).also { check(it.username == "test") }
        return "pig.png"
    }
}

@Singleton
@GraphQLTypeResolver(ResolverRequiredEnvironmentSubject::class)
@Requires(property = "tck.scenario", value = "type-resolver-required")
class RequiredEnvironmentResolver {
    fun paymentMethodList(
        subject: ResolverRequiredEnvironmentSubject,
        environment: DataFetchingEnvironment,
    ): List<ResolverPaymentMethod> {
        checkNotNull(subject)
        checkNotNull(environment)
        check(environment.field.name == "paymentMethodList")
        check((environment.parentType as GraphQLNamedType).name == "ResolverRequiredEnvironmentSubject")
        return listOf(ResolverPaymentMethod("123"), ResolverPaymentMethod("456"))
    }
}

@Singleton
@GraphQLTypeResolver(ResolverIntrospectedUser::class)
@Requires(property = "tck.scenario", value = "type-resolver-required")
class RequiredIntrospectedUserResolver {
    fun fullName(user: ResolverIntrospectedUser): String {
        checkNotNull(user).also { check(it.username == "test") }
        return "Test User"
    }
}

@Singleton
@GraphQLTypeResolver(ResolverIntrospectedUser::class)
@Requires(property = "tck.scenario", value = "type-resolver")
class IntrospectedUserResolver {
    fun fullName(user: ResolverIntrospectedUser): String = "${user.username.replaceFirstChar { it.uppercase() }} User"
}

private fun standardValues(
    testString: String?, testBoolean1: Boolean?, testBoolean2: Boolean?, testInt1: Int?, testInt2: Int?,
    testFloat1: Float?, testFloat2: Float?, testID: String?,
): Boolean = testString == "test" && testBoolean1 == true && testBoolean2 == false &&
    testInt1 == 123 && testInt2 == -123 && testFloat1 == 1.23f && testFloat2 == -1.23f && testID == "id"

private fun extendedValues(
    testLong1: Long?, testLong2: Long?, testShort1: Short?, testShort2: Short?,
    testBigDecimal: BigDecimal?, testBigInteger: BigInteger?,
): Boolean = testLong1 == 123L && testLong2 == -123L && testShort1 == 1.toShort() && testShort2 == (-1).toShort() &&
    testBigDecimal?.compareTo(BigDecimal("10.00")) == 0 && testBigInteger == BigInteger.TEN
