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
package example.codegen;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;

import java.io.IOException;
import java.util.Locale;

/**
 * The codec of the scalar {@code Locale} of the legacy-style client: a locale is its IETF language tag on the wire. It is Java in every
 * suite, because the generated sources are Java and are compiled before Kotlin and Groovy code.
 */
// tag::codec[]
public class LocaleTagCodec extends ScalarCodec<Locale> {

    public LocaleTagCodec() {
        super(Locale.class);
    }

    @Override
    protected void write(Encoder encoder, Locale value) throws IOException {
        encoder.encodeString(value.toLanguageTag());
    }

    @Override
    protected Locale read(Decoder decoder) throws IOException {
        return Locale.forLanguageTag(decoder.decodeString());
    }
}
// end::codec[]
