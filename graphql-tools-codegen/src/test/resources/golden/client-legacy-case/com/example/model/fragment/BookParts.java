package com.example.model.fragment;

import com.example.model.type.Genre;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

/**
 * A fragment, shared by every operation that spreads it: it is read from the object of the selection that spreads it.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonIgnoreProperties(
        ignoreUnknown = true
)
public record BookParts(
        @Nullable Genre genre
) {
}
