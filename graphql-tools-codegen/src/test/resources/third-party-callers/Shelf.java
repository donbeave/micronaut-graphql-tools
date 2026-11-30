package com.example.service;

import com.example.model.Book;
import com.example.model.Review;
import com.example.resolver.AddBookMutationResolver;
import com.example.resolver.BookQueryResolver;
import com.example.resolver.BookResolver;
import com.example.resolver.BooksQueryResolver;
import graphql.schema.DataFetchingEnvironment;
import jakarta.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

// tag::shelf[]
@Singleton
public class Shelf implements BookQueryResolver, BooksQueryResolver, AddBookMutationResolver, BookResolver {

    private Book create(String id, String title) {
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setSubtitle(null);
        book.setPages(book.getPages() + 3);
        return book;
    }

    @Override
    public CompletionStage<Book> book(String id, DataFetchingEnvironment environment) throws Exception {
        return CompletableFuture.completedFuture(create(id, "T" + id));
    }

    @Override
    public CompletionStage<List<Book>> books(DataFetchingEnvironment environment) throws Exception {
        List<Book> books = new ArrayList<>();
        books.add(create("1", "A"));
        return CompletableFuture.completedFuture(books);
    }

    @Override
    public CompletionStage<Book> addBook(String title, DataFetchingEnvironment environment) throws Exception {
        return CompletableFuture.completedFuture(create("2", title));
    }

    @Override
    public CompletionStage<List<Review>> reviews(Book source, Integer first, DataFetchingEnvironment environment) throws Exception {
        Review review = new Review();
        review.setStars(5);
        return CompletableFuture.completedFuture(List.of(review));
    }
}
// end::shelf[]
