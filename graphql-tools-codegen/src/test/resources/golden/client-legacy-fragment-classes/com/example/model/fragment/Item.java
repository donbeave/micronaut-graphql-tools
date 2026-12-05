package com.example.model.fragment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micronaut.serde.annotation.Serdeable;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * A fragment, shared by every operation that spreads it: it is read from the object of the selection that spreads it.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonIgnoreProperties(
        ignoreUnknown = true
)
public record Item(
        List<Item.Item1> items
) {
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Item1(
            String __typename,
            String id
    ) {
    }
}
