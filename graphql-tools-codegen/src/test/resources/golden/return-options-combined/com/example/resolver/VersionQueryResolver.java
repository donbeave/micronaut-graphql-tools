package com.example.resolver;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.version.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface VersionQueryResolver extends QueryResolver {
    CompletionStage<Integer> version(DataFetchingEnvironment environment) throws Exception;
}
