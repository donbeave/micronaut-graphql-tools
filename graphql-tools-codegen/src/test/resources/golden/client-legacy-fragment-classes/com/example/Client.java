package com.example;

import com.example.model.FindFoundQuery;
import com.example.model.GetDetailsQuery;
import com.example.model.GetRepeatsQuery;
import com.example.model.GetShelfQuery;
import com.example.model.GetShelvesQuery;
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
     * Runs the query {@code GetShelf}.
     */
    @GraphQLOperation(
            value = GetShelfQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    GetShelfQuery.Data getShelf(String id);

    /**
     * Runs the query {@code GetShelves}.
     */
    @GraphQLOperation(
            value = GetShelvesQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    GetShelvesQuery.Data getShelves();

    /**
     * Runs the query {@code GetDetails}.
     */
    @GraphQLOperation(
            value = GetDetailsQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    GetDetailsQuery.Data getDetails(String id);

    /**
     * Runs the query {@code FindFound}.
     */
    @GraphQLOperation(
            value = FindFoundQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    FindFoundQuery.Data findFound(String text);

    /**
     * Runs the query {@code GetRepeats}.
     */
    @GraphQLOperation(
            value = GetRepeatsQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    GetRepeatsQuery.Data getRepeats(String id);
}
