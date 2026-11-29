package com.example.model;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import io.micronaut.core.type.Argument;
import io.micronaut.serde.Decoder;
import io.micronaut.serde.Deserializer;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.inject.Singleton;
import java.io.IOException;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable.Serializable
@Serdeable.Deserializable(
        using = ValidationErrorCode.Fallback.class
)
public enum ValidationErrorCode {

    BLANK("BLANK"),
    TOO_LONG("TOO_LONG"),
    /**
     * A value that this client does not know, such as one that the schema added after the code was generated.
     */
    @JsonEnumDefaultValue
    $UNKNOWN("$UNKNOWN");

    private final String rawValue;

    ValidationErrorCode(String rawValue) {
        this.rawValue = rawValue;
    }

    /**
     * The value as the schema spells it.
     */
    public String rawValue() {
        return rawValue;
    }

    /**
     * The constant of a value as the schema spells it, or {@link #$UNKNOWN} for a value that this client does not know.
     */
    public static ValidationErrorCode safeValueOf(String rawValue) {
        for (ValidationErrorCode constant : values()) {
            if (constant != $UNKNOWN && constant.rawValue.equals(rawValue)) {
                return constant;
            }
        }
        return $UNKNOWN;
    }

    /**
     * Reads a name that no constant has as {@link #$UNKNOWN}.
     */
    @Singleton
    static final class Fallback implements Deserializer<ValidationErrorCode> {
        @Override
        public ValidationErrorCode deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super ValidationErrorCode> type)
                throws IOException {
            return safeValueOf(decoder.decodeString());
        }
    }
}
