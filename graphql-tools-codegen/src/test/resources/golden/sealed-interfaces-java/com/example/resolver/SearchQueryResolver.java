package com.example.resolver;

import com.example.model.SearchResult;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.search.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface SearchQueryResolver extends QueryResolver {
    List<SearchResult> search();
}
