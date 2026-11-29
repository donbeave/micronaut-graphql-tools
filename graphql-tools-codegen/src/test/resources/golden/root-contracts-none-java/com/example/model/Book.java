package com.example.model;

import io.micronaut.core.annotation.Introspected;
import javax.annotation.processing.Generated;

/**
 * A book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public record Book(
        String id,
        String title
) {
}
