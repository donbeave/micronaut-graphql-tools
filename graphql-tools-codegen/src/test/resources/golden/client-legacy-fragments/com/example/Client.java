package com.example;

import com.example.model.FragmentBookQuery;
import com.example.model.FragmentBookTwoQuery;
import com.example.model.FragmentNodeQuery;
import com.example.model.FragmentSearchQuery;
import com.example.model.FragmentShelfQuery;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;
import javax.annotation.processing.Generated;

/**
 * The declarative client of the operations: one method for each operation, which the annotation processor of the client checks against the schema.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@GraphQLClient(
        id = "stub",
        schema = "models"
)
public interface Client {
    /**
     * Runs the query {@code FragmentBook}.
     */
    @GraphQLOperation(
            value = FragmentBookQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FragmentBookQuery.Data fragmentBook(String id);

    /**
     * Runs the query {@code FragmentBookTwo}.
     */
    @GraphQLOperation(
            value = FragmentBookTwoQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FragmentBookTwoQuery.Data fragmentBookTwo(String id);

    /**
     * Runs the query {@code FragmentShelf}.
     */
    @GraphQLOperation(
            value = FragmentShelfQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FragmentShelfQuery.Data fragmentShelf();

    /**
     * Runs the query {@code FragmentSearch}.
     */
    @GraphQLOperation(
            value = FragmentSearchQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FragmentSearchQuery.Data fragmentSearch(String text);

    /**
     * Runs the query {@code FragmentNode}.
     */
    @GraphQLOperation(
            value = FragmentNodeQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FragmentNodeQuery.Data fragmentNode(String id);
}
