package com.example.resolver;

import com.example.model.State;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.current.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface CurrentQueryResolver extends QueryResolver {
    @Nullable State current();
}
