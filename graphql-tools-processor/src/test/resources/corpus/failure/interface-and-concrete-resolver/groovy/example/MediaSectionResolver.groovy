package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(MediaSection)
class MediaSectionResolver {
    String summary(MediaSection section) { "media ${section.title}" }
}
