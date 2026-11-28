package example

import io.micronaut.graphql.tools.client.InputValue

data class BookFilter(val title: InputValue<String>, val tags: InputValue<List<String>>, val genre: InputValue<Genre>, val limit: Int, val nested: InputValue<BookFilter>)
