package com.example.resolver;

import com.example.model.Book;
import com.example.model.Review;
import graphql.execution.DataFetcherResult;
import graphql.schema.DataFetchingEnvironment;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.TypeResolver;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the type Book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface BookResolver extends TypeResolver<Book> {
    /**
     * Computed by a type contract.
     */
    CompletionStage<String> summary(Book source, DataFetchingEnvironment environment) throws Exception;

    CompletionStage<DataFetcherResult<List<Review>>> reviews(Book source, @Nullable Integer first, DataFetchingEnvironment environment) throws
            Exception;

    CompletionStage<Optional<List<@Nullable Book>>> related(Book source, @Nullable Integer first, DataFetchingEnvironment environment) throws
            Exception;
}
