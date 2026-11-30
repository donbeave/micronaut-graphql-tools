package com.example;

import com.example.model.FindNodeQuery;
import com.example.model.FindSpreadQuery;
import com.example.model.FindTitledQuery;
import com.example.model.GetLibraryQuery;
import com.example.model.SearchQuery;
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
     * Runs the query {@code Search}.
     */
    @GraphQLOperation(
            value = SearchQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    SearchQuery.Data search(String text);

    /**
     * Runs the query {@code FindNode}.
     */
    @GraphQLOperation(
            value = FindNodeQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FindNodeQuery.Data findNode(String id);

    /**
     * Runs the query {@code FindTitled}.
     */
    @GraphQLOperation(
            value = FindTitledQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FindTitledQuery.Data findTitled(String id);

    /**
     * Runs the query {@code GetLibrary}.
     */
    @GraphQLOperation(
            value = GetLibraryQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    GetLibraryQuery.Data getLibrary();

    /**
     * Runs the query {@code FindSpread}.
     */
    @GraphQLOperation(
            value = FindSpreadQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FindSpreadQuery.Data findSpread(String id);
}
