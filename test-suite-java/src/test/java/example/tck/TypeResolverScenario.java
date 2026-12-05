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

import graphql.schema.DataFetchingEnvironment;
import graphql.schema.GraphQLNamedType;
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLInput;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;
import jakarta.inject.Singleton;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/** The fixtures of the TCK scenario {@code type-resolver}. */
public final class TypeResolverScenario {

    private TypeResolverScenario() {
    }

    public interface ResolverSubject {
        String getUsername();
    }

    @GraphQLType(ResolverSubject.class)
    public static final class ResolverSubjectBean implements ResolverSubject {
        private final String username;

        public ResolverSubjectBean(String username) {
            this.username = username;
        }

        @Override
        public String getUsername() {
            return username;
        }
    }

    @GraphQLType
    public static final class ResolverClassSubject {
        private final String username = "riley";

        public String getUsername() {
            return username;
        }
    }

    @GraphQLType
    public static final class ResolverRequiredScalarSubject {
    }

    @GraphQLType
    public static final class ResolverRequiredSubject {
        private final String username;

        public ResolverRequiredSubject(String username) {
            this.username = username;
        }

        public String getUsername() {
            return username;
        }
    }

    @GraphQLType
    public static final class ResolverRequiredEnvironmentSubject {
        private final String username;

        public ResolverRequiredEnvironmentSubject(String username) {
            this.username = username;
        }

        public String getUsername() {
            return username;
        }
    }

    @Introspected
    public static final class ResolverIntrospectedUser {
        public String getUsername() {
            return "test";
        }
    }

    @GraphQLType
    public static final class ResolverPaymentMethod {
        private final String number;

        public ResolverPaymentMethod(String number) {
            this.number = number;
        }

        public String getNumber() {
            return number;
        }
    }

    @GraphQLInput
    public record ResolverStandardInput(String testString, boolean testBoolean1, Boolean testBoolean2,
            int testInt1, Integer testInt2, float testFloat1, Float testFloat2, String testID) {
    }

    @GraphQLInput
    public record ResolverRequiredStandardInput(String testString, boolean testBoolean1, Boolean testBoolean2,
            int testInt1, Integer testInt2, float testFloat1, Float testFloat2, String testID) {
    }

    @GraphQLInput
    public record ResolverExtendedInput(long testLong1, Long testLong2, short testShort1, Short testShort2,
            BigDecimal testBigDecimal, BigInteger testBigInteger) {
    }

    @GraphQLInput
    public record ResolverRequiredExtendedInput(long testLong1, Long testLong2, short testShort1, Short testShort2,
            BigDecimal testBigDecimal, BigInteger testBigInteger) {
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class Queries {
        public ResolverSubject resolverSubject() {
            return new ResolverSubjectBean("taylor");
        }

        public ResolverClassSubject resolverClassSubject() {
            return new ResolverClassSubject();
        }

        public ResolverIntrospectedUser resolverIntrospectedUser() {
            return new ResolverIntrospectedUser();
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverSubject.class)
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class SubjectResolver {
        public String avatar(ResolverSubject subject) {
            return subject.getUsername() + ".png";
        }

        public String sourceAndField(ResolverSubject subject, DataFetchingEnvironment environment) {
            return subject.getUsername() + ":" + ((GraphQLNamedType) environment.getParentType()).getName()
                    + ":" + environment.getFieldDefinition().getName();
        }

        public java.util.List<ResolverPaymentMethod> paymentMethodList(ResolverSubject subject, DataFetchingEnvironment environment) {
            if (!((GraphQLNamedType) environment.getParentType()).getName().equals("ResolverSubject")) {
                throw new IllegalStateException("Unexpected parent type");
            }
            if (!environment.getField().getName().equals("paymentMethodList")) {
                throw new IllegalStateException("Unexpected field");
            }
            return java.util.List.of(new ResolverPaymentMethod("123"), new ResolverPaymentMethod("456"));
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverClassSubject.class)
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class ClassSubjectResolver {
        public String avatar(ResolverClassSubject subject) {
            return subject.getUsername() + ".png";
        }

        public String testString(ResolverClassSubject subject) {
            return "test";
        }

        public boolean testBoolean1(ResolverClassSubject subject) {
            return true;
        }

        public Boolean testBoolean2(ResolverClassSubject subject) {
            return false;
        }

        public int testInt1(ResolverClassSubject subject) {
            return Integer.MAX_VALUE;
        }

        public Integer testInt2(ResolverClassSubject subject) {
            return Integer.MIN_VALUE;
        }

        public float testFloat1(ResolverClassSubject subject) {
            return Float.MAX_VALUE;
        }

        public Float testFloat2(ResolverClassSubject subject) {
            return Float.MIN_VALUE;
        }

        public String testID(ResolverClassSubject subject) {
            return "id";
        }

        public CompletionStage<String> asyncTestString(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture("test");
        }

        public CompletionStage<Boolean> asyncTestBoolean(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture(false);
        }

        public CompletionStage<Integer> asyncTestInt(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture(Integer.MIN_VALUE);
        }

        public CompletionStage<Float> asyncTestFloat(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture(Float.MIN_VALUE);
        }

        public CompletionStage<String> asyncTestID(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture("id");
        }

        public long extendedLong1(ResolverClassSubject subject) {
            return Long.MAX_VALUE;
        }

        public Long extendedLong2(ResolverClassSubject subject) {
            return Long.MIN_VALUE;
        }

        public short extendedShort1(ResolverClassSubject subject) {
            return Short.MAX_VALUE;
        }

        public Short extendedShort2(ResolverClassSubject subject) {
            return Short.MIN_VALUE;
        }

        public BigDecimal extendedBigDecimal(ResolverClassSubject subject) {
            return BigDecimal.ZERO;
        }

        public BigInteger extendedBigInteger(ResolverClassSubject subject) {
            return BigInteger.ONE;
        }

        public CompletionStage<Long> extendedAsyncLong(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture(Long.MIN_VALUE);
        }

        public CompletionStage<Short> extendedAsyncShort(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture(Short.MIN_VALUE);
        }

        public CompletionStage<BigDecimal> extendedAsyncBigDecimal(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture(BigDecimal.ZERO);
        }

        public CompletionStage<BigInteger> extendedAsyncBigInteger(ResolverClassSubject subject) {
            return CompletableFuture.completedFuture(BigInteger.ONE);
        }

        public String standardScalarArguments(ResolverClassSubject subject,
                String testString, boolean testBoolean1, Boolean testBoolean2, int testInt1, Integer testInt2,
                float testFloat1, Float testFloat2, String testID,
                String requiredTestString, boolean requiredTestBoolean1, Boolean requiredTestBoolean2,
                int requiredTestInt1, Integer requiredTestInt2, float requiredTestFloat1,
                Float requiredTestFloat2, String requiredTestID) {
            return standardValues(testString, testBoolean1, testBoolean2, testInt1, testInt2, testFloat1, testFloat2, testID)
                    && standardValues(requiredTestString, requiredTestBoolean1, requiredTestBoolean2, requiredTestInt1,
                            requiredTestInt2, requiredTestFloat1, requiredTestFloat2, requiredTestID)
                    ? "valid" : "invalid";
        }

        public String standardScalarInputs(ResolverClassSubject subject, ResolverStandardInput input,
                ResolverRequiredStandardInput requiredInput) {
            return standardValues(input.testString(), input.testBoolean1(), input.testBoolean2(), input.testInt1(),
                    input.testInt2(), input.testFloat1(), input.testFloat2(), input.testID())
                    && standardValues(requiredInput.testString(), requiredInput.testBoolean1(), requiredInput.testBoolean2(),
                            requiredInput.testInt1(), requiredInput.testInt2(), requiredInput.testFloat1(),
                            requiredInput.testFloat2(), requiredInput.testID())
                    ? "valid" : "invalid";
        }

        public String extendedScalarArguments(ResolverClassSubject subject,
                long testLong1, Long testLong2, short testShort1, Short testShort2,
                BigDecimal testBigDecimal, BigInteger testBigInteger,
                long requiredTestLong1, Long requiredTestLong2, short requiredTestShort1, Short requiredTestShort2,
                BigDecimal requiredTestBigDecimal, BigInteger requiredTestBigInteger) {
            return extendedValues(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger)
                    && extendedValues(requiredTestLong1, requiredTestLong2, requiredTestShort1,
                            requiredTestShort2, requiredTestBigDecimal, requiredTestBigInteger)
                    ? "valid" : "invalid";
        }

        public String extendedScalarInputs(ResolverClassSubject subject, ResolverExtendedInput input,
                ResolverRequiredExtendedInput requiredInput) {
            return extendedValues(input.testLong1(), input.testLong2(), input.testShort1(), input.testShort2(),
                    input.testBigDecimal(), input.testBigInteger())
                    && extendedValues(requiredInput.testLong1(), requiredInput.testLong2(), requiredInput.testShort1(),
                            requiredInput.testShort2(), requiredInput.testBigDecimal(), requiredInput.testBigInteger())
                    ? "valid" : "invalid";
        }

        private static boolean standardValues(String testString, boolean testBoolean1, Boolean testBoolean2,
                int testInt1, Integer testInt2, float testFloat1, Float testFloat2, String testID) {
            return "test".equals(testString) && testBoolean1 && Boolean.FALSE.equals(testBoolean2)
                    && testInt1 == 123 && Integer.valueOf(-123).equals(testInt2)
                    && Float.compare(testFloat1, 1.23f) == 0 && Float.compare(testFloat2, -1.23f) == 0
                    && "id".equals(testID);
        }

        private static boolean extendedValues(long testLong1, Long testLong2, short testShort1, Short testShort2,
                BigDecimal testBigDecimal, BigInteger testBigInteger) {
            return testLong1 == 123L && Long.valueOf(-123L).equals(testLong2)
                    && testShort1 == 1 && Short.valueOf((short) -1).equals(testShort2)
                    && testBigDecimal != null && testBigDecimal.compareTo(new BigDecimal("10.00")) == 0
                    && BigInteger.TEN.equals(testBigInteger);
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverIntrospectedUser.class)
    @Requires(property = "tck.scenario", value = "type-resolver")
    public static final class IntrospectedUserResolver {
        public String fullName(ResolverIntrospectedUser user) {
            return user.getUsername().substring(0, 1).toUpperCase() + user.getUsername().substring(1) + " User";
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "type-resolver-required")
    public static final class RequiredScalarQueries {
        public ResolverRequiredScalarSubject resolverRequiredScalarSubject() {
            return new ResolverRequiredScalarSubject();
        }

        public ResolverRequiredSubject resolverRequiredSubject() {
            return new ResolverRequiredSubject("test");
        }

        public ResolverRequiredEnvironmentSubject resolverRequiredEnvironmentSubject() {
            return new ResolverRequiredEnvironmentSubject("test");
        }

        public ResolverIntrospectedUser resolverIntrospectedUser() {
            return new ResolverIntrospectedUser();
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverRequiredScalarSubject.class)
    @Requires(property = "tck.scenario", value = "type-resolver-required")
    public static final class RequiredScalarResolver {
        public String testString(ResolverRequiredScalarSubject subject) {
            return "test";
        }

        public boolean testBoolean1(ResolverRequiredScalarSubject subject) {
            return true;
        }

        public Boolean testBoolean2(ResolverRequiredScalarSubject subject) {
            return false;
        }

        public int testInt1(ResolverRequiredScalarSubject subject) {
            return Integer.MAX_VALUE;
        }

        public Integer testInt2(ResolverRequiredScalarSubject subject) {
            return Integer.MIN_VALUE;
        }

        public float testFloat1(ResolverRequiredScalarSubject subject) {
            return Float.MAX_VALUE;
        }

        public Float testFloat2(ResolverRequiredScalarSubject subject) {
            return Float.MIN_VALUE;
        }

        public String testID(ResolverRequiredScalarSubject subject) {
            return "id";
        }

        public CompletionStage<String> asyncTestString(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture("test");
        }

        public CompletionStage<Boolean> asyncTestBoolean(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture(false);
        }

        public CompletionStage<Integer> asyncTestInt(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture(Integer.MIN_VALUE);
        }

        public CompletionStage<Float> asyncTestFloat(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture(Float.MIN_VALUE);
        }

        public CompletionStage<String> asyncTestID(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture("id");
        }

        public long extendedLong1(ResolverRequiredScalarSubject subject) {
            return Long.MAX_VALUE;
        }

        public Long extendedLong2(ResolverRequiredScalarSubject subject) {
            return Long.MIN_VALUE;
        }

        public short extendedShort1(ResolverRequiredScalarSubject subject) {
            return Short.MAX_VALUE;
        }

        public Short extendedShort2(ResolverRequiredScalarSubject subject) {
            return Short.MIN_VALUE;
        }

        public BigDecimal extendedBigDecimal(ResolverRequiredScalarSubject subject) {
            return BigDecimal.ZERO;
        }

        public BigInteger extendedBigInteger(ResolverRequiredScalarSubject subject) {
            return BigInteger.ONE;
        }

        public CompletionStage<Long> extendedAsyncLong(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture(Long.MIN_VALUE);
        }

        public CompletionStage<Short> extendedAsyncShort(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture(Short.MIN_VALUE);
        }

        public CompletionStage<BigDecimal> extendedAsyncBigDecimal(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture(BigDecimal.ZERO);
        }

        public CompletionStage<BigInteger> extendedAsyncBigInteger(ResolverRequiredScalarSubject subject) {
            return CompletableFuture.completedFuture(BigInteger.ONE);
        }

        public String standardScalarArguments(ResolverRequiredScalarSubject subject,
                String testString, boolean testBoolean1, Boolean testBoolean2, int testInt1,
                Integer testInt2, float testFloat1, Float testFloat2, String testID) {
            return ClassSubjectResolver.standardValues(testString, testBoolean1, testBoolean2, testInt1,
                    testInt2, testFloat1, testFloat2, testID) ? "valid" : "invalid";
        }

        public String standardScalarInputs(ResolverRequiredScalarSubject subject,
                ResolverRequiredStandardInput input) {
            return ClassSubjectResolver.standardValues(input.testString(), input.testBoolean1(),
                    input.testBoolean2(), input.testInt1(), input.testInt2(), input.testFloat1(),
                    input.testFloat2(), input.testID()) ? "valid" : "invalid";
        }

        public String extendedScalarArguments(ResolverRequiredScalarSubject subject,
                long testLong1, Long testLong2, short testShort1, Short testShort2,
                BigDecimal testBigDecimal, BigInteger testBigInteger) {
            return ClassSubjectResolver.extendedValues(testLong1, testLong2, testShort1,
                    testShort2, testBigDecimal, testBigInteger) ? "valid" : "invalid";
        }

        public String extendedScalarInputs(ResolverRequiredScalarSubject subject,
                ResolverRequiredExtendedInput input) {
            return ClassSubjectResolver.extendedValues(input.testLong1(), input.testLong2(),
                    input.testShort1(), input.testShort2(), input.testBigDecimal(),
                    input.testBigInteger()) ? "valid" : "invalid";
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverRequiredSubject.class)
    @Requires(property = "tck.scenario", value = "type-resolver-required")
    public static final class RequiredSubjectResolver {
        public String avatar(ResolverRequiredSubject subject) {
            if (subject == null || !"test".equals(subject.getUsername())) {
                throw new IllegalStateException("Unexpected source object");
            }
            return "pig.png";
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverRequiredEnvironmentSubject.class)
    @Requires(property = "tck.scenario", value = "type-resolver-required")
    public static final class RequiredEnvironmentResolver {
        public java.util.List<ResolverPaymentMethod> paymentMethodList(
                ResolverRequiredEnvironmentSubject subject, DataFetchingEnvironment environment) {
            if (environment == null || !environment.getField().getName().equals("paymentMethodList")
                    || !((GraphQLNamedType) environment.getParentType()).getName()
                            .equals("ResolverRequiredEnvironmentSubject")) {
                throw new IllegalStateException("Unexpected data fetching environment");
            }
            return java.util.List.of(new ResolverPaymentMethod("123"), new ResolverPaymentMethod("456"));
        }
    }

    @Singleton
    @GraphQLTypeResolver(ResolverIntrospectedUser.class)
    @Requires(property = "tck.scenario", value = "type-resolver-required")
    public static final class RequiredIntrospectedUserResolver {
        public String fullName(ResolverIntrospectedUser user) {
            if (user == null || !"test".equals(user.getUsername())) {
                throw new IllegalStateException("Unexpected introspected source object");
            }
            return "Test User";
        }
    }
}
