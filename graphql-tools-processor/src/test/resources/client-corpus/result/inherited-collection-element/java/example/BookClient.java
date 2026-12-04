package example;

import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

import java.util.ArrayList;

class BaseList<U, E> extends ArrayList<E> {
}

class LabelList extends BaseList<Boolean, String> {
}

class WrongBook {
    public Integer title;
}

class BookList extends BaseList<Boolean, WrongBook> {
}

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("query { labels }")
    LabelList labels();

    @GraphQLOperation("query { books { title } }")
    BookList books();

}
