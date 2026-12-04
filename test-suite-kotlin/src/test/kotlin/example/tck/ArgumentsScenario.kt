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
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
import io.micronaut.core.convert.ConversionContext
import io.micronaut.core.convert.TypeConverter
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLIgnore
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import java.math.BigDecimal
import java.math.BigInteger
import java.lang.Boolean as BoxedBoolean
import java.lang.Float as BoxedFloat
import java.lang.Integer as BoxedInteger
import java.lang.Long as BoxedLong
import java.lang.Short as BoxedShort
import java.util.LinkedList
import java.util.Queue
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import io.micronaut.graphql.tools.input.ArgumentValue
import jakarta.inject.Singleton
import java.util.Optional
import java.util.concurrent.atomic.AtomicInteger

// The fixtures of the TCK scenario `arguments`.

@Introspected
enum class Color { RED, GREEN, BLUE }

@Introspected
enum class BlockType { BESTSELLERS, BANNERS }

@GraphQLInput
data class PriceSelection(val country: String, val currency: String? = null)

@GraphQLInput
data class GridInput(val blockTypes: List<BlockType>, val limit: Int?, val priceSelection: PriceSelection?)

@GraphQLInput
class SharedInput {
    lateinit var name: String
    var id: Int? = null
}

@GraphQLInput
class SharedArgumentInput {
    var name: ArgumentValue<String> = ArgumentValue.ofNullable("unset")
    var email: ArgumentValue<String> = ArgumentValue.ofNullable("unset")

    fun describe(): String = "name=${describeArgumentValue(name)} email=${describeArgumentValue(email)}"
}

@GraphQLInput
class ExcludedInput {
    lateinit var name: String
    @field:GraphQLIgnore
    var createdBy: String? = null
}

@GraphQLInput
class LoginInput {
    var user: ArgumentValue<String> = ArgumentValue.ofNullable("unset")
    private var storedPassword: String? = null

    fun setPassword(password: String?) {
        storedPassword = password
    }

    fun passwordStored(): Boolean = storedPassword != null

    val summary: String
        get() = error("computed input getter must not be called")
}

@GraphQLInput
class PresenceProfile {
    var nickname: ArgumentValue<String> = ArgumentValue.ofNullable("unset")
    var color: ArgumentValue<Color> = ArgumentValue.ofNullable(Color.RED)
    var tags: List<String>? = listOf("unset")
    var address: ArgumentValue<WriteOnlyAddressInput> = ArgumentValue.ofNullable(WriteOnlyAddressInput())

    fun describe(): String =
        "nickname=${describeArgumentValue(nickname)} color=${describeArgumentValue(color)} tags=$tags " +
            "address=${describeArgumentValue(address)}"
}

@GraphQLInput
class WriteOnlyProfileInput {
    private var storedNickname: ArgumentValue<String>? = null
    private var storedAddress: WriteOnlyAddressInput? = null

    fun setAddress(address: WriteOnlyAddressInput?) {
        storedAddress = address
    }

    fun setNickname(nickname: ArgumentValue<String>) {
        storedNickname = nickname
    }

    fun nicknameState(): String = "nickname=${describeArgumentValue(storedNickname)}"

    fun addressState(): String = storedAddress?.let { "${it.cityState()} zip=${it.zip}" } ?: "address=null"
}

@GraphQLInput
class WriteOnlyAddressInput {
    private var storedCity: ArgumentValue<String>? = null
    var zip: String? = null

    fun setCity(city: ArgumentValue<String>) {
        storedCity = city
    }

    fun cityState(): String = "city=${describeArgumentValue(storedCity)}"
}

@GraphQLInput
class GraphNode {
    lateinit var name: String
    var edges: List<GraphEdge>? = null
}

@GraphQLInput
class GraphEdge {
    var weight: Int = 0
    var target: GraphNode? = null
}

@GraphQLInput
class ReverseNode {
    lateinit var name: String
    var edges: List<ReverseEdge>? = null
}

@GraphQLInput
class ReverseEdge {
    var weight: Int = 0
    var target: ReverseNode? = null
}

@GraphQLInput
class TreeInput {
    var value: Int = 0
    var children: List<TreeInput>? = null
}

@GraphQLInput
class WeightInput {
    lateinit var name: String
    var grams: Float = 0f
    var ratio: Double? = null
    var count: Int = 0
}

@GraphQLInput
class MixedInput(val label: String, val size: Int, val tag: ArgumentValue<String>) {
    var note: String? = null

    fun describe(): String = "${label} ${size} note=${note} tag=${describeArgumentValue(tag)}"
}

@GraphQLInput
data class ScaledPoint(val x: Double, val y: Double)

@GraphQLType
data class Shop(val name: String)

interface RenamedArguments {
    fun renamed(@GraphQLArgument("long") length: Int, @GraphQLArgument("short") width: Int): String
}

@GraphQLInput
class Point {
    var x: Int = 0
    var y: Int = 0
}

@GraphQLInput
class Shape {
    lateinit var name: String
    var color: Color? = null
    lateinit var points: List<Point>
    var note: String? = "unset"
}

// tag::constructor-input[]
@GraphQLInput
data class Stock(
    val sku: String,
    val quantity: Int,
    val weight: Float?,
    val tags: List<String>?,
    val colors: Set<Color>?,
    val comment: ArgumentValue<String>,
)
// end::constructor-input[]

// tag::nested-constructor-input[]
@GraphQLInput
data class Dimensions(val width: Int, val unit: ArgumentValue<String> = ArgumentValue.ofNullable("DEFAULT"))

@GraphQLInput
data class Part(val name: String, val note: ArgumentValue<String> = ArgumentValue.ofNullable("DEFAULT"))

@GraphQLInput
data class Crate(
    val label: String,
    val dimensions: Dimensions,
    val parts: List<Part>,
    val memo: ArgumentValue<String> = ArgumentValue.ofNullable("DEFAULT"),
)
// end::nested-constructor-input[]

@GraphQLInput
class CollectionsInput {
    lateinit var testList: List<String>
    lateinit var testSet: Set<String>
    lateinit var testQueue: Queue<String>
    lateinit var testIterable: Iterable<String>
}

@GraphQLInput
data class StandardListsNullableInput(
    val testString: List<String?>?,
    val testBoolean: List<Boolean?>?,
    val testInt: List<Int?>?,
    val testFloat: List<Float?>?,
    val testId: List<String?>?,
)

@GraphQLInput
data class StandardListsNonNullElementsInput(
    val testString: List<String>?,
    val testBoolean: List<Boolean>?,
    val testInt: List<Int>?,
    val testFloat: List<Float>?,
    val testId: List<String>?,
)

@GraphQLInput
data class StandardListsNonNullListInput(
    val testString: List<String?>,
    val testBoolean: List<Boolean?>,
    val testInt: List<Int?>,
    val testFloat: List<Float?>,
    val testId: List<String?>,
)

@GraphQLInput
data class StandardListsNonNullListAndElementsInput(
    val testString: List<String>,
    val testBoolean: List<Boolean>,
    val testInt: List<Int>,
    val testFloat: List<Float>,
    val testId: List<String>,
)

@GraphQLInput
data class ExtendedScalarsNullableInput(
    val testLong1: Long?,
    val testLong2: Long?,
    val testShort1: Short?,
    val testShort2: Short?,
    val testBigDecimal: BigDecimal?,
    val testBigInteger: BigInteger?,
)

@GraphQLInput
data class ExtendedScalarsNonNullInput(
    val testLong1: Long,
    val testLong2: BoxedLong,
    val testShort1: Short,
    val testShort2: BoxedShort,
    val testBigDecimal: BigDecimal,
    val testBigInteger: BigInteger,
)

@GraphQLInput
data class NullableResolverInput(val firstName: String?, val lastName: String?)

@GraphQLInput
data class StandardScalarInput(
    val stringValue: String,
    val primitiveBoolean: Boolean,
    val boxedBoolean: BoxedBoolean,
    val primitiveInt: Int,
    val boxedInt: BoxedInteger,
    val primitiveFloat: Float,
    val boxedFloat: BoxedFloat,
    val id: String,
)

@GraphQLInput
data class PlainInput(val name: String, val count: Int, val limit: Int?)

@GraphQLInput
data class NestedPartsInput(val first: Part, val parts: List<Part>, val memo: ArgumentValue<String>)

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "arguments")
class ArgumentsQueries : RenamedArguments {

    fun collections(input: CollectionsInput): String {
        check(input.testList == listOf("test1", "test2"))
        check(input.testSet == setOf("test1", "test2"))
        check(input.testQueue == LinkedList(listOf("test1", "test2")))
        check(input.testIterable.toList() == listOf("test1", "test2"))
        return "World"
    }

    fun scalarListsNullable(input: StandardListsNullableInput): String = assertStandardLists(
        input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId,
    )

    fun scalarListsNonNullElements(input: StandardListsNonNullElementsInput): String = assertStandardLists(
        input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId,
    )

    fun scalarListsNonNullList(input: StandardListsNonNullListInput): String = assertStandardLists(
        input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId,
    )

    fun scalarListsNonNullListAndElements(input: StandardListsNonNullListAndElementsInput): String = assertStandardLists(
        input.testString, input.testBoolean, input.testInt, input.testFloat, input.testId,
    )

    private fun assertStandardLists(
        testString: List<String?>?,
        testBoolean: List<Boolean?>?,
        testInt: List<Int?>?,
        testFloat: List<Float?>?,
        testId: List<String?>?,
    ): String {
        check(testString == listOf("test1", "test2"))
        check(testBoolean == listOf(false, true))
        check(testInt == listOf(-123, 123))
        check(testFloat == listOf(-1.23f, 1.23f))
        check(testId == listOf("id1", "id2"))
        return "World"
    }

    fun extendedArgumentsNullable(
        testLong1: Long?, testLong2: Long?, testShort1: Short?, testShort2: Short?,
        testBigDecimal: BigDecimal?, testBigInteger: BigInteger?,
    ): String = assertExtendedScalars(testLong1, testLong2, testShort1, testShort2, testBigDecimal, testBigInteger)

    fun extendedArgumentsNonNull(
        testLong1: Long, testLong2: BoxedLong, testShort1: Short, testShort2: BoxedShort,
        testBigDecimal: BigDecimal, testBigInteger: BigInteger,
    ): String = assertExtendedScalars(
        testLong1, testLong2.toLong(), testShort1, testShort2.toShort(), testBigDecimal, testBigInteger,
    )

    fun extendedInputNullable(input: ExtendedScalarsNullableInput): String = assertExtendedScalars(
        input.testLong1, input.testLong2, input.testShort1, input.testShort2, input.testBigDecimal, input.testBigInteger,
    )

    fun extendedInputNonNull(input: ExtendedScalarsNonNullInput): String = assertExtendedScalars(
        input.testLong1, input.testLong2.toLong(), input.testShort1, input.testShort2.toShort(),
        input.testBigDecimal, input.testBigInteger,
    )

    private fun assertExtendedScalars(
        testLong1: Long?, testLong2: Long?, testShort1: Short?, testShort2: Short?,
        testBigDecimal: BigDecimal?, testBigInteger: BigInteger?,
    ): String {
        check(testLong1 == 123L)
        check(testLong2 == -123L)
        check(testShort1 == 1.toShort())
        check(testShort2 == (-1).toShort())
        check(testBigDecimal?.compareTo(BigDecimal.TEN) == 0)
        check(testBigInteger == BigInteger.TEN)
        return "World"
    }

    fun scalars(text: String, number: Int, ratio: Double, flag: Boolean, id: String): String =
        "text=$text number=$number ratio=$ratio flag=$flag id=$id"

    fun standardScalarArguments(
        text: String, primitiveBoolean: Boolean, boxedBoolean: BoxedBoolean, primitiveInt: Int,
        boxedInt: BoxedInteger, primitiveFloat: Float, boxedFloat: BoxedFloat, id: String,
    ): String = "$text:$primitiveBoolean:$boxedBoolean:$primitiveInt:$boxedInt:$primitiveFloat:$boxedFloat:$id"

    fun defaults(text: String?, count: Int?, color: Color?): String = "text=$text count=$count color=$color"

    fun presence(text: ArgumentValue<String>): String = when {
        text.isOmitted -> "omitted"
        text.isNull -> "null"
        else -> "present:" + text.getRequired()
    }

    fun total(numbers: List<Int>): Int = numbers.sum()

    fun grid(rows: @JvmSuppressWildcards List<List<Int>>): Int = rows.flatten().sum()

    fun stock(stock: Stock): String =
        "sku=${stock.sku} quantity=${stock.quantity} weight=${stock.weight} tags=${stock.tags} colors=${stock.colors} " +
            "comment=${presence(stock.comment)}"

    fun crate(crate: Crate): String =
        "label=${crate.label} dimensions=${crate.dimensions.width} unit=${presence(crate.dimensions.unit)} " +
            "parts=${crate.parts.joinToString(", ", "[", "]") { "${it.name}:${presence(it.note)}" }} memo=${presence(crate.memo)}"

    fun plain(input: PlainInput): String = "${input.name} ${input.count} ${input.limit}"

    fun nestedParts(input: NestedPartsInput): String =
        "first=${input.first.name}:${presence(input.first.note)} " +
            "parts=${input.parts.joinToString(", ", "[", "]") { "${it.name}:${presence(it.note)}" }} " +
            "memo=${presence(input.memo)}"

    // tag::by-name[]
    fun window(@GraphQLArgument("in") scope: String, offset: Int, first: Int): String =
        "first=$first offset=$offset in=$scope"
    // end::by-name[]

    override fun renamed(length: Int, width: Int): String = "long=$length short=$width"

    fun shape(shape: Shape): String =
        "name=${shape.name} color=${shape.color} points=${shape.points.joinToString(";") { "${it.x},${it.y}" }} note=${shape.note}"

    fun nullableArguments(
        input: NullableResolverInput?,
        inputs: List<NullableResolverInput?>?,
        text: String?,
        texts: List<String?>?,
    ): String? {
        if (input == null && inputs == null && text == null && texts == null) return null
        val inputValue = input?.let { "${it.firstName} ${it.lastName}" }
        val inputListValue = inputs?.map { value -> value?.let { "${it.firstName} ${it.lastName}" } }
        return "input=$inputValue inputs=$inputListValue text=$text texts=$texts"
    }

    fun requiredScalarInput(input: StandardScalarInput): String =
        "string=${input.stringValue} primitiveBoolean=${input.primitiveBoolean} boxedBoolean=${input.boxedBoolean} " +
            "primitiveInt=${input.primitiveInt} boxedInt=${input.boxedInt} primitiveFloat=${input.primitiveFloat} " +
            "boxedFloat=${input.boxedFloat} id=${input.id}"

    fun selections(selections: List<PriceSelection>): String = selections.joinToString(" ") { describe(it) }

    fun matrix(rows: List<List<PriceSelection>>): String = rows.joinToString(" ") { row ->
        row.joinToString(", ", "[", "]") { describe(it) }
    }

    fun colors(colors: List<Color>): String = colors.joinToString(" ") { "Color.$it" }

    fun uniqueSelections(selections: Set<PriceSelection>): String =
        "Set of ${selections.size} ${selections.first().javaClass.simpleName}"

    fun collectionSelections(selections: Collection<PriceSelection>): String =
        "${selections.javaClass.simpleName}:${selections.joinToString(" ") { it.country }}"

    fun extendsSelections(selections: List<PriceSelection>): String = describe(selections.first())

    fun superSelections(selections: List<PriceSelection>): String = describe(selections.first())

    fun typedGrid(input: GridInput): String =
        "GridInput blockTypes=${input.blockTypes} (${input.blockTypes.first().javaClass.simpleName}) " +
            "limit=${input.limit} priceSelection=${describe(input.priceSelection)}"

    fun login(input: LoginInput): String =
        "user=${describeArgumentValue(input.user)} password stored=${input.passwordStored()}"

    fun profile(profile: ArgumentValue<PresenceProfile>, color: ArgumentValue<Color>, limit: ArgumentValue<Int>): String =
        "profile=${describeArgumentValue(profile)} color=${describeArgumentValue(color)} limit=${describeArgumentValue(limit)}"

    fun writeOnly(input: WriteOnlyProfileInput): String = input.nicknameState()

    fun writeOnlyNested(input: WriteOnlyProfileInput): String = input.addressState()

    fun mutableCollections(tags: MutableList<String>, unique: Set<String>): String {
        tags.add("added")
        return "${tags.javaClass.simpleName} $tags ${unique.javaClass.simpleName} $unique"
    }

    fun weigh(item: WeightInput, extra: Float?, exact: Float): String =
        "${item.name} ${item.grams} ${className(item.grams)} ${item.ratio} ${className(item.ratio)} ${item.count} | " +
            "$extra ${className(extra)} | $exact ${className(exact)}"

    fun mixedConstructor(input: MixedInput): String = input.describe()

    fun distance(point: ScaledPoint): Double = kotlin.math.sqrt(point.x * point.x + point.y * point.y)

    fun tree(root: TreeInput): String = showTree(root)

    fun shop(): Shop = Shop("Main")

    fun graphNodeFirst(root: GraphNode, edge: GraphEdge?): String = "${show(root)} | ${show(edge)}"

    fun graphEdgeFirst(edge: ReverseEdge?, root: ReverseNode): String = "${show(root)} | ${show(edge)}"

    private fun describe(selection: PriceSelection?): String =
        selection?.let { "PriceSelection:${it.country}${it.currency?.let { currency -> "/$currency" } ?: ""}" } ?: "null"

    private fun className(value: Any?): String = value?.javaClass?.simpleName ?: "null"

    private fun showTree(node: TreeInput): String =
        if (node.children.isNullOrEmpty()) node.value.toString()
        else "${node.value}(${node.children!!.joinToString(",") { showTree(it) }})"

    private fun show(node: GraphNode?): String = when {
        node == null -> "null"
        node.edges.isNullOrEmpty() -> node.name
        else -> "${node.name}[${node.edges!!.joinToString(",") { show(it) }}]"
    }

    private fun show(edge: GraphEdge?): String = when {
        edge == null -> "null"
        edge.target == null -> edge.weight.toString()
        else -> "${edge.weight}->${show(edge.target)}"
    }

    private fun show(node: ReverseNode?): String = when {
        node == null -> "null"
        node.edges.isNullOrEmpty() -> node.name
        else -> "${node.name}[${node.edges!!.joinToString(",") { show(it) }}]"
    }

    private fun show(edge: ReverseEdge?): String = when {
        edge == null -> "null"
        edge.target == null -> edge.weight.toString()
        else -> "${edge.weight}->${show(edge.target)}"
    }
}

@Singleton
@GraphQLTypeResolver(Shop::class)
@Requires(property = "tck.scenario", value = "arguments")
class ShopResolvers {
    fun prices(
        shop: Shop,
        @GraphQLArgument("second") second: List<PriceSelection>,
        @GraphQLArgument("first") first: List<PriceSelection>,
        environment: DataFetchingEnvironment,
    ): String {
        val describe: (PriceSelection) -> String = { selection ->
            "PriceSelection:${selection.country}${selection.currency?.let { currency -> "/$currency" } ?: ""}"
        }
        return "${shop.name}: first=${first.joinToString(" ", transform = describe)} " +
            "second=${second.joinToString(" ", transform = describe)}:${environment.fieldDefinition.name}"
    }
}

@Singleton
@Requires(property = "tck.scenario", value = "arguments")
class ScaledPointConverter : TypeConverter<Map<*, *>, ScaledPoint> {
    override fun convert(value: Map<*, *>, targetType: Class<ScaledPoint>, context: ConversionContext): Optional<ScaledPoint> {
        val x = value["x"] as Number
        val y = value["y"] as Number
        return Optional.of(ScaledPoint(x.toDouble() * 10, y.toDouble() * 10))
    }
}

private fun describeArgumentValue(value: ArgumentValue<*>?): String = when {
    value == null -> "unset"
    value.isOmitted -> "omitted"
    value.isNull -> "null"
    else -> "value(${describeArgumentValueValue(value.getRequired())})"
}

private fun describeArgumentValueValue(value: Any?): String = when (value) {
    is Enum<*> -> "${value.name} ${value.javaClass.simpleName}"
    is PresenceProfile -> "{${value.describe()}}"
    is WriteOnlyAddressInput -> "{${value.cityState()} zip=${value.zip}}"
    else -> value.toString()
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "arguments")
class ArgumentsMutations {

    private val total = AtomicInteger()

    fun add(amount: Int): Int = total.addAndGet(amount)

    fun createShared(input: SharedInput): String = input.name

    fun renameShared(input: SharedInput): String = "${input.id}:${input.name}"

    fun createSharedWithPresence(input: SharedArgumentInput): String = input.describe()

    fun renameSharedWithPresence(input: SharedArgumentInput): String = input.describe()

    fun createExcluded(input: ExcludedInput): String = input.name
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "arguments")
class OperationQuery {
    @GraphQLSchemaCoordinate("Query.operationStatus")
    fun operationStatus(id: String): String = "query $id"
}

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "arguments")
class OperationMutation {
    @GraphQLSchemaCoordinate("Mutation.operationStatus")
    fun operationStatus(id: String): String = "mutation $id"
}

// tag::optional-helpers[]
fun describePresence(text: ArgumentValue<String>): String = text.asOptional().map { "present:$it" }.orElse("absent")

fun rememberIfPresent(text: ArgumentValue<String>, seen: MutableList<String>) = text.ifPresent { seen.add(it) }
// end::optional-helpers[]

@GraphQLInput
data class NullablePrimitiveScalarsInput(
    val primitiveLong: Long,
    val boxedLong: Long?,
    val primitiveShort: Short,
    val boxedShort: Short?,
    val bigDecimal: BigDecimal?,
    val bigInteger: BigInteger?,
)

@GraphQLInput
data class NullableStandardScalarsInput(
    val text: String?,
    val primitiveBoolean: Boolean,
    val boxedBoolean: Boolean?,
    val primitiveInt: Int,
    val boxedInt: Int?,
    val primitiveFloat: Float,
    val boxedFloat: Float?,
    val id: String?,
)

@Singleton
@GraphQLRootResolver
@Requires(property = "tck.scenario", value = "extended-scalar-primitives-permissive")
class NullablePrimitiveScalarsQueries {
    fun ping(): String = "pong"

    fun primitiveExtendedArguments(
        primitiveLong: Long, boxedLong: Long?, primitiveShort: Short, boxedShort: Short?,
        bigDecimal: BigDecimal?, bigInteger: BigInteger?,
    ): String = extendedScalars(primitiveLong, boxedLong, primitiveShort, boxedShort, bigDecimal, bigInteger)

    fun primitiveExtendedInput(input: NullablePrimitiveScalarsInput): String = extendedScalars(
        input.primitiveLong, input.boxedLong, input.primitiveShort, input.boxedShort, input.bigDecimal, input.bigInteger,
    )

    fun primitiveStandardArguments(
        text: String?, primitiveBoolean: Boolean, boxedBoolean: Boolean?, primitiveInt: Int,
        boxedInt: Int?, primitiveFloat: Float, boxedFloat: Float?, id: String?,
    ): String = standardScalars(
        text, primitiveBoolean, boxedBoolean, primitiveInt, boxedInt, primitiveFloat, boxedFloat, id,
    )

    fun primitiveStandardInput(input: NullableStandardScalarsInput): String = standardScalars(
        input.text, input.primitiveBoolean, input.boxedBoolean, input.primitiveInt, input.boxedInt,
        input.primitiveFloat, input.boxedFloat, input.id,
    )

    private fun standardScalars(
        text: String?, primitiveBoolean: Boolean, boxedBoolean: Boolean?, primitiveInt: Int,
        boxedInt: Int?, primitiveFloat: Float, boxedFloat: Float?, id: String?,
    ): String = "$text:$primitiveBoolean:$boxedBoolean:$primitiveInt:$boxedInt:$primitiveFloat:$boxedFloat:$id"

    private fun extendedScalars(
        primitiveLong: Long, boxedLong: Long?, primitiveShort: Short, boxedShort: Short?,
        bigDecimal: BigDecimal?, bigInteger: BigInteger?,
    ): String {
        val decimal = bigDecimal?.stripTrailingZeros()?.toPlainString()
        return "$primitiveLong:$boxedLong:$primitiveShort:$boxedShort:$decimal:$bigInteger"
    }
}
