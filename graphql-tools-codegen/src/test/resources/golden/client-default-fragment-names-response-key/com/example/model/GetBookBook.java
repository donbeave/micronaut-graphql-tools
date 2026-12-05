package com.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.micronaut.serde.annotation.Serdeable;
import javax.annotation.processing.Generated;
import org.jspecify.annotations.Nullable;

@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
public record GetBookBook(
        @JsonProperty("BookDetails") @Nullable BookBookDetails1 bookDetails,
        String id,
        @Nullable BookBookDetailsAuthor1 author
) implements Book, BookDetails, BookBookDetails {
}
