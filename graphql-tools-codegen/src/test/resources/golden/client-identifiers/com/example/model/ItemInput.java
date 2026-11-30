package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record ItemInput(
        @JsonProperty("case") String case_,
        @JsonProperty("class") InputValue<Integer> class_,
        @JsonProperty("OrderId") InputValue<String> orderId,
        @JsonProperty("ID") InputValue<String> iD
) {
}
