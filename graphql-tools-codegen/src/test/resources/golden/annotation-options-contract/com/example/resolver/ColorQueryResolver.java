package com.example.resolver;

import com.example.Audited;
import com.example.Limit;
import com.example.model.Color;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.color.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@Audited
@Limit(
        max = 10,
        names = {"a", "b"}
)
public interface ColorQueryResolver extends QueryResolver {
    @Nullable Color color();
}
