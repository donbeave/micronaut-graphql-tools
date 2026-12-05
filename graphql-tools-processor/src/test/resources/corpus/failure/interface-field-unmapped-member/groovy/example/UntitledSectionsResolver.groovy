package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Book)
class UntitledSectionsResolver {
    List<IdentifiedSection> sections(Book book) { [] }
}
