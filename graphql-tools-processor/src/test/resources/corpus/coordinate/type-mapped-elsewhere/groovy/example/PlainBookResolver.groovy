package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book)
class PlainBookResolver {
    String summary(Book book) {
        "Summary of $book.title"
    }
}
