package example;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("Search")
    java.util.List<Hit> search();
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = UninstantiableFallback.class)
@JsonSubTypes(@JsonSubTypes.Type(value = BookHit.class, name = "Book"))
interface Hit {
}

record BookHit() implements Hit {
}

abstract class UninstantiableFallback implements Hit {
}
