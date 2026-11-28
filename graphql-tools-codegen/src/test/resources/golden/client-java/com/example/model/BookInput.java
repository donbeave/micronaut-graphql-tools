package com.example.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.serde.annotation.Serdeable;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * What the library needs to add a book.
 *
 * @param title The title of the book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Serdeable
@JsonInclude(JsonInclude.Include.NON_ABSENT)
public record BookInput(
        String title,
        InputValue<String> subtitle,
        InputValue<Integer> pages,
        InputValue<List<String>> tags,
        InputValue<Status> status,
        InputValue<BookInput> nested
) {
}
