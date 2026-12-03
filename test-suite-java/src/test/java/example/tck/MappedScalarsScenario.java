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

import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.annotation.GraphQLField;
import io.micronaut.graphql.tools.annotation.GraphQLInput;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLType;
import jakarta.inject.Singleton;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/** The fixtures of the TCK scenario {@code mapped-scalars}. */
public final class MappedScalarsScenario {

    private MappedScalarsScenario() {
    }

    @GraphQLType
    public static class AsyncScalarValues {
        public CompletionStage<String> getText() { return CompletableFuture.completedFuture("test"); }
        public CompletionStage<Boolean> getFlag() { return CompletableFuture.completedFuture(Boolean.FALSE); }
        public CompletionStage<Integer> getInt() { return CompletableFuture.completedFuture(Integer.MIN_VALUE); }
        public CompletionStage<Float> getFloat() { return CompletableFuture.completedFuture(Float.MIN_VALUE); }
        public CompletionStage<String> getId() { return CompletableFuture.completedFuture("id"); }
        public CompletionStage<Long> getLong() { return CompletableFuture.completedFuture(Long.MIN_VALUE); }
        public CompletionStage<Short> getShort() { return CompletableFuture.completedFuture(Short.MIN_VALUE); }
        public CompletionStage<BigDecimal> getDecimal() { return CompletableFuture.completedFuture(BigDecimal.ZERO); }
        public CompletionStage<BigInteger> getInteger() { return CompletableFuture.completedFuture(BigInteger.ONE); }
    }

    @GraphQLType(name = "NullableAsyncScalarValues")
    public static class NullableAsyncScalarValues {
        public CompletionStage<String> getText() { return CompletableFuture.completedFuture("test"); }
        public CompletionStage<Boolean> getFlag() { return CompletableFuture.completedFuture(Boolean.FALSE); }
        public CompletionStage<Integer> getInt() { return CompletableFuture.completedFuture(Integer.MIN_VALUE); }
        public CompletionStage<Float> getFloat() { return CompletableFuture.completedFuture(Float.MIN_VALUE); }
        public CompletionStage<String> getId() { return CompletableFuture.completedFuture("id"); }
        public CompletionStage<Long> getLong() { return CompletableFuture.completedFuture(Long.MIN_VALUE); }
        public CompletionStage<Short> getShort() { return CompletableFuture.completedFuture(Short.MIN_VALUE); }
        public CompletionStage<BigDecimal> getDecimal() { return CompletableFuture.completedFuture(BigDecimal.ZERO); }
        public CompletionStage<BigInteger> getInteger() { return CompletableFuture.completedFuture(BigInteger.ONE); }
    }

    @GraphQLType
    public static class DirectScalarValues {
        public String getText() { return "test"; }
        public boolean getFlag() { return true; }
        public Boolean getBoxedFlag() { return false; }
        public int getNumber() { return Integer.MAX_VALUE; }
        public Integer getBoxedNumber() { return Integer.MIN_VALUE; }
        public float getRatio() { return Float.MAX_VALUE; }
        public Float getBoxedRatio() { return Float.MIN_VALUE; }
        public String getId() { return "id"; }
        public long getLongValue() { return Long.MAX_VALUE; }
        public Long getBoxedLong() { return Long.MIN_VALUE; }
        public short getShortValue() { return Short.MAX_VALUE; }
        public Short getBoxedShort() { return Short.MIN_VALUE; }
        public BigDecimal getDecimal() { return BigDecimal.ZERO; }
        public BigInteger getInteger() { return BigInteger.ONE; }

        @GraphQLField
        public String requiredText(String text) { return text; }

        @GraphQLField
        public String standardArguments(@Nullable String optionalText,
                                        boolean flag, Boolean boxedFlag, @Nullable Boolean optionalFlag,
                                        int number, Integer boxedNumber, @Nullable Integer optionalNumber,
                                        float ratio, Float boxedRatio, @Nullable Float optionalRatio,
                                        @Nullable String id, String requiredId) {
            return optionalText + "|" + flag + "|" + boxedFlag + "|" + optionalFlag + "|"
                    + number + "|" + boxedNumber + "|" + optionalNumber + "|" + ratio + "|" + boxedRatio
                    + "|" + optionalRatio + "|" + id + "|" + requiredId;
        }

        @GraphQLField
        public String extendedArguments(long longValue, Long boxedLong, @Nullable Long optionalLong,
                                        short shortValue, Short boxedShort, @Nullable Short optionalShort,
                                        BigDecimal decimal, @Nullable BigDecimal optionalDecimal,
                                        @Nullable BigInteger integer, BigInteger requiredInteger) {
            return longValue + "|" + boxedLong + "|" + optionalLong + "|" + shortValue + "|" + boxedShort
                    + "|" + optionalShort + "|" + decimal.toPlainString() + "|"
                    + (optionalDecimal == null ? null : optionalDecimal.toPlainString())
                    + "|" + integer + "|" + requiredInteger;
        }

        @GraphQLField
        public String standardInput(MappedStandardScalarInput input) {
            return input.getText() + "|" + standardArguments(input.getOptionalText(),
                    input.getFlag(), input.getBoxedFlag(), input.getOptionalFlag(),
                    input.getNumber(), input.getBoxedNumber(), input.getOptionalNumber(),
                    input.getRatio(), input.getBoxedRatio(), input.getOptionalRatio(), input.getId(), input.getRequiredId());
        }

        @GraphQLField
        public String extendedInput(ExtendedScalarInput input) {
            return extendedArguments(input.getLongValue(), input.getBoxedLong(), input.getOptionalLong(),
                    input.getShortValue(), input.getBoxedShort(), input.getOptionalShort(),
                    input.getDecimal(), input.getOptionalDecimal(), input.getInteger(), input.getRequiredInteger());
        }
    }

    @GraphQLType
    public static class NullableDirectScalarValues {
        public String getText() { return "test"; }
        public boolean getFlag() { return true; }
        public Boolean getBoxedFlag() { return false; }
        public int getNumber() { return Integer.MAX_VALUE; }
        public Integer getBoxedNumber() { return Integer.MIN_VALUE; }
        public float getRatio() { return Float.MAX_VALUE; }
        public Float getBoxedRatio() { return Float.MIN_VALUE; }
        public String getId() { return "id"; }
        public long getLongValue() { return Long.MAX_VALUE; }
        public Long getBoxedLong() { return Long.MIN_VALUE; }
        public short getShortValue() { return Short.MAX_VALUE; }
        public Short getBoxedShort() { return Short.MIN_VALUE; }
        public BigDecimal getDecimal() { return BigDecimal.ZERO; }
        public BigInteger getInteger() { return BigInteger.ONE; }
    }

    @GraphQLInput
    public static class MappedStandardScalarInput {
        private String text;
        private String optionalText;
        private boolean flag;
        private Boolean boxedFlag;
        private Boolean optionalFlag;
        private int number;
        private Integer boxedNumber;
        private Integer optionalNumber;
        private float ratio;
        private Float boxedRatio;
        private Float optionalRatio;
        private String id;
        private String requiredId;

        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public String getOptionalText() { return optionalText; }
        public void setOptionalText(String optionalText) { this.optionalText = optionalText; }
        public boolean getFlag() { return flag; }
        public void setFlag(boolean flag) { this.flag = flag; }
        public Boolean getBoxedFlag() { return boxedFlag; }
        public void setBoxedFlag(Boolean boxedFlag) { this.boxedFlag = boxedFlag; }
        public Boolean getOptionalFlag() { return optionalFlag; }
        public void setOptionalFlag(Boolean optionalFlag) { this.optionalFlag = optionalFlag; }
        public int getNumber() { return number; }
        public void setNumber(int number) { this.number = number; }
        public Integer getBoxedNumber() { return boxedNumber; }
        public void setBoxedNumber(Integer boxedNumber) { this.boxedNumber = boxedNumber; }
        public Integer getOptionalNumber() { return optionalNumber; }
        public void setOptionalNumber(Integer optionalNumber) { this.optionalNumber = optionalNumber; }
        public float getRatio() { return ratio; }
        public void setRatio(float ratio) { this.ratio = ratio; }
        public Float getBoxedRatio() { return boxedRatio; }
        public void setBoxedRatio(Float boxedRatio) { this.boxedRatio = boxedRatio; }
        public Float getOptionalRatio() { return optionalRatio; }
        public void setOptionalRatio(Float optionalRatio) { this.optionalRatio = optionalRatio; }
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getRequiredId() { return requiredId; }
        public void setRequiredId(String requiredId) { this.requiredId = requiredId; }
    }

    @GraphQLInput
    public static class ExtendedScalarInput {
        private long longValue;
        private Long boxedLong;
        private Long optionalLong;
        private short shortValue;
        private Short boxedShort;
        private Short optionalShort;
        private BigDecimal decimal;
        private BigDecimal optionalDecimal;
        private BigInteger integer;
        private BigInteger requiredInteger;

        public long getLongValue() { return longValue; }
        public void setLongValue(long longValue) { this.longValue = longValue; }
        public Long getBoxedLong() { return boxedLong; }
        public void setBoxedLong(Long boxedLong) { this.boxedLong = boxedLong; }
        public Long getOptionalLong() { return optionalLong; }
        public void setOptionalLong(Long optionalLong) { this.optionalLong = optionalLong; }
        public short getShortValue() { return shortValue; }
        public void setShortValue(short shortValue) { this.shortValue = shortValue; }
        public Short getBoxedShort() { return boxedShort; }
        public void setBoxedShort(Short boxedShort) { this.boxedShort = boxedShort; }
        public Short getOptionalShort() { return optionalShort; }
        public void setOptionalShort(Short optionalShort) { this.optionalShort = optionalShort; }
        public BigDecimal getDecimal() { return decimal; }
        public void setDecimal(BigDecimal decimal) { this.decimal = decimal; }
        public BigDecimal getOptionalDecimal() { return optionalDecimal; }
        public void setOptionalDecimal(BigDecimal optionalDecimal) { this.optionalDecimal = optionalDecimal; }
        public BigInteger getInteger() { return integer; }
        public void setInteger(BigInteger integer) { this.integer = integer; }
        public BigInteger getRequiredInteger() { return requiredInteger; }
        public void setRequiredInteger(BigInteger requiredInteger) { this.requiredInteger = requiredInteger; }
    }

    @GraphQLType
    public static class NullablePrimitiveScalars {
        @GraphQLField
        public String arguments(boolean flag, int number, float ratio, long longValue, short shortValue) {
            return flag + "|" + number + "|" + ratio + "|" + longValue + "|" + shortValue;
        }

        @GraphQLField
        public String input(NullablePrimitiveScalarInput input) {
            return arguments(input.getFlag(), input.getNumber(), input.getRatio(),
                    input.getLongValue(), input.getShortValue());
        }
    }

    @GraphQLInput
    public static class NullablePrimitiveScalarInput {
        private boolean flag;
        private int number;
        private float ratio;
        private long longValue;
        private short shortValue;

        public boolean getFlag() { return flag; }
        public void setFlag(boolean flag) { this.flag = flag; }
        public int getNumber() { return number; }
        public void setNumber(int number) { this.number = number; }
        public float getRatio() { return ratio; }
        public void setRatio(float ratio) { this.ratio = ratio; }
        public long getLongValue() { return longValue; }
        public void setLongValue(long longValue) { this.longValue = longValue; }
        public short getShortValue() { return shortValue; }
        public void setShortValue(short shortValue) { this.shortValue = shortValue; }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "mapped-scalars")
    public static class Queries {
        public AsyncScalarValues asyncScalarValues() { return new AsyncScalarValues(); }
        public NullableAsyncScalarValues nullableAsyncScalarValues() { return new NullableAsyncScalarValues(); }
        public DirectScalarValues directScalarValues() { return new DirectScalarValues(); }
        public NullableDirectScalarValues nullableDirectScalarValues() { return new NullableDirectScalarValues(); }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "mapped-scalars-permissive")
    public static class PermissiveQueries {
        public NullablePrimitiveScalars nullablePrimitiveScalars() { return new NullablePrimitiveScalars(); }
    }
}
