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
import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.context.annotation.Requires
import io.micronaut.core.annotation.Introspected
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
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import java.util.UUID
import java.util.function.Function

@CompileStatic
@Factory
@Requires(property = Tck.SCENARIO_PROPERTY, value = 'scalar-mappings')
class ScalarMappingsScenario {

    @Bean
    @Singleton
    GraphQLScalarMapping mappedDate() {
        GraphQLScalarMapping.of(temporal('MappedDate', LocalDate.&parse, LocalDate.&toString), LocalDate)
    }

    @Bean
    @Singleton
    GraphQLScalarMapping mappedDateTime() {
        GraphQLScalarMapping.of(temporal('MappedDateTime', ScalarMappingsScenario.&parseDateTime,
                { LocalDateTime value -> value.toString() + 'Z' } as Function<LocalDateTime, String>), LocalDateTime)
    }

    @Bean
    @Singleton
    GraphQLScalarMapping mappedMonth() {
        GraphQLScalarMapping.of(temporal('MappedMonth', YearMonth.&parse, YearMonth.&toString), YearMonth)
    }

    @Bean
    @Singleton
    GraphQLScalarMapping mappedJson() {
        GraphQLScalarType type = GraphQLScalarType.newScalar(ExtendedScalars.Json).name('MappedJSON').build()
        GraphQLScalarMapping.builder(type).outputClasses(Object).inputClasses(Object, Map).build()
    }

    @Bean
    @Singleton
    GraphQLScalarMapping mappedAttributes() {
        GraphQLScalarType type = GraphQLScalarType.newScalar(ExtendedScalars.Json).name('MappedAttributes').build()
        GraphQLScalarMapping.builder(type).outputClasses(Map).build()
    }

    @Bean
    @Singleton
    GraphQLScalarMapping mappedCount() {
        GraphQLScalarType type = GraphQLScalarType.newScalar(ExtendedScalars.GraphQLLong).name('Count').build()
        GraphQLScalarMapping.of(type, Long)
    }

    private static LocalDateTime parseDateTime(String value) {
        LocalDateTime.parse(value.endsWith('Z') ? value.substring(0, value.length() - 1) : value)
    }

    private static <T> GraphQLScalarType temporal(String name, Function<String, T> parse, Function<T, String> format) {
        GraphQLScalarType.newScalar().name(name).coercing(new Coercing<Object, String>() {
            @Override
            String serialize(Object value) {
                format.apply((T) value)
            }

            @Override
            Object parseValue(Object value) {
                parse.apply(String.valueOf(value))
            }

            @Override
            Object parseLiteral(Object value) {
                parse.apply(((StringValue) value).value)
            }
        }).build()
    }
}

@CompileStatic
@Singleton
@GraphQLRootResolver
@Requires(property = Tck.SCENARIO_PROPERTY, value = 'scalar-mappings')
class ScalarMappingsQueries {

    ScalarEvent event() {
        new ScalarEvent(LocalDate.of(2026, 12, 24), OffsetDateTime.parse('2026-12-24T10:15:30+01:00'),
                [kind: 'x', tags: ['a']])
    }

    LocalDate echoDate(LocalDate date) { date }

    List<LocalDate> echoDates(List<LocalDate> dates) { dates }

    LocalDateTime echoDateTime(LocalDateTime value) { value }

    OffsetDateTime echoOffset(OffsetDateTime value) { value }

    Instant scalarEchoInstant(Instant value) { value }

    YearMonth echoMonth(@Nullable YearMonth value) { value }

    Duration echoDuration(Duration value) { value }

    Object scalarEchoJson(@Nullable Object data) { data }

    UUID echoUuid(UUID id) { id }

    URL echoUrl(URL url) { url }

    Integer echoCount(Integer count) { count }

    Double echoPrice(Double price) { price }

    String describe(ScalarRange range) {
        "from=${range.from} until=${range.until} month=${range.month} meta.w=${range.meta?.get('w')}"
    }

    MappedEvent mappedEvent() {
        LocalDate date = LocalDate.of(2026, 12, 24)
        new MappedEvent(date, LocalDateTime.of(2026, 12, 24, 10, 15, 30), YearMonth.of(2026, 12),
                [ph: 5.5d, tags: ['a', 'b']], '{"ph":5.5}', [date, LocalDate.of(2027, 1, 1)])
    }

    LocalDate echoMappedDate(LocalDate date) { date }

    String echoMappedDates(List<LocalDate> dates) {
        dates.collect { LocalDate value -> "LocalDate:${value}" }.join(' ')
    }

    LocalDateTime echoMappedDateTime(LocalDateTime value) { value }

    YearMonth echoMappedMonth(@Nullable YearMonth value) { value }

    Map<String, Object> echoMappedJson(Map<String, Object> data) { data }

    Object echoAnyMappedJson(@Nullable Object data) { data }

    String describeMapped(MappedPeriod period) {
        Map<String, Object> meta = (Map<String, Object>) period.meta
        "from=${period.from} (${period.from.class.simpleName}) until=${period.until} (${period.until?.class?.simpleName}) " +
                "month=${period.month} (${period.month?.class?.simpleName}) meta=${meta} " +
                "days=${period.days} (${period.days?.first()?.class?.simpleName})"
    }

    LinkedHashMap<String, Object> attributes() { new LinkedHashMap<>([size: 'XL']) }

    String repeat(long times) { 'x' * (int) times }

    ScalarReading reading() {
        ScalarReading previous = new ScalarReading('ph', 4.0d, [], [:], null)
        new ScalarReading('ph', 5.5d, ['a', 'b'], [max: 9], previous)
    }

    List<Object> readings() { [reading(), 'text', 7, [1, 2]] }

    FloatMeasurement measurement() { new FloatMeasurement(4.5d, 0.25d) }

    double primitiveDouble() { Double.MAX_VALUE }

    Double boxedDouble() { -1.5d }

    CompletionStage<Double> asyncDouble() { CompletableFuture.completedFuture(2.5d) }

    List<Double> doubles() { [1.0d, 2.0d] }

    double scale(double factor, @Nullable Double offset) { factor + offset }

    double width(FloatRange range) { range.max - range.min }
}

@CompileStatic
@GraphQLType
class ScalarEvent {
    LocalDate day
    OffsetDateTime at
    Map<String, Object> payload

    ScalarEvent(LocalDate day, OffsetDateTime at, Map<String, Object> payload) {
        this.day = day
        this.at = at
        this.payload = payload
    }
}

@CompileStatic
@GraphQLInput
class ScalarRange {
    LocalDate from
    LocalDateTime until
    YearMonth month
    Map<String, Object> meta
}

@CompileStatic
@GraphQLType
class MappedEvent {
    LocalDate date
    LocalDateTime createdAt
    YearMonth month
    Map<String, Object> data
    String rawData
    List<LocalDate> dates

    MappedEvent(LocalDate date, LocalDateTime createdAt, YearMonth month, Map<String, Object> data, String rawData, List<LocalDate> dates) {
        this.date = date
        this.createdAt = createdAt
        this.month = month
        this.data = data
        this.rawData = rawData
        this.dates = dates
    }
}

@CompileStatic
@GraphQLInput
class MappedPeriod {
    LocalDate from
    LocalDateTime until
    YearMonth month
    Object meta
    List<LocalDate> days
}

@CompileStatic
@GraphQLType
class FloatMeasurement {
    double value
    Double average

    FloatMeasurement(double value, Double average) {
        this.value = value
        this.average = average
    }
}

@CompileStatic
@GraphQLInput
class FloatRange {
    double min
    Double max
}

@CompileStatic
@Introspected
class ScalarReading {
    String sensor
    double value
    List<String> tags
    Map<String, Integer> limits
    ScalarReading previous

    ScalarReading(String sensor, double value, List<String> tags, Map<String, Integer> limits, ScalarReading previous) {
        this.sensor = sensor
        this.value = value
        this.tags = tags
        this.limits = limits
        this.previous = previous
    }
}
