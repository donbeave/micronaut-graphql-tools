package example;

import io.micronaut.graphql.tools.annotation.GraphQLRootResolver;
import jakarta.inject.Singleton;

@Singleton
@GraphQLRootResolver
public final class BookQuery {
    public Book book(String id) {
        Book book = new Book();
        book.setId(id);
        book.setTitle("Title " + id);
        return book;
    }

    public Author author() {
        Author author = new Author();
        author.setName("Jane");
        return author;
    }
}
