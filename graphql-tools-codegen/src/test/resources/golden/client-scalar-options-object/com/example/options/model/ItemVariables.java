package com.example.options.model;

import com.example.codec.Rgb;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The variables of the operation {@code Item}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record ItemVariables(
        @Serdeable.Serializable(using = ColorWire.class) @Serdeable.Deserializable(using = ColorWire.class) Rgb color,
        InputValue<Object> blob,
        @Serdeable.Serializable(using = ColorWire.class) @Serdeable.Deserializable(using = ColorWire.class) InputValue<List<Rgb>> colors
) {
}
