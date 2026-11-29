package com.example.resolver;

import com.example.model.Book;
import io.micronaut.core.annotation.Nullable;
import io.micronaut.graphql.tools.resolver.SubscriptionResolver;
import javax.annotation.processing.Generated;
import org.reactivestreams.Publisher;

/**
 * The resolver contract of the field Subscription.bookAdded.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface BookAddedSubscriptionResolver extends SubscriptionResolver {
    Publisher<Book> bookAdded(@Nullable String genre);
}
