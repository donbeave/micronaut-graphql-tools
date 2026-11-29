package com.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
public record SaveSave(
        @JsonProperty("case") String case_,
        @JsonProperty("OrderId") String orderId
) {
}
