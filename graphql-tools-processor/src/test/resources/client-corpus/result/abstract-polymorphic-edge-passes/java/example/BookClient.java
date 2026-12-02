package example;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("Property")
    java.util.List<PropertyHit> property();

    @GraphQLOperation("Names")
    java.util.List<NamesHit> names();

    @GraphQLOperation("Book")
    BookDto book();

    @GraphQLOperation("TypeName")
    java.util.List<TypeNameDto> typeName();

    @GraphQLOperation("Node")
    NodeHit node();

    @GraphQLOperation("Fallback")
    java.util.List<FallbackHit> fallback();
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "__typename", defaultImpl = PropertyOther.class)
@JsonSubTypes(@JsonSubTypes.Type(value = PropertyBook.class, name = "Book"))
interface PropertyHit {
}

record PropertyBook(String title) implements PropertyHit {
}

record PropertyOther() implements PropertyHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = NamesOther.class)
@JsonSubTypes(@JsonSubTypes.Type(value = NamesBook.class, names = {"Book", "Novel"}))
interface NamesHit {
}

record NamesBook(String title) implements NamesHit {
}

record NamesOther(String label) implements NamesHit {
}

record BookDto(String title) {
}

record TypeNameDto() {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = NodeOther.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = BookNodeResult.class, name = "BookNode"),
        @JsonSubTypes.Type(value = MagazineNodeResult.class, name = "MagazineNode")
})
interface NodeHit {
}

record BookNodeResult(String id) implements NodeHit {
}

record MagazineNodeResult(String id) implements NodeHit {
}

record NodeOther(String id) implements NodeHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = FallbackOther.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = FallbackBook.class, name = "Book"),
        @JsonSubTypes.Type(value = FallbackMagazine.class, name = "Magazine")
})
interface FallbackHit {
}

record FallbackBook(String title) implements FallbackHit {
}

record FallbackMagazine(int issue) implements FallbackHit {
}

@JsonTypeName("Other")
record FallbackOther(String label) implements FallbackHit {
}
