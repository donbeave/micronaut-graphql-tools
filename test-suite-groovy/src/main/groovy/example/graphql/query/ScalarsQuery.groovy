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

import groovy.transform.CompileStatic
import example.graphql.type.BookFormat
import io.micronaut.graphql.tools.annotation.GraphQLArgument
import io.micronaut.graphql.tools.annotation.GraphQLInput
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver
import jakarta.inject.Singleton

import java.time.Instant

@CompileStatic
@Singleton
@GraphQLRootResolver
class ScalarsQuery {

    Instant echoInstant(Instant at) {
        at.plusSeconds(60)
    }

    Object echoJson(Object data) {
        data
    }

    Locale echoLocale(@GraphQLArgument("tag") Locale tag) {
        tag
    }

    List<Locale> echoLocales(@GraphQLArgument("tags") List<Locale> tags) {
        tags
    }

    long echoLong(long value) {
        value
    }

    BookFormat echoBookFormat(BookFormatInput input) {
        BookFormat.valueOf(input.format)
    }

    @GraphQLInput
    static class BookFormatInput {
        String format
    }
}
