package com.example.resolver;

import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;
import reactor.core.publisher.Mono;

/**
 * The resolver contract of the field Query.version.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface VersionQueryResolver extends QueryResolver {
    Mono<Integer> version();
}
