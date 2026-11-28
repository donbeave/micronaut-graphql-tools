package example;

import io.micronaut.graphql.tools.client.InputValue;

import java.util.List;

public record BookFilter(InputValue<String> title, InputValue<List<String>> tags, InputValue<Genre> genre, int limit, InputValue<BookFilter> nested) {
}
