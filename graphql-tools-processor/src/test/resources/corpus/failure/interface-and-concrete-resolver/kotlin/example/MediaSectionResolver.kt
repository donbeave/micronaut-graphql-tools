package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(MediaSection::class)
class MediaSectionResolver {
    fun summary(section: MediaSection): String = "media ${section.title}"
}
