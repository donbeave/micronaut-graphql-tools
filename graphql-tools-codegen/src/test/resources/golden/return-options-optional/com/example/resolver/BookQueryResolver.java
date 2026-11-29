package com.example.resolver;

import com.example.model.Book;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.Optional;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface BookQueryResolver extends QueryResolver {
    Optional<Book> book(String id);
}
