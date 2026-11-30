package com.example.resolver;

import com.example.model.Book;
import com.example.model.BookInput;
import graphql.schema.DataFetchingEnvironment;
import groovy.transform.CompileStatic;
import io.micronaut.graphql.tools.resolver.MutationResolver;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Mutation.addBook.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface AddBookMutationResolver extends MutationResolver {
    CompletionStage<Book> addBook(BookInput input, DataFetchingEnvironment environment) throws Exception;
}
