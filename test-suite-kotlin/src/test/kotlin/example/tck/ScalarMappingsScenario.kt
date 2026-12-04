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

import graphql.language.StringValue
import graphql.scalars.ExtendedScalars
import graphql.schema.Coercing
import graphql.schema.GraphQLScalarType
import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Nullable
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import io.micronaut.graphql.tools.annotation.GraphQLType
import io.micronaut.graphql.tools.mapping.GraphQLScalarMapping
import io.micronaut.graphql.tools.tck.Tck
import jakarta.inject.Singleton
import java.net.URL
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.YearMonth
import java.util.LinkedHashMap
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage

/** Fixtures for the shared scalar mapping scenario. */
@Factory
@Requires(property = Tck.SCENARIO_PROPERTY, value = "scalar-mappings")
class ScalarMappingsScenario {

    @Bean
    @Singleton
    fun mappedDate(): GraphQLScalarMapping =
        GraphQLScalarMapping.of(temporal("MappedDate", LocalDate::parse, LocalDate::toString), LocalDate::class.java)

    @Bean
    @Singleton
    fun mappedDateTime(): GraphQLScalarMapping =
        GraphQLScalarMapping.of(
            temporal("MappedDateTime", ::parseDateTime) { "${it}Z" },
            LocalDateTime::class.java
        )

    @Bean
    @Singleton
    fun mappedMonth(): GraphQLScalarMapping =
        GraphQLScalarMapping.of(temporal("MappedMonth", YearMonth::parse, YearMonth::toString), YearMonth::class.java)

    @Bean
    @Singleton
    fun mappedJson(): GraphQLScalarMapping {
        val type = GraphQLScalarType.newScalar(ExtendedScalars.Json).name("MappedJSON").build()
        return GraphQLScalarMapping.builder(type)
            .outputClasses(Any::class.java)
            .inputClasses(Any::class.java, Map::class.java)
            .build()
    }

    @Bean
    @Singleton
    fun mappedAttributes(): GraphQLScalarMapping {
        val type = GraphQLScalarType.newScalar(ExtendedScalars.Json).name("MappedAttributes").build()
        return GraphQLScalarMapping.builder(type).outputClasses(Map::class.java).build()
    }

    @Bean
    @Singleton
    fun mappedCount(): GraphQLScalarMapping {
        val type = GraphQLScalarType.newScalar(ExtendedScalars.GraphQLLong).name("Count").build()
        return GraphQLScalarMapping.of(type, java.lang.Long::class.java)
    }

    private fun parseDateTime(value: String): LocalDateTime =
        LocalDateTime.parse(if (value.endsWith("Z")) value.dropLast(1) else value)

    private fun <T : Any> temporal(name: String, parse: (String) -> T, format: (T) -> String): GraphQLScalarType =
        GraphQLScalarType.newScalar().name(name).coercing(object : Coercing<Any, String> {
            override fun serialize(value: Any): String = format(value as T)

            override fun parseValue(value: Any): Any = parse(value.toString())

            override fun parseLiteral(value: Any): Any = parse(requireNotNull((value as StringValue).value))
        }).build()
}

@Singleton
@GraphQLRootResolver
@Requires(property = Tck.SCENARIO_PROPERTY, value = "scalar-mappings")
class ScalarMappingsQueries {

    fun event(): ScalarEvent = ScalarEvent(
        LocalDate.of(2026, 12, 24),
        OffsetDateTime.parse("2026-12-24T10:15:30+01:00"),
        mapOf("kind" to "x", "tags" to listOf("a"))
    )

    fun echoDate(date: LocalDate): LocalDate = date

    fun echoDates(dates: List<LocalDate>): List<LocalDate> = dates

    fun echoDateTime(value: LocalDateTime): LocalDateTime = value

    fun echoOffset(value: OffsetDateTime): OffsetDateTime = value

    fun scalarEchoInstant(value: Instant): Instant = value

    fun echoMonth(@Nullable value: YearMonth?): YearMonth? = value

    fun echoDuration(value: Duration): Duration = value

    fun scalarEchoJson(@Nullable data: Any?): Any? = data

    fun echoUuid(id: UUID): UUID = id

    fun echoUrl(url: URL): URL = url

    fun echoCount(count: Int): Int = count

    fun echoPrice(price: Double): Double = price

    fun describe(range: ScalarRange): String =
        "from=${range.from} until=${range.until} month=${range.month} meta.w=${range.meta?.get("w")}"

    fun mappedEvent(): MappedEvent {
        val date = LocalDate.of(2026, 12, 24)
        return MappedEvent(
            date,
            LocalDateTime.of(2026, 12, 24, 10, 15, 30),
            YearMonth.of(2026, 12),
            mapOf("ph" to 5.5, "tags" to listOf("a", "b")),
            "{\"ph\":5.5}",
            listOf(date, LocalDate.of(2027, 1, 1))
        )
    }

    fun echoMappedDate(date: LocalDate): LocalDate = date

    fun echoMappedDates(dates: List<LocalDate>): String =
        dates.joinToString(" ") { "LocalDate:$it" }

    fun echoMappedDateTime(value: LocalDateTime): LocalDateTime = value

    fun echoMappedMonth(@Nullable value: YearMonth?): YearMonth? = value

    fun echoMappedJson(data: Map<String, Any?>): Map<String, Any?> = data

    fun echoAnyMappedJson(@Nullable data: Any?): Any? = data

    fun describeMapped(period: MappedPeriod): String {
        val meta = period.meta as Map<*, *>
        return "from=${period.from} (${period.from.javaClass.simpleName}) " +
            "until=${period.until} (${period.until?.javaClass?.simpleName}) " +
            "month=${period.month} (${period.month?.javaClass?.simpleName}) " +
            "meta=[source:${meta["source"]}, weight:${meta["weight"]}] " +
            "days=${period.days} (${period.days?.firstOrNull()?.javaClass?.simpleName})"
    }

    fun attributes(): LinkedHashMap<String, Any> = LinkedHashMap(mapOf("size" to "XL"))

    fun repeat(times: Long): String = "x".repeat(times.toInt())

    // A Kotlin class cannot be serialized by Jackson in a native image (kotlin-reflect has no metadata there, and a Java
    // @Introspected class crashes the KSP run of this module), so the Kotlin fixture returns the same shape as a map.
    fun reading(): Any = linkedMapOf(
        "sensor" to "ph",
        "value" to 5.5,
        "tags" to listOf("a", "b"),
        "limits" to mapOf("max" to 9),
        "previous" to linkedMapOf("sensor" to "ph", "value" to 4.0)
    )

    fun readings(): List<Any> = listOf(reading(), "text", 7, listOf(1, 2))

    fun measurement(): FloatMeasurement = FloatMeasurement(4.5, 0.25)

    fun primitiveDouble(): Double = Double.MAX_VALUE

    fun boxedDouble(): Double? = -1.5

    fun asyncDouble(): CompletionStage<Double> = CompletableFuture.completedFuture(2.5)

    fun doubles(): List<Double> = listOf(1.0, 2.0)

    fun scale(factor: Double, @Nullable offset: Double?): Double = factor + offset!!

    fun width(range: FloatRange): Double = range.max!! - range.min
}

@GraphQLType
data class ScalarEvent(val day: LocalDate, val at: OffsetDateTime, val payload: Map<String, Any?>)

@GraphQLInput
data class ScalarRange(val from: LocalDate, val until: LocalDateTime?, val month: YearMonth?, val meta: Map<String, Any?>?)

@GraphQLType
data class MappedEvent(
    val date: LocalDate,
    val createdAt: LocalDateTime,
    val month: YearMonth,
    val data: Map<String, Any?>,
    val rawData: String,
    val dates: List<LocalDate>
)

@GraphQLInput
data class MappedPeriod(
    val from: LocalDate,
    val until: LocalDateTime?,
    val month: YearMonth?,
    val meta: Any?,
    val days: List<LocalDate>?
)

@GraphQLType
data class FloatMeasurement(val value: Double, val average: Double?)

@GraphQLInput
data class FloatRange(val min: Double, val max: Double?)
