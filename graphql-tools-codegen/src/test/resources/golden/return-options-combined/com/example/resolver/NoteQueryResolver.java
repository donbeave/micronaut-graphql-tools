package com.example.resolver;

import graphql.schema.DataFetchingEnvironment;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.note.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface NoteQueryResolver extends QueryResolver {
    CompletionStage<Optional<String>> note(DataFetchingEnvironment environment) throws Exception;
}
