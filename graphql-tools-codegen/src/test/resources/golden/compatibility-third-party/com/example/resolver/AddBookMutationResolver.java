package com.example.resolver;

import com.example.model.Book;
import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.resolver.MutationResolver;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Mutation.addBook.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface AddBookMutationResolver extends MutationResolver {
    CompletionStage<Book> addBook(String title, DataFetchingEnvironment environment) throws Exception;
}
