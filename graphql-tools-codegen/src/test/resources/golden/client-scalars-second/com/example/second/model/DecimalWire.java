package com.example.second.model;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;

/**
 * Reads and writes the scalar {@code Decimal} as a JSON number: the class {@code java.math.BigDecimal} in the form {@code NUMBER}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Singleton
public final class DecimalWire extends ScalarCodec<BigDecimal> {
    public DecimalWire() {
        super(BigDecimal.class);
    }

    @Override
    protected void write(Encoder encoder, BigDecimal value) throws IOException {
        encoder.encodeBigDecimal(value);
    }

    @Override
    protected BigDecimal read(Decoder decoder) throws IOException {
        return new BigDecimal(decoder.decodeString());
    }
}
