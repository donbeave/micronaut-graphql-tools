package com.example.resolver;

import com.example.model.Book;
import graphql.execution.DataFetcherResult;
import graphql.schema.DataFetchingEnvironment;
import groovy.transform.CompileStatic;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface BookQueryResolver extends QueryResolver {
    CompletionStage<DataFetcherResult<Optional<Book>>> book(String id, DataFetchingEnvironment environment) throws Exception;
}
