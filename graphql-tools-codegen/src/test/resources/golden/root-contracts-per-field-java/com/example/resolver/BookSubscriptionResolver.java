package com.example.resolver;

import com.example.model.Book;
import io.micronaut.graphql.tools.resolver.SubscriptionResolver;
import javax.annotation.processing.Generated;
import org.reactivestreams.Publisher;

/**
 * The resolver contract of the field Subscription.book.
 */
@Generated("io.micronaut.graphql.tools.codegen")
public interface BookSubscriptionResolver extends SubscriptionResolver {
    Publisher<Book> book(String id);
}
