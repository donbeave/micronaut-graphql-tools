package com.example.second.model;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.math.BigInteger;
import javax.annotation.processing.Generated;

/**
 * Reads and writes the scalar {@code Big} as a JSON string: the class {@code java.math.BigInteger} in the form {@code STRING}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Singleton
public final class BigWire extends ScalarCodec<BigInteger> {
    public BigWire() {
        super(BigInteger.class);
    }

    @Override
    protected void write(Encoder encoder, BigInteger value) throws IOException {
        encoder.encodeString(value.toString());
    }

    @Override
    protected BigInteger read(Decoder decoder) throws IOException {
        return new BigInteger(decoder.decodeString());
    }
}
