package com.example.resolver;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;
import reactor.core.publisher.Mono;

/**
 * The resolver contract of the field Query.note.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface NoteQueryResolver extends QueryResolver {
    Mono<@Nullable String> note();
}
