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
package example.graphql.query;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.graphql.tools.annotation.GraphQLArgument;
import io.micronaut.graphql.tools.annotation.GraphQLInput;
import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Singleton
@GraphQLRootResolver
public class ScalarsQuery {

    public Instant echoInstant(Instant at) {
        return at.plusSeconds(60);
    }

    public Object echoJson(Object data) {
        return data;
    }

    public Locale echoLocale(@GraphQLArgument("tag") Locale tag) {
        return tag;
    }

    public List<Locale> echoLocales(@GraphQLArgument("tags") List<Locale> tags) {
        return tags;
    }

    public Long echoLong(Long value) {
        return value;
    }

    public BookFormat echoBookFormat(BookFormatInput input) {
        return BookFormat.valueOf(input.format());
    }

    @GraphQLInput
    public record BookFormatInput(String format) {
    }

    @Introspected
    public enum BookFormat {
        PRINT,
        DIGITAL
    }

}
