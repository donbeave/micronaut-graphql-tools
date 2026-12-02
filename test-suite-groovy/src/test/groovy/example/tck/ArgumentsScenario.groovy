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
import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.core.annotation.Nullable
import io.micronaut.graphql.tools.input.ArgumentValue
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate

import java.util.concurrent.atomic.AtomicInteger

// The fixtures of the TCK scenario `arguments`.

@Introspected
enum Color {
    RED, GREEN, BLUE
}

@CompileStatic
@GraphQLInput
class Point {
    int x
    int y
}

@CompileStatic
@GraphQLInput
class Shape {
    String name
    Color color
    List<Point> points
    String note
}

@CompileStatic
@GraphQLInput
class NullableResolverInput {
    String firstName
    String lastName
}

@CompileStatic
@GraphQLInput
class StandardScalarInput {
    String stringValue
    boolean primitiveBoolean
    Boolean boxedBoolean
    int primitiveInt
    Integer boxedInt
    float primitiveFloat
    Float boxedFloat
    String id
}

// tag::constructor-input[]
@CompileStatic
@GraphQLInput
class Stock {
    final String sku
    final int quantity
    final Float weight
    final List<String> tags
    final Set<Color> colors
    final ArgumentValue<String> comment

    Stock(String sku, int quantity, Float weight, List<String> tags, Set<Color> colors, ArgumentValue<String> comment) {
        this.sku = sku
        this.quantity = quantity
        this.weight = weight
        this.tags = tags
        this.colors = colors
        this.comment = comment
    }
}
// end::constructor-input[]

// tag::nested-constructor-input[]
@CompileStatic
@GraphQLInput
class Dimensions {
    final int width
    final ArgumentValue<String> unit

    Dimensions(int width, ArgumentValue<String> unit) {
        this.width = width
        this.unit = unit
    }
}

@CompileStatic
@GraphQLInput
class Part {
    final String name
    final ArgumentValue<String> note

    Part(String name, ArgumentValue<String> note) {
        this.name = name
        this.note = note
    }
}

@CompileStatic
@GraphQLInput
class Crate {
    final String label
    final Dimensions dimensions
    final List<Part> parts
    final ArgumentValue<String> memo

    Crate(String label, Dimensions dimensions, List<Part> parts, ArgumentValue<String> memo) {
        this.label = label
        this.dimensions = dimensions
        this.parts = parts
        this.memo = memo
    }
}
// end::nested-constructor-input[]

@CompileStatic
@GraphQLInput
class CollectionsInput {
    List<String> testList
    Set<String> testSet
    Queue<String> testQueue
    Iterable<String> testIterable
}

@CompileStatic
@GraphQLInput
class StandardListsNullableInput {
    List<String> testString
    List<Boolean> testBoolean
    List<Integer> testInt
    List<Float> testFloat
    List<String> testId
}

@CompileStatic
@GraphQLInput
class StandardListsNonNullElementsInput {
    List<String> testString
    List<Boolean> testBoolean
    List<Integer> testInt
    List<Float> testFloat
    List<String> testId
}

@CompileStatic
@GraphQLInput
class StandardListsNonNullListInput {
    List<String> testString
    List<Boolean> testBoolean
    List<Integer> testInt
    List<Float> testFloat
    List<String> testId
}

@CompileStatic
@GraphQLInput
class StandardListsNonNullListAndElementsInput {
    List<String> testString
    List<Boolean> testBoolean
    List<Integer> testInt
    List<Float> testFloat
    List<String> testId
}

@CompileStatic
@GraphQLInput
class ExtendedScalarsNullableInput {
    Long testLong1
    Long testLong2
    Short testShort1
    Short testShort2
    BigDecimal testBigDecimal
    BigInteger testBigInteger
}

@CompileStatic
@GraphQLInput
class ExtendedScalarsNonNullInput {
    long testLong1
    Long testLong2
    short testShort1
    Short testShort2
    BigDecimal testBigDecimal
    BigInteger testBigInteger
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'arguments')
class ArgumentsQueries {

    String collections(CollectionsInput input) {
        assert input.testList == ['test1', 'test2']
        assert input.testSet == ['test1', 'test2'].toSet()
        assert input.testQueue == new LinkedList<>(['test1', 'test2'])
        assert input.testIterable == ['test1', 'test2']
        return 'World'
    }

    String scalarListsNullable(StandardListsNullableInput input) {
        assertStandardLists(input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId)
        return 'World'
    }

    String scalarListsNonNullElements(StandardListsNonNullElementsInput input) {
        assertStandardLists(input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId)
        return 'World'
    }

    String scalarListsNonNullList(StandardListsNonNullListInput input) {
        assertStandardLists(input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId)
        return 'World'
    }

    String scalarListsNonNullListAndElements(StandardListsNonNullListAndElementsInput input) {
        assertStandardLists(input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId)
        return 'World'
    }

    private static void assertStandardLists(List<String> testString, List<Boolean> testBoolean, List<Integer> testInt,
                                            List<Float> testFloat, List<String> testId) {
        assert testString == ['test1', 'test2']
        assert testBoolean == [false, true]
        assert testInt == [-123, 123]
        assert testFloat == [-1.23f, 1.23f]
        assert testId == ['id1', 'id2']
    }

    String extendedArgumentsNullable(Long testLong1, Long testLong2, Short testShort1, Short testShort2,
                                     BigDecimal testBigDecimal, BigInteger testBigInteger) {
        assertExtendedScalars(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger)
        return 'World'
    }

    String extendedArgumentsNonNull(long testLong1, Long testLong2, short testShort1, Short testShort2,
                                    BigDecimal testBigDecimal, BigInteger testBigInteger) {
        assertExtendedScalars(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger)
        return 'World'
    }

    String extendedInputNullable(ExtendedScalarsNullableInput input) {
        assertExtendedScalars(input.testLong1, input.testLong2, input.testShort1, input.testShort2,
                input.testBigDecimal, input.testBigInteger)
        return 'World'
    }

    String extendedInputNonNull(ExtendedScalarsNonNullInput input) {
        assertExtendedScalars(input.testLong1, input.testLong2, input.testShort1, input.testShort2,
                input.testBigDecimal, input.testBigInteger)
        return 'World'
    }

    private static void assertExtendedScalars(Long testLong1, Long testLong2, Short testShort1, Short testShort2,
                                              BigDecimal testBigDecimal, BigInteger testBigInteger) {
        assert testLong1 == 123L
        assert testLong2 == -123L
        assert testShort1 == 1
        assert testShort2 == -1
        assert testBigDecimal == BigDecimal.TEN
        assert testBigInteger == BigInteger.TEN
    }

    String scalars(String text, int number, double ratio, boolean flag, String id) {
        return "text=$text number=$number ratio=$ratio flag=$flag id=$id".toString()
    }

    String standardScalarArguments(String text, boolean primitiveBoolean, Boolean boxedBoolean, int primitiveInt,
                                   Integer boxedInt, float primitiveFloat, Float boxedFloat, String id) {
        return "$text:$primitiveBoolean:$boxedBoolean:$primitiveInt:$boxedInt:$primitiveFloat:$boxedFloat:$id".toString()
    }

    String defaults(@Nullable String text, @Nullable Integer count, @Nullable Color color) {
        return "text=$text count=$count color=$color".toString()
    }

    String presence(ArgumentValue<String> text) {
        if (text.omitted) {
            return 'omitted'
        }
        return text.isNull() ? 'null' : 'present:' + text.getRequired()
    }

    int total(List<Integer> numbers) {
        return numbers.sum(0) as int
    }

    int grid(List<List<Integer>> rows) {
        return rows.collectMany { it }.sum(0) as int
    }

    String stock(Stock stock) {
        return "sku=$stock.sku quantity=$stock.quantity weight=$stock.weight tags=$stock.tags colors=$stock.colors comment=${presence(stock.comment)}".toString()
    }

    String crate(Crate crate) {
        String parts = crate.parts.collect { "${it.name}:${presence(it.note)}" }.join(', ')
        return "label=$crate.label dimensions=$crate.dimensions.width unit=${presence(crate.dimensions.unit)} parts=[$parts] memo=${presence(crate.memo)}".toString()
    }

    // tag::by-name[]
    String window(@GraphQLArgument('in') String scope, int offset, int first) {
        return "first=$first offset=$offset in=$scope".toString()
    }
    // end::by-name[]

    String shape(Shape shape) {
        String points = shape.points.collect { "${it.x},${it.y}" }.join(';')
        return "name=$shape.name color=$shape.color points=$points note=$shape.note".toString()
    }

    String nullableArguments(@Nullable NullableResolverInput input,
                             @Nullable List<@Nullable NullableResolverInput> inputs,
                             @Nullable String text, @Nullable List<@Nullable String> texts) {
        if (input == null && inputs == null && text == null && texts == null) {
            return null
        }
        String describedInput = input == null ? null : "$input.firstName $input.lastName".toString()
        List<String> describedInputs = inputs == null ? null : inputs.collect {
            it == null ? null : "$it.firstName $it.lastName".toString()
        }
        return "input=$describedInput inputs=$describedInputs text=$text texts=$texts".toString()
    }

    String requiredScalarInput(StandardScalarInput input) {
        return "string=$input.stringValue primitiveBoolean=$input.primitiveBoolean boxedBoolean=$input.boxedBoolean " +
                "primitiveInt=$input.primitiveInt boxedInt=$input.boxedInt primitiveFloat=$input.primitiveFloat " +
                "boxedFloat=$input.boxedFloat id=$input.id".toString()
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'arguments')
class ArgumentsMutations {

    private final AtomicInteger total = new AtomicInteger()

    int add(int amount) {
        return total.addAndGet(amount)
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'arguments')
class OperationQuery {
    @GraphQLSchemaCoordinate('Query.operationStatus')
    String operationStatus(String id) { 'query ' + id }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'arguments')
class OperationMutation {
    @GraphQLSchemaCoordinate('Mutation.operationStatus')
    String operationStatus(String id) { 'mutation ' + id }
}

@CompileStatic
@GraphQLInput
class NullablePrimitiveScalarsInput {
    long primitiveLong
    Long boxedLong
    short primitiveShort
    Short boxedShort
    BigDecimal bigDecimal
    BigInteger bigInteger
}

@CompileStatic
@GraphQLInput
class NullableStandardScalarsInput {
    String text
    boolean primitiveBoolean
    Boolean boxedBoolean
    int primitiveInt
    Integer boxedInt
    float primitiveFloat
    Float boxedFloat
    String id
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'extended-scalar-primitives-permissive')
class NullablePrimitiveScalarsQueries {
    String ping() { 'pong' }

    String primitiveExtendedArguments(long primitiveLong, Long boxedLong, short primitiveShort, Short boxedShort,
                                      BigDecimal bigDecimal, BigInteger bigInteger) {
        extendedScalars(primitiveLong, boxedLong, primitiveShort, boxedShort, bigDecimal, bigInteger)
    }

    String primitiveExtendedInput(NullablePrimitiveScalarsInput input) {
        extendedScalars(input.primitiveLong, input.boxedLong, input.primitiveShort, input.boxedShort,
                input.bigDecimal, input.bigInteger)
    }

    String primitiveStandardArguments(String text, boolean primitiveBoolean, Boolean boxedBoolean, int primitiveInt,
                                      Integer boxedInt, float primitiveFloat, Float boxedFloat, String id) {
        standardScalars(text, primitiveBoolean, boxedBoolean, primitiveInt, boxedInt, primitiveFloat, boxedFloat, id)
    }

    String primitiveStandardInput(NullableStandardScalarsInput input) {
        standardScalars(input.text, input.primitiveBoolean, input.boxedBoolean, input.primitiveInt, input.boxedInt,
                input.primitiveFloat, input.boxedFloat, input.id)
    }

    private static String standardScalars(String text, boolean primitiveBoolean, Boolean boxedBoolean, int primitiveInt,
                                          Integer boxedInt, float primitiveFloat, Float boxedFloat, String id) {
        return "$text:$primitiveBoolean:$boxedBoolean:$primitiveInt:$boxedInt:$primitiveFloat:$boxedFloat:$id".toString()
    }

    private static String extendedScalars(long primitiveLong, Long boxedLong, short primitiveShort, Short boxedShort,
                                          BigDecimal bigDecimal, BigInteger bigInteger) {
        String decimal = bigDecimal == null ? 'null' : bigDecimal.stripTrailingZeros().toPlainString()
        return "$primitiveLong:$boxedLong:$primitiveShort:$boxedShort:$decimal:$bigInteger".toString()
    }
}

// tag::optional-helpers[]
@CompileStatic
class OptionalHelpers {

    static String describePresence(ArgumentValue<String> text) {
        return text.asOptional().map { 'present:' + it }.orElse('absent')
    }

    static void rememberIfPresent(ArgumentValue<String> text, List<String> seen) {
        text.ifPresent { seen << it }
    }
}
// end::optional-helpers[]
