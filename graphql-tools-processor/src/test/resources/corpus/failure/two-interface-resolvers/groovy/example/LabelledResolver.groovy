package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Labelled)
class LabelledResolver {
    String label(Labelled labelled) { 'labelled' }
}
