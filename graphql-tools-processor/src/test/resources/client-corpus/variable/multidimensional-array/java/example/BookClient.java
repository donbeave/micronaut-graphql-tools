package example;

import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("query Matrix($values: [[String!]!]!) { matrix(values: $values) }")
    Boolean matrix(String[][] values);

    @GraphQLOperation("query WrongMatrix($values: [[String!]!]!) { matrix(values: $values) }")
    Boolean wrongMatrix(Integer[][] values);

}
