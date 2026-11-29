package com.example.resolver;

import com.example.model.Pet;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.pet.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface PetQueryResolver extends QueryResolver {
    @Nullable Pet pet(String id, @Nullable String fooBar);
}
