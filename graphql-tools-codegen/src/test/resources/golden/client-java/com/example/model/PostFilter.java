package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import java.time.OffsetDateTime;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record PostFilter(
        InputValue<String> text,
        InputValue<Integer> minLikes,
        InputValue<Role> role,
        InputValue<OffsetDateTime> since,
        InputValue<List<String>> tags
) {
}
