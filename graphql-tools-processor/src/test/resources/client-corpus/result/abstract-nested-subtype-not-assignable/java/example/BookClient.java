package example;

import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("query Search($term: String!) { search(term: $term) { ... on Book { title pages } } }")
    java.util.List<Results.Hit> search(String term);

}
