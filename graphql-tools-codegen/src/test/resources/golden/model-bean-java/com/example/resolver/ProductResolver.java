package com.example.resolver;

import com.example.model.Product;
import com.example.model.Review;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.TypeResolver;
import java.util.List;
import javax.annotation.processing.Generated;

/**
 * The resolver contract of the type Product.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface ProductResolver extends TypeResolver<Product> {
    /**
     * Has an argument, so a type contract resolves it.
     */
    List<Review> reviews(Product source, @Nullable Integer first);
}
