package com.example.resolver;

import com.example.model.Book;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.MutationResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Mutation.oldAdd.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface OldAddMutationResolver extends MutationResolver {
    /**
     * @deprecated Use addBook.
     */
    @Deprecated
    @Nullable Book oldAdd(String title);
}
