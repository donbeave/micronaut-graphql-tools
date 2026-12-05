package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType(name = 'Book')
class Book {
    String id = '1'
    String title = 'title'
}
