package com.example.resolver;

import com.example.model.Book;
import io.micronaut.graphql.tools.resolver.TypeResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Book.pages.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface BookPagesResolver extends TypeResolver<Book> {
    int pages(Book _source, int source);
}
