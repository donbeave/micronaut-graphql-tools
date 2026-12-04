package example;

import groovy.lang.GString;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("query Text { text }")
    GString text();

    @GraphQLOperation("query Book { book { title } }")
    Book book();

    record Book(GString title) {
    }
}
