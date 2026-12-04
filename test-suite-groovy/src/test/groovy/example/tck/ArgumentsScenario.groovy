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
import groovy.transform.CompileStatic
import groovy.transform.EqualsAndHashCode
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.core.annotation.Nullable
import io.micronaut.core.convert.ConversionContext
import io.micronaut.core.convert.TypeConverter
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLIgnore
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.input.ArgumentValue
import jakarta.inject.Singleton

import java.util.concurrent.atomic.AtomicInteger

// The fixtures of the TCK scenario `arguments`.

@Introspected
enum Color {
    RED, GREEN, BLUE
}

@Introspected
enum BlockType {
    BESTSELLERS, BANNERS
}

@CompileStatic
@EqualsAndHashCode
@GraphQLInput
class PriceSelection {
    String country
    String currency
}

@CompileStatic
@GraphQLInput
class GridInput {
    List<BlockType> blockTypes
    Integer limit
    PriceSelection priceSelection
}

@CompileStatic
@GraphQLInput
class SharedInput {
    String name
    Integer id
}

@CompileStatic
@GraphQLInput
class SharedArgumentInput {
    ArgumentValue<String> name = ArgumentValue.ofNullable('unset')
    ArgumentValue<String> email = ArgumentValue.ofNullable('unset')

    String describe() {
        return "name=${TckArgumentValueDescription.describe(name)} email=${TckArgumentValueDescription.describe(email)}".toString()
    }
}

@CompileStatic
@GraphQLInput
class ExcludedInput {
    String name
    @GraphQLIgnore
    String createdBy
}

@CompileStatic
@GraphQLInput
class LoginInput {
    ArgumentValue<String> user = ArgumentValue.ofNullable('unset')
    private String storedPassword

    void setPassword(String password) {
        storedPassword = password
    }

    boolean passwordStored() {
        return storedPassword != null
    }

    String getSummary() {
        throw new IllegalStateException('computed input getter must not be called')
    }
}

@CompileStatic
@GraphQLInput
class PresenceProfile {
    ArgumentValue<String> nickname = ArgumentValue.ofNullable('unset')
    ArgumentValue<Color> color = ArgumentValue.ofNullable(Color.RED)
    List<String> tags = ['unset']
    ArgumentValue<WriteOnlyAddressInput> address = ArgumentValue.ofNullable(new WriteOnlyAddressInput())

    String describe() {
        return "nickname=${TckArgumentValueDescription.describe(nickname)} color=${TckArgumentValueDescription.describe(color)} " +
                "tags=$tags address=${TckArgumentValueDescription.describe(address)}".toString()
    }
}

@CompileStatic
@GraphQLInput
class WriteOnlyProfileInput {
    private ArgumentValue<String> storedNickname
    private WriteOnlyAddressInput storedAddress

    void setAddress(WriteOnlyAddressInput address) {
        storedAddress = address
    }

    void setNickname(ArgumentValue<String> nickname) {
        storedNickname = nickname
    }

    String nicknameState() {
        return "nickname=${TckArgumentValueDescription.describe(storedNickname)}".toString()
    }

    String addressState() {
        return storedAddress == null ? 'address=null' : "${storedAddress.cityState()} zip=$storedAddress.zip".toString()
    }
}

@CompileStatic
@GraphQLInput
class WriteOnlyAddressInput {
    private ArgumentValue<String> storedCity
    String zip

    void setCity(ArgumentValue<String> city) {
        storedCity = city
    }

    String cityState() {
        return "city=${TckArgumentValueDescription.describe(storedCity)}".toString()
    }
}

@CompileStatic
class TckArgumentValueDescription {
    static String describe(ArgumentValue<?> value) {
        if (value == null) {
            return 'unset'
        }
        if (value.omitted) {
            return 'omitted'
        }
        if (value.isNull()) {
            return 'null'
        }
        Object inner = value.getRequired()
        if (inner instanceof Enum) {
            Enum enumValue = (Enum) inner
            return "value(${enumValue.name()} ${enumValue.getDeclaringClass().simpleName})".toString()
        }
        if (inner instanceof PresenceProfile) {
            return "value({${((PresenceProfile) inner).describe()}})".toString()
        }
        if (inner instanceof WriteOnlyAddressInput) {
            WriteOnlyAddressInput address = (WriteOnlyAddressInput) inner
            return "value({${address.cityState()} zip=${address.zip}})".toString()
        }
        return "value(${inner})".toString()
    }
}

@CompileStatic
@GraphQLInput
class GraphNode {
    String name
    List<GraphEdge> edges
}

@CompileStatic
@GraphQLInput
class GraphEdge {
    int weight
    GraphNode target
}

@CompileStatic
@GraphQLInput
class ReverseNode {
    String name
    List<ReverseEdge> edges
}

@CompileStatic
@GraphQLInput
class ReverseEdge {
    int weight
    ReverseNode target
}

@CompileStatic
@GraphQLInput
class TreeInput {
    int value
    List<TreeInput> children
}

@CompileStatic
@GraphQLInput
class WeightInput {
    String name
    float grams
    Double ratio
    int count
}

@CompileStatic
@GraphQLInput
class MixedInput {
    final String label
    final int size
    String note
    final ArgumentValue<String> tag

    MixedInput(String label, int size, ArgumentValue<String> tag) {
        this.label = label
        this.size = size
        this.tag = tag
    }

    String describe() {
        return "${label} ${size} note=${note} tag=${TckArgumentValueDescription.describe(tag)}".toString()
    }
}

@CompileStatic
@GraphQLInput
class ScaledPoint {
    final double x
    final double y

    ScaledPoint(double x, double y) {
        this.x = x
        this.y = y
    }
}

@CompileStatic
@GraphQLType
class Shop {
    String name
}

interface RenamedArguments {
    String renamed(@GraphQLArgument('long') Integer length, @GraphQLArgument('short') Integer width)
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
    String note = 'unset'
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
@GraphQLInput
class PlainInput {
    final String name
    final int count
    final Integer limit

    PlainInput(String name, int count, Integer limit) {
        this.name = name
        this.count = count
        this.limit = limit
    }
}

@CompileStatic
@GraphQLInput
class NestedPartsInput {
    final Part first
    final List<Part> parts
    final ArgumentValue<String> memo

    NestedPartsInput(Part first, List<Part> parts, ArgumentValue<String> memo) {
        this.first = first
        this.parts = parts
        this.memo = memo
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = 'tck.scenario', value = 'arguments')
class ArgumentsQueries implements RenamedArguments {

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

    String plain(PlainInput input) {
        return "$input.name $input.count $input.limit".toString()
    }

    String nestedParts(NestedPartsInput input) {
        String parts = input.parts.collect { "${it.name}:${presence(it.note)}" }.join(', ')
        return "first=${input.first.name}:${presence(input.first.note)} parts=[$parts] memo=${presence(input.memo)}".toString()
    }

    // tag::by-name[]
    String window(@GraphQLArgument('in') String scope, int offset, int first) {
        return "first=$first offset=$offset in=$scope".toString()
    }
    // end::by-name[]

    @Override
    String renamed(Integer length, Integer width) {
        return "long=$length short=$width".toString()
    }

    String shape(Shape shape) {
        String points = shape.points.collect { "${it.x},${it.y}" }.join(';')
        return "name=$shape.name color=$shape.color points=$points note=$shape.note".toString()
    }

    String selections(List<PriceSelection> selections) {
        return selections.collect { describe(it) }.join(' ')
    }

    String matrix(List<List<PriceSelection>> rows) {
        return rows.collect { row -> '[' + row.collect { describe(it) }.join(', ') + ']' }.join(' ')
    }

    String colors(List<Color> colors) {
        return colors.collect { "Color.$it" }.join(' ')
    }

    String uniqueSelections(Set<PriceSelection> selections) {
        return "Set of ${selections.size()} ${selections.first().getClass().simpleName}".toString()
    }

    String collectionSelections(Collection<PriceSelection> selections) {
        return "${selections.getClass().simpleName}:${selections.collect { it.country }.join(' ')}".toString()
    }

    String extendsSelections(List<PriceSelection> selections) {
        return describe(selections.first())
    }

    String superSelections(List<PriceSelection> selections) {
        return describe(selections.first())
    }

    String typedGrid(GridInput input) {
        return "GridInput blockTypes=$input.blockTypes (${input.blockTypes.first().getClass().simpleName}) " +
                "limit=$input.limit priceSelection=${describe(input.priceSelection)}".toString()
    }

    String login(LoginInput input) {
        return "user=${TckArgumentValueDescription.describe(input.user)} password stored=${input.passwordStored()}".toString()
    }

    String profile(ArgumentValue<PresenceProfile> profile, ArgumentValue<Color> color, ArgumentValue<Integer> limit) {
        return "profile=${TckArgumentValueDescription.describe(profile)} color=${TckArgumentValueDescription.describe(color)} " +
                "limit=${TckArgumentValueDescription.describe(limit)}".toString()
    }

    String writeOnly(WriteOnlyProfileInput input) {
        return input.nicknameState()
    }

    String writeOnlyNested(WriteOnlyProfileInput input) {
        return input.addressState()
    }

    String mutableCollections(List<String> tags, Set<String> unique) {
        tags.add('added')
        return "${tags.getClass().simpleName} $tags ${unique.getClass().simpleName} $unique".toString()
    }

    String weigh(WeightInput item, Float extra, float exact) {
        return "${item.name} ${item.grams} ${className(item.grams)} ${item.ratio} ${className(item.ratio)} ${item.count} | " +
                "${extra} ${className(extra)} | ${exact} ${((Object) exact).class.simpleName}".toString()
    }

    String mixedConstructor(MixedInput input) {
        return input.describe()
    }

    double distance(ScaledPoint point) {
        return Math.sqrt(point.x * point.x + point.y * point.y)
    }

    String tree(TreeInput root) {
        return showTree(root)
    }

    Shop shop() {
        return new Shop(name: 'Main')
    }

    String graphNodeFirst(GraphNode root, GraphEdge edge) {
        return "${show(root)} | ${show(edge)}".toString()
    }

    String graphEdgeFirst(ReverseEdge edge, ReverseNode root) {
        return "${show(root)} | ${show(edge)}".toString()
    }

    private static String describe(PriceSelection selection) {
        return "PriceSelection:$selection.country${selection.currency == null ? '' : '/' + selection.currency}".toString()
    }

    private static String show(GraphNode node) {
        if (node.edges == null || node.edges.isEmpty()) {
            return node.name
        }
        return "${node.name}[${node.edges.collect { show(it) }.join(',')}]".toString()
    }

    private static String show(GraphEdge edge) {
        return edge.target == null ? edge.weight.toString() : "${edge.weight}->${show(edge.target)}".toString()
    }

    private static String show(ReverseNode node) {
        if (node.edges == null || node.edges.isEmpty()) {
            return node.name
        }
        return "${node.name}[${node.edges.collect { show(it) }.join(',')}]".toString()
    }

    private static String show(ReverseEdge edge) {
        return edge.target == null ? edge.weight.toString() : "${edge.weight}->${show(edge.target)}".toString()
    }

    private static String className(Object value) {
        return value == null ? 'null' : value.getClass().simpleName
    }

    private static String showTree(TreeInput node) {
        return node.children == null || node.children.isEmpty() ? node.value.toString() :
                "${node.value}(${node.children.collect { showTree(it) }.join(',')})".toString()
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
@GraphQLTypeResolver(Shop)
@Requires(property = 'tck.scenario', value = 'arguments')
class ShopResolvers {
    String prices(Shop shop,
                  @GraphQLArgument('second') List<PriceSelection> second,
                  @GraphQLArgument('first') List<PriceSelection> first,
                  DataFetchingEnvironment environment) {
        List<String> firstDescriptions = first.collect { PriceSelection selection ->
            "PriceSelection:${selection.country}${selection.currency == null ? '' : '/' + selection.currency}".toString()
        }
        List<String> secondDescriptions = second.collect { PriceSelection selection ->
            "PriceSelection:${selection.country}${selection.currency == null ? '' : '/' + selection.currency}".toString()
        }
        return "${shop.name}: first=${firstDescriptions.join(' ')} second=${secondDescriptions.join(' ')}:${environment.fieldDefinition.name}".toString()
    }
}

@CompileStatic
@Singleton
@Requires(property = 'tck.scenario', value = 'arguments')
class ScaledPointConverter implements TypeConverter<Map, ScaledPoint> {
    @Override
    Optional<ScaledPoint> convert(Map values, Class<ScaledPoint> targetType, ConversionContext context) {
        Number x = (Number) values.get('x')
        Number y = (Number) values.get('y')
        return Optional.of(new ScaledPoint(x.doubleValue() * 10, y.doubleValue() * 10))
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

    String createShared(SharedInput input) {
        return input.name
    }

    String createSharedWithPresence(SharedArgumentInput input) {
        return input.describe()
    }

    String renameShared(SharedInput input) {
        return "${input.id}:${input.name}".toString()
    }

    String renameSharedWithPresence(SharedArgumentInput input) {
        return input.describe()
    }

    String createExcluded(ExcludedInput input) {
        return input.name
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
