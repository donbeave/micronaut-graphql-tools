package com.example.resolver;

import com.example.model.SearchFilter;
import com.example.model.State;
import groovy.transform.CompileStatic;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.search.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface SearchQueryResolver extends QueryResolver {
    @Nullable State search(@Nullable SearchFilter filter);
}
