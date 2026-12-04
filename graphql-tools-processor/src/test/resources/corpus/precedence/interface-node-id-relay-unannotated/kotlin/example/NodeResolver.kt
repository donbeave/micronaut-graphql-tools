package example

import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import jakarta.inject.Singleton
import java.nio.charset.StandardCharsets
import java.util.Base64

@Singleton
@GraphQLTypeResolver(Node::class)
class NodeResolver {
    fun id(node: Node): String =
        Base64.getEncoder().encodeToString("User:${node.id}".toByteArray(StandardCharsets.UTF_8))
}
