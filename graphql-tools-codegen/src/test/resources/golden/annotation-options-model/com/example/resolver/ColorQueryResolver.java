package com.example.resolver;

import com.example.model.Color;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.color.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface ColorQueryResolver extends QueryResolver {
    @Nullable Color color();
}
