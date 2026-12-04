package example;

import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;
import io.micronaut.retry.annotation.Retryable;

@Retryable
@GraphQLClient(schema = "missing")
public interface MissingClient {

    @GraphQLOperation(value = "mutation ($t: String!) { save(title: $t) { id } }", method = GraphQLOperation.Method.GET)
    Object save();

}
