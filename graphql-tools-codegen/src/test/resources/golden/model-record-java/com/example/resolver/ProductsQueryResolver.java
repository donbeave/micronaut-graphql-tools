package com.example.resolver;

import com.example.model.Product;
import io.micronaut.graphql.tools.resolver.QueryResolver;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the field Query.products.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface ProductsQueryResolver extends QueryResolver {
    List<Product> products();
}
