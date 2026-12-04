package example;

import groovy.lang.GString;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("query Echo($value: String!) { echo(value: $value) }")
    String echo(GString value);
}
