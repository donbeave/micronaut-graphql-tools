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
        using = Genre.Fallback.class
)
public enum Genre {

    FICTION,
    SCIENCE,
    /**
     * A value that this client does not know, such as one that the schema added after the code was generated.
     */
    @JsonEnumDefaultValue
    UNKNOWN__;

    /**
     * Reads a name that no constant has as {@link #UNKNOWN__}.
     */
    @Singleton
    static final class Fallback implements Deserializer<Genre> {
        @Override
        public Genre deserialize(Decoder decoder, Deserializer.DecoderContext context, Argument<? super Genre> type) throws IOException {
            String name = decoder.decodeString();
            for (Genre constant : values()) {
                if (constant.name().equals(name)) {
                    return constant;
                }
            }
            return UNKNOWN__;
        }
    }
}
