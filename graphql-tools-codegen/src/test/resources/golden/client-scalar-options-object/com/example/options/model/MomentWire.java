package com.example.options.model;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import javax.annotation.processing.Generated;

/**
 * Reads and writes the scalar {@code Moment} as a JSON string: the class {@code java.time.Instant} in the form {@code STRING}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Singleton
public final class MomentWire extends ScalarCodec<Instant> {
    public MomentWire() {
        super(Instant.class);
    }

    @Override
    protected void write(Encoder encoder, Instant value) throws IOException {
        encoder.encodeString(value.toString());
    }

    @Override
    protected Instant read(Decoder decoder) throws IOException {
        TemporalAccessor parsed = DateTimeFormatter.ISO_DATE_TIME.parseBest(decoder.decodeString(), OffsetDateTime::from, LocalDateTime::from);
        return parsed instanceof OffsetDateTime offset ? offset.toInstant() : ((LocalDateTime) parsed).toInstant(ZoneOffset.UTC);
    }
}
