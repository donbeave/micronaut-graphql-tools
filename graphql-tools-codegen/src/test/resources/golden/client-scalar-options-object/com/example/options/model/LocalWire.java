package com.example.options.model;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import javax.annotation.processing.Generated;

/**
 * Reads and writes the scalar {@code Local} as a JSON string: the class {@code java.time.LocalDateTime} in the form {@code STRING}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Singleton
public final class LocalWire extends ScalarCodec<LocalDateTime> {
    public LocalWire() {
        super(LocalDateTime.class);
    }

    @Override
    protected void write(Encoder encoder, LocalDateTime value) throws IOException {
        encoder.encodeString(DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(value));
    }

    @Override
    protected LocalDateTime read(Decoder decoder) throws IOException {
        TemporalAccessor parsed = DateTimeFormatter.ISO_DATE_TIME.parseBest(decoder.decodeString(), OffsetDateTime::from, LocalDateTime::from);
        return parsed instanceof OffsetDateTime offset ? offset.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime() : (LocalDateTime) parsed;
    }
}
