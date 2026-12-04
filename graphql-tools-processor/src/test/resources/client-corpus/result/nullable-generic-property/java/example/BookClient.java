package example;

import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;
import java.util.List;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("query { box { value } }")
    Box<List<Integer>> box();

}
