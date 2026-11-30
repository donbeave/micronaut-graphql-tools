package com.example.resolver;

import com.example.model.Book;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface BookQueryResolver extends QueryResolver {
    @Nullable Book book(String id);
}
