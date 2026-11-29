package com.example.resolver;

import com.example.model.Book;
import graphql.execution.DataFetcherResult;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.books.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface BooksQueryResolver extends QueryResolver {
    List<DataFetcherResult<Book>> books(@Nullable Integer first);
}
