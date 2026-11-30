package com.example.model.fragment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;

/**
 * A fragment, shared by every operation that spreads it: it is read from the object of the selection that spreads it.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonIgnoreProperties(
        ignoreUnknown = true
)
public record NodeId(
        String __typename,
        String id
) {
}
