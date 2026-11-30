package com.example.resolver;

import com.example.model.Entity;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.entities.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface EntitiesQueryResolver extends QueryResolver {
    List<Entity> entities();
}
