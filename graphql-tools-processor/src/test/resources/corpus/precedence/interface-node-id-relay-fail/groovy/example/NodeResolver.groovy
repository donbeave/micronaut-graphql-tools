package example

import jakarta.inject.Singleton
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver
import java.nio.charset.StandardCharsets
import java.util.Base64

@Singleton
@GraphQLTypeResolver(Node)
class NodeResolver {

    @GraphQLSchemaCoordinate('Node.id')
    String id(Node node) {
        return Base64.getEncoder().encodeToString("User:${node.id}".getBytes(StandardCharsets.UTF_8))
    }

}
