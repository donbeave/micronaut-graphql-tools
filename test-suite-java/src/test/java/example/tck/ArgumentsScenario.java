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
import io.micronaut.context.annotation.Requires;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.input.ArgumentValue;
import io.micronaut.graphql.tools.annotation.GraphQLArgument;
import io.micronaut.graphql.tools.annotation.GraphQLInput;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * The fixtures of the TCK scenario {@code arguments}.
 */
public final class ArgumentsScenario {

    private ArgumentsScenario() {
    }

    private static void requireConversion(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }

    @Introspected
    public enum Color {
        RED, GREEN, BLUE
    }

    @GraphQLInput
    public static class Point {
        private int x;
        private int y;

        public int getX() {
            return x;
        }

        public void setX(int x) {
            this.x = x;
        }

        public int getY() {
            return y;
        }

        public void setY(int y) {
            this.y = y;
        }
    }

    @GraphQLInput
    public static class Shape {
        private String name;
        private Color color;
        private List<Point> points;
        private String note;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Color getColor() {
            return color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        public List<Point> getPoints() {
            return points;
        }

        public void setPoints(List<Point> points) {
            this.points = points;
        }

        public String getNote() {
            return note;
        }

        public void setNote(String note) {
            this.note = note;
        }
    }

    @GraphQLInput
    public static class NullableResolverInput {
        private String firstName;
        private String lastName;

        public String getFirstName() {
            return firstName;
        }

        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public void setLastName(String lastName) {
            this.lastName = lastName;
        }
    }

    @GraphQLInput
    public static class StandardScalarInput {
        private String stringValue;
        private boolean primitiveBoolean;
        private Boolean boxedBoolean;
        private int primitiveInt;
        private Integer boxedInt;
        private float primitiveFloat;
        private Float boxedFloat;
        private String id;

        public String getStringValue() { return stringValue; }
        public void setStringValue(String stringValue) { this.stringValue = stringValue; }
        public boolean isPrimitiveBoolean() { return primitiveBoolean; }
        public void setPrimitiveBoolean(boolean primitiveBoolean) { this.primitiveBoolean = primitiveBoolean; }
        public Boolean getBoxedBoolean() { return boxedBoolean; }
        public void setBoxedBoolean(Boolean boxedBoolean) { this.boxedBoolean = boxedBoolean; }
        public int getPrimitiveInt() { return primitiveInt; }
        public void setPrimitiveInt(int primitiveInt) { this.primitiveInt = primitiveInt; }
        public Integer getBoxedInt() { return boxedInt; }
        public void setBoxedInt(Integer boxedInt) { this.boxedInt = boxedInt; }
        public float getPrimitiveFloat() { return primitiveFloat; }
        public void setPrimitiveFloat(float primitiveFloat) { this.primitiveFloat = primitiveFloat; }
        public Float getBoxedFloat() { return boxedFloat; }
        public void setBoxedFloat(Float boxedFloat) { this.boxedFloat = boxedFloat; }
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
    }

    // tag::constructor-input[]
    @GraphQLInput
    public record Stock(String sku, int quantity, Float weight, List<String> tags, Set<Color> colors,
                        ArgumentValue<String> comment) {
    }
    // end::constructor-input[]

    // tag::nested-constructor-input[]
    @GraphQLInput
    public record Dimensions(int width, ArgumentValue<String> unit) {
    }

    @GraphQLInput
    public record Part(String name, ArgumentValue<String> note) {
    }

    @GraphQLInput
    public record Crate(String label, Dimensions dimensions, List<Part> parts, ArgumentValue<String> memo) {
    }
    // end::nested-constructor-input[]

    @GraphQLInput
    public static class CollectionsInput {
        private List<String> testList;
        private Set<String> testSet;
        private Queue<String> testQueue;
        private Iterable<String> testIterable;

        public List<String> getTestList() {
            return testList;
        }

        public void setTestList(List<String> testList) {
            this.testList = testList;
        }

        public Set<String> getTestSet() {
            return testSet;
        }

        public void setTestSet(Set<String> testSet) {
            this.testSet = testSet;
        }

        public Queue<String> getTestQueue() {
            return testQueue;
        }

        public void setTestQueue(Queue<String> testQueue) {
            this.testQueue = testQueue;
        }

        public Iterable<String> getTestIterable() {
            return testIterable;
        }

        public void setTestIterable(Iterable<String> testIterable) {
            this.testIterable = testIterable;
        }
    }

    @GraphQLInput
    public record StandardListsNullableInput(List<String> testString, List<Boolean> testBoolean, List<Integer> testInt,
                                             List<Float> testFloat, List<String> testId) {
    }

    @GraphQLInput
    public record StandardListsNonNullElementsInput(List<String> testString, List<Boolean> testBoolean, List<Integer> testInt,
                                                    List<Float> testFloat, List<String> testId) {
    }

    @GraphQLInput
    public record StandardListsNonNullListInput(List<String> testString, List<Boolean> testBoolean, List<Integer> testInt,
                                                List<Float> testFloat, List<String> testId) {
    }

    @GraphQLInput
    public record StandardListsNonNullListAndElementsInput(List<String> testString, List<Boolean> testBoolean,
                                                           List<Integer> testInt, List<Float> testFloat,
                                                           List<String> testId) {
    }

    @GraphQLInput
    public record ExtendedScalarsNullableInput(Long testLong1, Long testLong2, Short testShort1, Short testShort2,
                                               BigDecimal testBigDecimal, BigInteger testBigInteger) {
    }

    @GraphQLInput
    public record ExtendedScalarsNonNullInput(long testLong1, Long testLong2, short testShort1, Short testShort2,
                                              BigDecimal testBigDecimal, BigInteger testBigInteger) {
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "arguments")
    public static class Queries {

        public String collections(CollectionsInput input) {
            requireConversion(List.of("test1", "test2").equals(input.getTestList()), "List input conversion changed");
            requireConversion(Set.of("test1", "test2").equals(input.getTestSet()), "Set input conversion changed");
            requireConversion(input.getTestQueue() != null
                            && List.of("test1", "test2").equals(new ArrayList<>(input.getTestQueue())),
                    "Queue input conversion changed");
            var iterable = input.getTestIterable().iterator();
            requireConversion(iterable.hasNext() && "test1".equals(iterable.next()), "Iterable input lost its first value");
            requireConversion(iterable.hasNext() && "test2".equals(iterable.next()), "Iterable input lost its second value");
            requireConversion(!iterable.hasNext(), "Iterable input has extra values");
            return "World";
        }

        public String scalarListsNullable(StandardListsNullableInput input) {
            assertStandardLists(input.testString(), input.testBoolean(), input.testInt(), input.testFloat(), input.testId());
            return "World";
        }

        public String scalarListsNonNullElements(StandardListsNonNullElementsInput input) {
            assertStandardLists(input.testString(), input.testBoolean(), input.testInt(), input.testFloat(), input.testId());
            return "World";
        }

        public String scalarListsNonNullList(StandardListsNonNullListInput input) {
            assertStandardLists(input.testString(), input.testBoolean(), input.testInt(), input.testFloat(), input.testId());
            return "World";
        }

        public String scalarListsNonNullListAndElements(StandardListsNonNullListAndElementsInput input) {
            assertStandardLists(input.testString(), input.testBoolean(), input.testInt(), input.testFloat(), input.testId());
            return "World";
        }

        public String extendedArgumentsNullable(Long testLong1, Long testLong2, Short testShort1, Short testShort2,
                                                BigDecimal testBigDecimal, BigInteger testBigInteger) {
            assertExtendedScalars(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger);
            return "World";
        }

        public String extendedArgumentsNonNull(long testLong1, Long testLong2, short testShort1, Short testShort2,
                                               BigDecimal testBigDecimal, BigInteger testBigInteger) {
            assertExtendedScalars(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger);
            return "World";
        }

        public String extendedInputNullable(ExtendedScalarsNullableInput input) {
            assertExtendedScalars(input.testLong1(), input.testLong2(), input.testShort1(), input.testShort2(),
                    input.testBigDecimal(), input.testBigInteger());
            return "World";
        }

        public String extendedInputNonNull(ExtendedScalarsNonNullInput input) {
            assertExtendedScalars(input.testLong1(), input.testLong2(), input.testShort1(), input.testShort2(),
                    input.testBigDecimal(), input.testBigInteger());
            return "World";
        }

        private static void assertExtendedScalars(Long testLong1, Long testLong2, Short testShort1, Short testShort2,
                                                  BigDecimal testBigDecimal, BigInteger testBigInteger) {
            requireConversion(Long.valueOf(123L).equals(testLong1), "First Long input conversion changed");
            requireConversion(Long.valueOf(-123L).equals(testLong2), "Second Long input conversion changed");
            requireConversion(Short.valueOf((short) 1).equals(testShort1), "First Short input conversion changed");
            requireConversion(Short.valueOf((short) -1).equals(testShort2), "Second Short input conversion changed");
            requireConversion(testBigDecimal != null && testBigDecimal.compareTo(BigDecimal.TEN) == 0,
                    "BigDecimal input conversion changed");
            requireConversion(BigInteger.TEN.equals(testBigInteger), "BigInteger input conversion changed");
        }

        private static void assertStandardLists(List<String> testString, List<Boolean> testBoolean, List<Integer> testInt,
                                                List<Float> testFloat, List<String> testId) {
            requireConversion(List.of("test1", "test2").equals(testString), "String list input conversion changed");
            requireConversion(List.of(false, true).equals(testBoolean), "Boolean list input conversion changed");
            requireConversion(List.of(-123, 123).equals(testInt), "Int list input conversion changed");
            requireConversion(List.of(-1.23f, 1.23f).equals(testFloat), "Float list input conversion changed");
            requireConversion(List.of("id1", "id2").equals(testId), "ID list input conversion changed");
        }

        public String scalars(String text, int number, double ratio, boolean flag, String id) {
            return "text=" + text + " number=" + number + " ratio=" + ratio + " flag=" + flag + " id=" + id;
        }

        public String standardScalarArguments(String text, boolean primitiveBoolean, Boolean boxedBoolean,
                                              int primitiveInt, Integer boxedInt, float primitiveFloat,
                                              Float boxedFloat, String id) {
            return text + ":" + primitiveBoolean + ":" + boxedBoolean + ":" + primitiveInt + ":" + boxedInt + ":"
                    + primitiveFloat + ":" + boxedFloat + ":" + id;
        }

        public String defaults(@Nullable String text, @Nullable Integer count, @Nullable Color color) {
            return "text=" + text + " count=" + count + " color=" + color;
        }

        public String presence(ArgumentValue<String> text) {
            if (text.isOmitted()) {
                return "omitted";
            }
            return text.isNull() ? "null" : "present:" + text.getRequired();
        }

        public int total(List<Integer> numbers) {
            return numbers.stream().mapToInt(Integer::intValue).sum();
        }

        public int grid(List<List<Integer>> rows) {
            return rows.stream().flatMap(List::stream).mapToInt(Integer::intValue).sum();
        }

        public String stock(Stock stock) {
            return "sku=" + stock.sku() + " quantity=" + stock.quantity() + " weight=" + stock.weight() + " tags="
                    + stock.tags() + " colors=" + stock.colors() + " comment=" + presence(stock.comment());
        }

        public String crate(Crate crate) {
            String parts = crate.parts().stream().map(part -> part.name() + ":" + presence(part.note()))
                    .collect(Collectors.joining(", ", "[", "]"));
            return "label=" + crate.label() + " dimensions=" + crate.dimensions().width() + " unit="
                    + presence(crate.dimensions().unit()) + " parts=" + parts + " memo=" + presence(crate.memo());
        }

        // tag::by-name[]
        public String window(@GraphQLArgument("in") String scope, int offset, int first) {
            return "first=" + first + " offset=" + offset + " in=" + scope;
        }
        // end::by-name[]

        public String shape(Shape shape) {
            String points = shape.getPoints().stream().map(point -> point.getX() + "," + point.getY()).collect(Collectors.joining(";"));
            return "name=" + shape.getName() + " color=" + shape.getColor() + " points=" + points + " note=" + shape.getNote();
        }

        public String nullableArguments(@Nullable NullableResolverInput input,
                                        @Nullable List<@Nullable NullableResolverInput> inputs,
                                        @Nullable String text, @Nullable List<@Nullable String> texts) {
            if (input == null && inputs == null && text == null && texts == null) {
                return null;
            }
            return "input=" + (input == null ? null : input.getFirstName() + " " + input.getLastName())
                    + " inputs=" + (inputs == null ? null : inputs.stream()
                    .map(value -> value == null ? null : value.getFirstName() + " " + value.getLastName()).toList())
                    + " text=" + text + " texts=" + texts;
        }

        public String requiredScalarInput(StandardScalarInput input) {
            return "string=" + input.getStringValue() + " primitiveBoolean=" + input.isPrimitiveBoolean()
                    + " boxedBoolean=" + input.getBoxedBoolean() + " primitiveInt=" + input.getPrimitiveInt()
                    + " boxedInt=" + input.getBoxedInt() + " primitiveFloat=" + input.getPrimitiveFloat()
                    + " boxedFloat=" + input.getBoxedFloat() + " id=" + input.getId();
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "arguments")
    public static class Mutations {

        private final AtomicInteger total = new AtomicInteger();

        public int add(int amount) {
            return total.addAndGet(amount);
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "arguments")
    public static class OperationQuery {
        @GraphQLSchemaCoordinate("Query.operationStatus")
        public String operationStatus(String id) {
            return "query " + id;
        }
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "arguments")
    public static class OperationMutation {
        @GraphQLSchemaCoordinate("Mutation.operationStatus")
        public String operationStatus(String id) {
            return "mutation " + id;
        }
    }

    // tag::optional-helpers[]
    public static String describePresence(ArgumentValue<String> text) {
        return text.asOptional().map(value -> "present:" + value).orElse("absent");
    }

    public static void rememberIfPresent(ArgumentValue<String> text, List<String> seen) {
        text.ifPresent(seen::add);
    }
    // end::optional-helpers[]

    @GraphQLInput
    public static class NullablePrimitiveScalarsInput {
        private long primitiveLong;
        private Long boxedLong;
        private short primitiveShort;
        private Short boxedShort;
        private BigDecimal bigDecimal;
        private BigInteger bigInteger;

        public long getPrimitiveLong() {
            return primitiveLong;
        }

        public void setPrimitiveLong(long primitiveLong) {
            this.primitiveLong = primitiveLong;
        }

        public Long getBoxedLong() {
            return boxedLong;
        }

        public void setBoxedLong(Long boxedLong) {
            this.boxedLong = boxedLong;
        }

        public short getPrimitiveShort() {
            return primitiveShort;
        }

        public void setPrimitiveShort(short primitiveShort) {
            this.primitiveShort = primitiveShort;
        }

        public Short getBoxedShort() {
            return boxedShort;
        }

        public void setBoxedShort(Short boxedShort) {
            this.boxedShort = boxedShort;
        }

        public BigDecimal getBigDecimal() {
            return bigDecimal;
        }

        public void setBigDecimal(BigDecimal bigDecimal) {
            this.bigDecimal = bigDecimal;
        }

        public BigInteger getBigInteger() {
            return bigInteger;
        }

        public void setBigInteger(BigInteger bigInteger) {
            this.bigInteger = bigInteger;
        }
    }

    @GraphQLInput
    public record NullableStandardScalarsInput(@Nullable String text, boolean primitiveBoolean,
                                               @Nullable Boolean boxedBoolean, int primitiveInt,
                                               @Nullable Integer boxedInt, float primitiveFloat,
                                               @Nullable Float boxedFloat, @Nullable String id) {
    }

    @Singleton
    @GraphQLRootResolver
    @Requires(property = "tck.scenario", value = "extended-scalar-primitives-permissive")
    public static class NullablePrimitiveScalarsQueries {
        public String ping() {
            return "pong";
        }

        public String primitiveExtendedArguments(long primitiveLong, Long boxedLong, short primitiveShort, Short boxedShort,
                                                BigDecimal bigDecimal, BigInteger bigInteger) {
            return extendedScalars(primitiveLong, boxedLong, primitiveShort, boxedShort, bigDecimal, bigInteger);
        }

        public String primitiveExtendedInput(NullablePrimitiveScalarsInput input) {
            return extendedScalars(input.getPrimitiveLong(), input.getBoxedLong(), input.getPrimitiveShort(),
                    input.getBoxedShort(), input.getBigDecimal(), input.getBigInteger());
        }

        private static String extendedScalars(long primitiveLong, Long boxedLong, short primitiveShort, Short boxedShort,
                                              BigDecimal bigDecimal, BigInteger bigInteger) {
            String decimal = bigDecimal == null ? "null" : bigDecimal.stripTrailingZeros().toPlainString();
            return primitiveLong + ":" + boxedLong + ":" + primitiveShort + ":" + boxedShort + ":" + decimal + ":" + bigInteger;
        }

        public String primitiveStandardArguments(String text, boolean primitiveBoolean, Boolean boxedBoolean,
                                                 int primitiveInt, Integer boxedInt, float primitiveFloat,
                                                 Float boxedFloat, String id) {
            return standardScalars(text, primitiveBoolean, boxedBoolean, primitiveInt, boxedInt,
                    primitiveFloat, boxedFloat, id);
        }

        public String primitiveStandardInput(NullableStandardScalarsInput input) {
            return standardScalars(input.text(), input.primitiveBoolean(), input.boxedBoolean(), input.primitiveInt(),
                    input.boxedInt(), input.primitiveFloat(), input.boxedFloat(), input.id());
        }

        private static String standardScalars(String text, boolean primitiveBoolean, Boolean boxedBoolean,
                                              int primitiveInt, Integer boxedInt, float primitiveFloat,
                                              Float boxedFloat, String id) {
            return text + ":" + primitiveBoolean + ":" + boxedBoolean + ":" + primitiveInt + ":" + boxedInt + ":" +
                    primitiveFloat + ":" + boxedFloat + ":" + id;
        }
    }

}
