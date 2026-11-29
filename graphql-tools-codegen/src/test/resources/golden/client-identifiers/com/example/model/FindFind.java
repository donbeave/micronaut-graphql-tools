package com.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
public record FindFind(
        @JsonProperty("case") String case_,
        @JsonProperty("class") @Nullable Integer class_,
        @JsonProperty("default") @Nullable Boolean default_,
        @JsonProperty("OrderId") String orderId,
        @JsonProperty("ID") @Nullable String iD,
        @Nullable String label
) {
}
