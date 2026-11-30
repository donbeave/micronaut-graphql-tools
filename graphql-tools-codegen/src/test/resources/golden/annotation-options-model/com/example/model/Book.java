package com.example.model;

import com.example.Audited;
import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
@Audited
public record Book(
        String id,
        String title
) {
}
