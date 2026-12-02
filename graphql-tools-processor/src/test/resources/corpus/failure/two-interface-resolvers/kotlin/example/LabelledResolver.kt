package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Labelled::class)
class LabelledResolver {
    fun label(labelled: Labelled): String = "labelled"
}
