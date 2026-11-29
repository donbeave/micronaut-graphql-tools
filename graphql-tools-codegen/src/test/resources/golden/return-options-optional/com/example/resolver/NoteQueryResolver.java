package com.example.resolver;

import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.Optional;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.note.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface NoteQueryResolver extends QueryResolver {
    Optional<String> note();
}
