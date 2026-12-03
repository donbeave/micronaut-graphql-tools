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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * The codec of a scalar that a client maps to {@code LocalDateTime} and reads as the wall clock of the text: the offset of an
 * offset date-time is dropped, not converted. It is Java in every suite, because the generated sources are Java.
 */
// tag::codec[]
public class WallClockCodec extends ScalarCodec<LocalDateTime> {

    public WallClockCodec() {
        super(LocalDateTime.class);
    }

    @Override
    protected void write(Encoder encoder, LocalDateTime value) throws IOException {
        encoder.encodeString(value.toString());
    }

    @Override
    protected LocalDateTime read(Decoder decoder) throws IOException {
        return LocalDateTime.from(DateTimeFormatter.ISO_DATE_TIME.parse(decoder.decodeString()));
    }
}
// end::codec[]
