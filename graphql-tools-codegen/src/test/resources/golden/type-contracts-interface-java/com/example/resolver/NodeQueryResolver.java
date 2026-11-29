package com.example.resolver;

import com.example.model.Node;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.node.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface NodeQueryResolver extends QueryResolver {
    @Nullable Node node(String id);
}
