package com.example;

import com.example.model.BookInput;
import com.example.model.Genre;
import com.example.model.LibraryBooksQuery;
import com.example.model.LibraryCreateBookMutation;
import com.example.model.LibraryNodeQuery;
import io.micronaut.graphql.tools.client.InputValue;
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
     * Runs the mutation {@code LibraryCreateBook}.
     */
    @GraphQLOperation(
            value = LibraryCreateBookMutation.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    LibraryCreateBookMutation.Data libraryCreateBook(BookInput input);

    /**
     * Runs the query {@code LibraryNode}.
     */
    @GraphQLOperation(
            value = LibraryNodeQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    LibraryNodeQuery.Data libraryNode(String id);

    /**
     * Runs the query {@code LibraryBooks}.
     */
    @GraphQLOperation(
            value = LibraryBooksQuery.DOCUMENT,
            payload = GraphQLOperation.Payload.DATA
    )
    LibraryBooksQuery.Data libraryBooks(InputValue<Genre> genre);
}
