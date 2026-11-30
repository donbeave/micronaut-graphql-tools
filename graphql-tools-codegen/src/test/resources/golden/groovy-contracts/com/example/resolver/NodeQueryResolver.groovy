package com.example.resolver;

import com.example.model.Node;
import graphql.schema.DataFetchingEnvironment;
import groovy.transform.CompileStatic;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.node.
 */
@Generated("io.micronaut.graphql.tools.codegen")
@CompileStatic
public interface NodeQueryResolver extends QueryResolver {
    CompletionStage<Optional<Node>> node(String id, DataFetchingEnvironment environment) throws Exception;
}
