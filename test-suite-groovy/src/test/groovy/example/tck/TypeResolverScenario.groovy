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

interface ResolverSubject {
    String getUsername()
}

@GraphQLType(ResolverSubject)
class ResolverSubjectBean implements ResolverSubject {
    final String username

    ResolverSubjectBean(String username) {
        this.username = username
    }
}

@GraphQLType
class ResolverClassSubject {
    final String username = 'riley'
}

@GraphQLType
class ResolverRequiredScalarSubject {
}

@GraphQLType
class ResolverRequiredSubject {
    final String username

    ResolverRequiredSubject(String username) {
        this.username = username
    }
}

@GraphQLType
class ResolverRequiredEnvironmentSubject {
    final String username

    ResolverRequiredEnvironmentSubject(String username) {
        this.username = username
    }
}

@Introspected
class ResolverIntrospectedUser {
    String getUsername() {
        'test'
    }
}

@GraphQLType
class ResolverPaymentMethod {
    final String number

    ResolverPaymentMethod(String number) {
        this.number = number
    }
}

@GraphQLInput
class ResolverStandardInput {
    String testString
    boolean testBoolean1
    Boolean testBoolean2
    int testInt1
    Integer testInt2
    float testFloat1
    Float testFloat2
    String testID
}

@GraphQLInput
class ResolverRequiredStandardInput {
    String testString
    boolean testBoolean1
    Boolean testBoolean2
    int testInt1
    Integer testInt2
    float testFloat1
    Float testFloat2
    String testID
}

@GraphQLInput
class ResolverExtendedInput {
    long testLong1
    Long testLong2
    short testShort1
    Short testShort2
    BigDecimal testBigDecimal
    BigInteger testBigInteger
}

@GraphQLInput
class ResolverRequiredExtendedInput {
    long testLong1
    Long testLong2
    short testShort1
    Short testShort2
    BigDecimal testBigDecimal
    BigInteger testBigInteger
}

@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'type-resolver')
class TypeResolverQueries {
    ResolverSubject resolverSubject() {
        new ResolverSubjectBean('taylor')
    }

    ResolverClassSubject resolverClassSubject() {
        new ResolverClassSubject()
    }

    ResolverIntrospectedUser resolverIntrospectedUser() {
        new ResolverIntrospectedUser()
    }
}

@Singleton
@GraphQLTypeResolver(ResolverSubject)
@Requires(property = 'tck.scenario', value = 'type-resolver')
class SubjectResolver {
    String avatar(ResolverSubject subject) {
        "${subject.username}.png"
    }

    String sourceAndField(ResolverSubject subject, DataFetchingEnvironment environment) {
        "${subject.username}:${environment.parentType.name}:${environment.fieldDefinition.name}"
    }

    List<ResolverPaymentMethod> paymentMethodList(ResolverSubject subject, DataFetchingEnvironment environment) {
        assert environment.parentType.name == 'ResolverSubject'
        assert environment.field.name == 'paymentMethodList'
        [new ResolverPaymentMethod('123'), new ResolverPaymentMethod('456')]
    }
}

@Singleton
@GraphQLTypeResolver(ResolverClassSubject)
@Requires(property = 'tck.scenario', value = 'type-resolver')
class ClassSubjectResolver {
    String avatar(ResolverClassSubject subject) {
        "${subject.username}.png"
    }

    String testString(ResolverClassSubject subject) {
        'test'
    }

    boolean testBoolean1(ResolverClassSubject subject) {
        true
    }

    Boolean testBoolean2(ResolverClassSubject subject) {
        false
    }

    int testInt1(ResolverClassSubject subject) {
        Integer.MAX_VALUE
    }

    Integer testInt2(ResolverClassSubject subject) {
        Integer.MIN_VALUE
    }

    float testFloat1(ResolverClassSubject subject) {
        Float.MAX_VALUE
    }

    Float testFloat2(ResolverClassSubject subject) {
        Float.MIN_VALUE
    }

    String testID(ResolverClassSubject subject) {
        'id'
    }

    CompletionStage<String> asyncTestString(ResolverClassSubject subject) {
        CompletableFuture.completedFuture('test')
    }

    CompletionStage<Boolean> asyncTestBoolean(ResolverClassSubject subject) {
        CompletableFuture.completedFuture(false)
    }

    CompletionStage<Integer> asyncTestInt(ResolverClassSubject subject) {
        CompletableFuture.completedFuture(Integer.MIN_VALUE)
    }

    CompletionStage<Float> asyncTestFloat(ResolverClassSubject subject) {
        CompletableFuture.completedFuture(Float.MIN_VALUE)
    }

    CompletionStage<String> asyncTestID(ResolverClassSubject subject) {
        CompletableFuture.completedFuture('id')
    }

    long extendedLong1(ResolverClassSubject subject) {
        Long.MAX_VALUE
    }

    Long extendedLong2(ResolverClassSubject subject) {
        Long.MIN_VALUE
    }

    short extendedShort1(ResolverClassSubject subject) {
        Short.MAX_VALUE
    }

    Short extendedShort2(ResolverClassSubject subject) {
        Short.MIN_VALUE
    }

    BigDecimal extendedBigDecimal(ResolverClassSubject subject) {
        BigDecimal.ZERO
    }

    BigInteger extendedBigInteger(ResolverClassSubject subject) {
        BigInteger.ONE
    }

    CompletionStage<Long> extendedAsyncLong(ResolverClassSubject subject) {
        CompletableFuture.completedFuture(Long.MIN_VALUE)
    }

    CompletionStage<Short> extendedAsyncShort(ResolverClassSubject subject) {
        CompletableFuture.completedFuture(Short.MIN_VALUE)
    }

    CompletionStage<BigDecimal> extendedAsyncBigDecimal(ResolverClassSubject subject) {
        CompletableFuture.completedFuture(BigDecimal.ZERO)
    }

    CompletionStage<BigInteger> extendedAsyncBigInteger(ResolverClassSubject subject) {
        CompletableFuture.completedFuture(BigInteger.ONE)
    }

    String standardScalarArguments(
            ResolverClassSubject subject,
            String testString, boolean testBoolean1, Boolean testBoolean2, int testInt1, Integer testInt2,
            float testFloat1, Float testFloat2, String testID,
            String requiredTestString, boolean requiredTestBoolean1, Boolean requiredTestBoolean2,
            int requiredTestInt1, Integer requiredTestInt2, float requiredTestFloat1,
            Float requiredTestFloat2, String requiredTestID) {
        standardValues(testString, testBoolean1, testBoolean2, testInt1, testInt2, testFloat1, testFloat2, testID) &&
                standardValues(requiredTestString, requiredTestBoolean1, requiredTestBoolean2,
                        requiredTestInt1, requiredTestInt2, requiredTestFloat1, requiredTestFloat2, requiredTestID) ?
                'valid' : 'invalid'
    }

    String standardScalarInputs(ResolverClassSubject subject, ResolverStandardInput input,
                                ResolverRequiredStandardInput requiredInput) {
        standardValues(input.testString, input.testBoolean1, input.testBoolean2, input.testInt1, input.testInt2,
                input.testFloat1, input.testFloat2, input.testID) &&
                standardValues(requiredInput.testString, requiredInput.testBoolean1, requiredInput.testBoolean2,
                        requiredInput.testInt1, requiredInput.testInt2, requiredInput.testFloat1,
                        requiredInput.testFloat2, requiredInput.testID) ? 'valid' : 'invalid'
    }

    String extendedScalarArguments(
            ResolverClassSubject subject,
            long testLong1, Long testLong2, short testShort1, Short testShort2,
            BigDecimal testBigDecimal, BigInteger testBigInteger,
            long requiredTestLong1, Long requiredTestLong2, short requiredTestShort1, Short requiredTestShort2,
            BigDecimal requiredTestBigDecimal, BigInteger requiredTestBigInteger) {
        extendedValues(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger) &&
                extendedValues(requiredTestLong1, requiredTestLong2, requiredTestShort1,
                        requiredTestShort2, requiredTestBigDecimal, requiredTestBigInteger) ? 'valid' : 'invalid'
    }

    String extendedScalarInputs(ResolverClassSubject subject, ResolverExtendedInput input,
                                ResolverRequiredExtendedInput requiredInput) {
        extendedValues(input.testLong1, input.testLong2, input.testShort1, input.testShort2,
                input.testBigDecimal, input.testBigInteger) &&
                extendedValues(requiredInput.testLong1, requiredInput.testLong2,
                        requiredInput.testShort1, requiredInput.testShort2,
                        requiredInput.testBigDecimal, requiredInput.testBigInteger) ? 'valid' : 'invalid'
    }

    private static boolean standardValues(String testString, boolean testBoolean1, Boolean testBoolean2,
                                          int testInt1, Integer testInt2, float testFloat1, Float testFloat2,
                                          String testID) {
        testString == 'test' && testBoolean1 && Boolean.FALSE.equals(testBoolean2) &&
                testInt1 == 123 && Integer.valueOf(-123).equals(testInt2) &&
                Float.compare(testFloat1, 1.23f) == 0 && Float.compare(testFloat2, -1.23f) == 0 && testID == 'id'
    }

    private static boolean extendedValues(long testLong1, Long testLong2, short testShort1, Short testShort2,
                                          BigDecimal testBigDecimal, BigInteger testBigInteger) {
        testLong1 == 123L && Long.valueOf(-123L).equals(testLong2) && testShort1 == 1 &&
                Short.valueOf((short) -1).equals(testShort2) && testBigDecimal != null &&
                testBigDecimal.compareTo(new BigDecimal('10.00')) == 0 && BigInteger.TEN.equals(testBigInteger)
    }
}

@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'type-resolver-required')
class RequiredScalarQueries {
    ResolverRequiredScalarSubject resolverRequiredScalarSubject() {
        new ResolverRequiredScalarSubject()
    }

    ResolverRequiredSubject resolverRequiredSubject() {
        new ResolverRequiredSubject('test')
    }

    ResolverRequiredEnvironmentSubject resolverRequiredEnvironmentSubject() {
        new ResolverRequiredEnvironmentSubject('test')
    }

    ResolverIntrospectedUser resolverIntrospectedUser() {
        new ResolverIntrospectedUser()
    }
}

@Singleton
@GraphQLTypeResolver(ResolverRequiredScalarSubject)
@Requires(property = 'tck.scenario', value = 'type-resolver-required')
class RequiredScalarResolver {
    String testString(ResolverRequiredScalarSubject subject) {
        'test'
    }

    boolean testBoolean1(ResolverRequiredScalarSubject subject) {
        true
    }

    Boolean testBoolean2(ResolverRequiredScalarSubject subject) {
        false
    }

    int testInt1(ResolverRequiredScalarSubject subject) {
        Integer.MAX_VALUE
    }

    Integer testInt2(ResolverRequiredScalarSubject subject) {
        Integer.MIN_VALUE
    }

    float testFloat1(ResolverRequiredScalarSubject subject) {
        Float.MAX_VALUE
    }

    Float testFloat2(ResolverRequiredScalarSubject subject) {
        Float.MIN_VALUE
    }

    String testID(ResolverRequiredScalarSubject subject) {
        'id'
    }

    CompletionStage<String> asyncTestString(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture('test')
    }

    CompletionStage<Boolean> asyncTestBoolean(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture(false)
    }

    CompletionStage<Integer> asyncTestInt(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture(Integer.MIN_VALUE)
    }

    CompletionStage<Float> asyncTestFloat(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture(Float.MIN_VALUE)
    }

    CompletionStage<String> asyncTestID(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture('id')
    }

    long extendedLong1(ResolverRequiredScalarSubject subject) {
        Long.MAX_VALUE
    }

    Long extendedLong2(ResolverRequiredScalarSubject subject) {
        Long.MIN_VALUE
    }

    short extendedShort1(ResolverRequiredScalarSubject subject) {
        Short.MAX_VALUE
    }

    Short extendedShort2(ResolverRequiredScalarSubject subject) {
        Short.MIN_VALUE
    }

    BigDecimal extendedBigDecimal(ResolverRequiredScalarSubject subject) {
        BigDecimal.ZERO
    }

    BigInteger extendedBigInteger(ResolverRequiredScalarSubject subject) {
        BigInteger.ONE
    }

    CompletionStage<Long> extendedAsyncLong(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture(Long.MIN_VALUE)
    }

    CompletionStage<Short> extendedAsyncShort(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture(Short.MIN_VALUE)
    }

    CompletionStage<BigDecimal> extendedAsyncBigDecimal(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture(BigDecimal.ZERO)
    }

    CompletionStage<BigInteger> extendedAsyncBigInteger(ResolverRequiredScalarSubject subject) {
        CompletableFuture.completedFuture(BigInteger.ONE)
    }

    String standardScalarArguments(
            ResolverRequiredScalarSubject subject,
            String testString, boolean testBoolean1, Boolean testBoolean2, int testInt1, Integer testInt2,
            float testFloat1, Float testFloat2, String testID) {
        validStandardValues(testString, testBoolean1, testBoolean2, testInt1, testInt2,
                testFloat1, testFloat2, testID) ? 'valid' : 'invalid'
    }

    String standardScalarInputs(ResolverRequiredScalarSubject subject, ResolverRequiredStandardInput input) {
        validStandardValues(input.testString, input.testBoolean1, input.testBoolean2, input.testInt1,
                input.testInt2, input.testFloat1, input.testFloat2, input.testID) ? 'valid' : 'invalid'
    }

    String extendedScalarArguments(
            ResolverRequiredScalarSubject subject,
            long testLong1, Long testLong2, short testShort1, Short testShort2,
            BigDecimal testBigDecimal, BigInteger testBigInteger) {
        validExtendedValues(testLong1, testLong2, testShort1, testShort2,
                testBigDecimal, testBigInteger) ? 'valid' : 'invalid'
    }

    String extendedScalarInputs(ResolverRequiredScalarSubject subject, ResolverRequiredExtendedInput input) {
        validExtendedValues(input.testLong1, input.testLong2, input.testShort1, input.testShort2,
                input.testBigDecimal, input.testBigInteger) ? 'valid' : 'invalid'
    }

    private static boolean validStandardValues(String testString, boolean testBoolean1, Boolean testBoolean2,
                                               int testInt1, Integer testInt2, float testFloat1,
                                               Float testFloat2, String testID) {
        testString == 'test' && testBoolean1 && Boolean.FALSE.equals(testBoolean2) &&
                testInt1 == 123 && Integer.valueOf(-123).equals(testInt2) &&
                Float.compare(testFloat1, 1.23f) == 0 && Float.compare(testFloat2, -1.23f) == 0 && testID == 'id'
    }

    private static boolean validExtendedValues(long testLong1, Long testLong2, short testShort1, Short testShort2,
                                               BigDecimal testBigDecimal, BigInteger testBigInteger) {
        testLong1 == 123L && Long.valueOf(-123L).equals(testLong2) && testShort1 == 1 &&
                Short.valueOf((short) -1).equals(testShort2) && testBigDecimal != null &&
                testBigDecimal.compareTo(new BigDecimal('10.00')) == 0 && BigInteger.TEN.equals(testBigInteger)
    }
}

@Singleton
@GraphQLTypeResolver(ResolverRequiredSubject)
@Requires(property = 'tck.scenario', value = 'type-resolver-required')
class RequiredSubjectResolver {
    String avatar(ResolverRequiredSubject subject) {
        assert subject != null
        assert subject.username == 'test'
        'pig.png'
    }
}

@Singleton
@GraphQLTypeResolver(ResolverRequiredEnvironmentSubject)
@Requires(property = 'tck.scenario', value = 'type-resolver-required')
class RequiredEnvironmentResolver {
    List<ResolverPaymentMethod> paymentMethodList(
            ResolverRequiredEnvironmentSubject subject, DataFetchingEnvironment environment) {
        assert subject != null
        assert environment != null
        assert environment.field.name == 'paymentMethodList'
        assert ((GraphQLNamedType) environment.parentType).name == 'ResolverRequiredEnvironmentSubject'
        [new ResolverPaymentMethod('123'), new ResolverPaymentMethod('456')]
    }
}

@Singleton
@GraphQLTypeResolver(ResolverIntrospectedUser)
@Requires(property = 'tck.scenario', value = 'type-resolver-required')
class RequiredIntrospectedUserResolver {
    String fullName(ResolverIntrospectedUser user) {
        assert user != null
        assert user.username == 'test'
        'Test User'
    }
}

@Singleton
@GraphQLTypeResolver(ResolverIntrospectedUser)
@Requires(property = 'tck.scenario', value = 'type-resolver')
class IntrospectedUserResolver {
    String fullName(ResolverIntrospectedUser user) {
        "${user.username.capitalize()} User"
    }
}
