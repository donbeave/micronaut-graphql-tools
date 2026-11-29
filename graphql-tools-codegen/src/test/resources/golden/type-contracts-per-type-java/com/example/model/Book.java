package com.example.model;

import io.micronaut.core.annotation.Introspected;
import io.micronaut.core.annotation.Nullable;
import javax.annotation.processing.Generated;

/**
 * A book.
 *
 * @param price The price tag.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Introspected
public record Book(
        String id,
        String title,
        @Nullable Author author,
        @Nullable Double price
) {
}
