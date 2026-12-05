package example;

import jakarta.inject.Singleton;
import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Singleton
@GraphQLTypeResolver(Node.class)
public class NodeResolver {

    @GraphQLSchemaCoordinate("Node.id")
    public String id(Node node) {
        return Base64.getEncoder().encodeToString(
                ("User:" + node.getId()).getBytes(StandardCharsets.UTF_8));
    }

}
