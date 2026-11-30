package com.example.model.type;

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
        using = Genre.Fallback.class
)
public enum Genre {

    FICTION("FICTION"),
    POETRY("POETRY"),
    /**
     * A value that this client does not know, such as one that the schema added after the code was generated.
     */
    @JsonEnumDefaultValue
    $UNKNOWN("$UNKNOWN");

    private final String rawValue;

    Genre(String rawValue) {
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
    public static Genre safeValueOf(String rawValue) {
        for (Genre constant : values()) {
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
    static final class Fallback implements Deserializer<Genre> {
        @Override
        public Genre deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Genre> type) throws IOException {
            return safeValueOf(decoder.decodeString());
        }
    }
}
