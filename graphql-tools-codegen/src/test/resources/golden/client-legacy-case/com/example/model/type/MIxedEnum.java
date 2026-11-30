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
        using = MIxedEnum.Fallback.class
)
public enum MIxedEnum {

    ONE("ONE"),
    /**
     * A value that this client does not know, such as one that the schema added after the code was generated.
     */
    @JsonEnumDefaultValue
    $UNKNOWN("$UNKNOWN");

    private final String rawValue;

    MIxedEnum(String rawValue) {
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
    public static MIxedEnum safeValueOf(String rawValue) {
        for (MIxedEnum constant : values()) {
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
    static final class Fallback implements Deserializer<MIxedEnum> {
        @Override
        public MIxedEnum deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super MIxedEnum> type) throws IOException {
            return safeValueOf(decoder.decodeString());
        }
    }
}
