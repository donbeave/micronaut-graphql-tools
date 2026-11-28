package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;

/**
 * The variables of the operation {@code ShelfView}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record ShelfViewVariables(
        String name
) {
}
