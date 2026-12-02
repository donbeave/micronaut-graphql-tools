package com.example.codec;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
