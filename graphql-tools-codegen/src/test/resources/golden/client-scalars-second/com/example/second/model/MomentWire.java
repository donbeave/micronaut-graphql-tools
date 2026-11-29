package com.example.second.model;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.time.Instant;
import javax.annotation.processing.Generated;

/**
 * Reads and writes the scalar {@code Moment} as a JSON number of milliseconds: the class {@code java.time.Instant} in the form {@code EPOCH_MILLIS}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Singleton
public final class MomentWire extends ScalarCodec<Instant> {
    public MomentWire() {
        super(Instant.class);
    }

    @Override
    protected void write(Encoder encoder, Instant value) throws IOException {
        encoder.encodeLong(value.toEpochMilli());
    }

    @Override
    protected Instant read(Decoder decoder) throws IOException {
        return Instant.ofEpochMilli(Long.parseLong(decoder.decodeString()));
    }
}
