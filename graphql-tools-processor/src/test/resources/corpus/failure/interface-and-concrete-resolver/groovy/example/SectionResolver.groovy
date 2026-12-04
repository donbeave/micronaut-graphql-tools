package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Section)
class SectionResolver {
    String summary(Section section) { "section ${section.title}" }
}
