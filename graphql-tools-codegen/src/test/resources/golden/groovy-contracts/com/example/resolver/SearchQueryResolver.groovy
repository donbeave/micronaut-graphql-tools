package com.example.resolver;

import com.example.model.SearchResult;
import graphql.schema.DataFetchingEnvironment;
import groovy.transform.CompileStatic;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.search.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface SearchQueryResolver extends QueryResolver {
    CompletionStage<List<SearchResult>> search(String text, DataFetchingEnvironment environment) throws Exception;
}
