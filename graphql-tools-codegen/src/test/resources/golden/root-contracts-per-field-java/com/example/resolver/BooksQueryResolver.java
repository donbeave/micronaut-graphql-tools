package com.example.resolver;

import com.example.model.Book;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.books.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface BooksQueryResolver extends QueryResolver {
    List<Book> books(int first, @Nullable String after, @Nullable List<String> ids, @Nullable List<@Nullable String> tags);
}
