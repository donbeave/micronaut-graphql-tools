package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton

@Singleton
@GraphQLTypeResolver(Item::class)
class ItemResolver {
    fun label(item: Item): String = "resolved " + item.name
}
