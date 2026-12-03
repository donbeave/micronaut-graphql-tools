package com.example.first.model;

import io.micronaut.graphql.tools.client.ScalarCodec;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Encoder;
import io.micronaut.serde.exceptions.SerdeException;
import jakarta.inject.Singleton;
import java.io.IOException;
import java.lang.Character;
import java.lang.IllegalArgumentException;
import java.lang.Override;
import java.lang.String;
import java.math.BigDecimal;
import javax.annotation.processing.Generated;

/**
 * Reads and writes the scalar {@code Decimal} as a JSON string: the class {@code java.math.BigDecimal} in the form {@code STRING}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Singleton
public final class DecimalWire extends ScalarCodec<BigDecimal> {
    public DecimalWire() {
        super(BigDecimal.class);
    }

    @Override
    protected void write(Encoder encoder, BigDecimal value) throws IOException {
        encoder.encodeString(checkPlainDigitLimit(value).toPlainString());
    }

    @Override
    protected BigDecimal read(Decoder decoder) throws IOException {
        return checkPlainDigitLimit(new BigDecimal(checkDigitLimit(decoder.decodeString())));
    }

    private static String checkDigitLimit(String value) {
        if (value.length() <= 512) {
            return value;
        }
        int digits = 0;
        for (int i = 0; i < value.length(); i++) {
            if (Character.digit(value.charAt(i), 10) >= 0) {
                if (++digits > 512) {
                    throw new IllegalArgumentException("A numeric scalar value may contain at most 512 decimal digits");
                }
            }
        }
        return value;
    }

    private static BigDecimal checkPlainDigitLimit(BigDecimal value) throws SerdeException {
        long scale = value.scale();
        long digits = value.precision();
        if (scale < 0L && value.signum() != 0) {
            digits -= scale;
        }
        if (scale >= 512L || digits > 512L) {
            throw new SerdeException("The plain representation of java.math.BigDecimal may contain at most 512 decimal digits");
        }
        return value;
    }
}
