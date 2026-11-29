package com.example.first.model;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;
import jakarta.inject.Singleton;
import java.io.IOException;
import javax.annotation.processing.Generated;

/**
 * Reads and writes the scalar {@code Big} as a JSON number, or a JSON string when a JavaScript number cannot hold the value: the class {@code java.lang.Long} in the form {@code NUMBER_OR_STRING}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Singleton
public final class BigWire extends ScalarCodec<Long> {
    public BigWire() {
        super(Long.class);
    }

    @Override
    protected void write(Encoder encoder, Long value) throws IOException {
        if (value >= -9007199254740991L && value <= 9007199254740991L) {
            encoder.encodeLong(value);
        } else {
            encoder.encodeString(value.toString());
        }
    }

    @Override
    protected Long read(Decoder decoder) throws IOException {
        return Long.valueOf(decoder.decodeString());
    }
}
