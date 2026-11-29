package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;

/**
 * The variables of the operation {@code Find}.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record FindVariables(
        @JsonProperty("case") InputValue<Integer> case_,
        @JsonProperty("OrderId") InputValue<String> orderId
) {
}
