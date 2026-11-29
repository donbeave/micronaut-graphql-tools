package com.example.resolver;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.ratio.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface RatioQueryResolver extends QueryResolver {
    @Nullable Double ratio(@Nullable Double scale, boolean strict);
}
