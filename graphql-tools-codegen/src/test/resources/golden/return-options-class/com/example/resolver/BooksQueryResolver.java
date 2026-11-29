package com.example.resolver;

import com.example.model.Book;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import javax.annotation.processing.Generated;
import reactor.core.publisher.Mono;

/**
 * The resolver contract of the field Query.books.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface BooksQueryResolver extends QueryResolver {
    Mono<List<Book>> books(@Nullable Integer first);
}
