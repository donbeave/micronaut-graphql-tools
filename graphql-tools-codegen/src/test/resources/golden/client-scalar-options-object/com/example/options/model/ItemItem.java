package com.example.options.model;

import com.example.codec.Rgb;
import io.micronaut.serde.annotation.Serdeable;
import java.util.List;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
public record ItemItem(
        @Nullable Object blob,
        @Serdeable.Serializable(using = ColorWire.class) @Serdeable.Deserializable(using = ColorWire.class) Rgb color,
        @Serdeable.Serializable(using = ColorWire.class) @Serdeable.Deserializable(using = ColorWire.class) @Nullable List<Rgb> colors
) {
}
