package com.example.model;

import com.example.Secured;
import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public record BookInput(
        @Secured("A") String title
) {
}
