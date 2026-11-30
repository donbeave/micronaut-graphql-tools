package com.example.resolver;

import com.example.model.Book;
import com.example.model.Review;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.TypeResolver;
import java.util.List;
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
    String summary(Book source);

    List<Review> reviews(Book source, @Nullable Integer first);

    @Nullable List<@Nullable Book> related(Book source, @Nullable Integer first);
}
