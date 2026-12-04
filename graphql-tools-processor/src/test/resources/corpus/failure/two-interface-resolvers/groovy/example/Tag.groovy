package example

import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType(name = 'Tag')
class Tag implements Item, Labelled {
    String id = 'tag'
}
