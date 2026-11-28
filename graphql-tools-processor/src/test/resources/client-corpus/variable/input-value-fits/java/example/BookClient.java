package example;

import io.micronaut.graphql.tools.client.InputValue;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("query Book($id: ID!) { book(id: $id) { title } }")
    Object book(String id);

    @GraphQLOperation("query Books($genre: Genre, $limit: Int, $ids: [ID!], $first: Int! = 10) { books(genre: $genre, limit: $limit, ids: $ids, first: $first) { title } }")
    Object books(InputValue<Genre> genre, InputValue<Integer> limit, InputValue<java.util.List<String>> ids, InputValue<Integer> first);

    @GraphQLOperation("query Search($filter: BookFilter!) { search(filter: $filter) { title } }")
    Object search(BookFilter filter);

}
