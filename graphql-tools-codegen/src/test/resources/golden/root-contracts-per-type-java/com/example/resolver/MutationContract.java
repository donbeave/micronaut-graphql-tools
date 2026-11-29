package com.example.resolver;

import com.example.model.Book;
import com.example.model.BookInput;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.MutationResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the root type Mutation.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface MutationContract extends MutationResolver {
    Book addBook(BookInput input);

    /**
     * @deprecated Use addBook.
     */
    @Deprecated
    @Nullable Book oldAdd(String title);
}
