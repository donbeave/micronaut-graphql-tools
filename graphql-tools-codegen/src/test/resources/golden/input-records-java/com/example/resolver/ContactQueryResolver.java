package com.example.resolver;

import com.example.model.Contact;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.contact.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface ContactQueryResolver extends QueryResolver {
    @Nullable String contact(@Nullable Contact input);
}
