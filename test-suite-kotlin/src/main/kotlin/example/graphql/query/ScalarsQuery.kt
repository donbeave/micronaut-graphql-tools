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
package example.graphql.query

import io.micronaut.core.annotation.Introspected
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton
import java.time.Instant
import java.util.Locale

@Singleton
@GraphQLRootResolver
class ScalarsQuery {

    fun echoInstant(at: Instant): Instant = at.plusSeconds(60)

    fun echoJson(data: Any?): Any? = data

    fun echoLocale(@GraphQLArgument("tag") tag: Locale): Locale = tag

    fun echoLocales(@GraphQLArgument("tags") tags: List<Locale>): List<Locale> = tags

    fun echoLong(value: Long): Long = value

    fun echoBookFormat(input: BookFormatInput): BookFormat = BookFormat.valueOf(input.format)

    @GraphQLInput
    data class BookFormatInput(val format: String)

    @Introspected
    enum class BookFormat {
        PRINT,
        DIGITAL,
    }
}
