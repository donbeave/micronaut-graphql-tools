package com.example.model.fragment;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micronaut.serde.annotation.Serdeable;
import java.util.List;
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
public record RepeatedOwners(
        RepeatedOwners. @Nullable Owner owner,
        List<RepeatedOwners.Item> items,
        List<RepeatedOwners.Node> nodes,
        RepeatedOwners. @Nullable Lead lead
) {
    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Owner(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Item(
            String __typename,
            @Nullable Owner1 owner,
            List<Tag> tags
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Owner1(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Tag(
            String __typename,
            String label,
            @Nullable Owner2 owner
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Owner2(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Node(
            String __typename,
            @Nullable Owner3 owner
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Owner3(
            String __typename,
            String name
    ) {
    }

    @Generated("io.micronaut.graphql.tools.codegen")
    @Serdeable
    @JsonIgnoreProperties(
            ignoreUnknown = true
    )
    public record Lead(
            String __typename,
            String name
    ) {
    }
}
