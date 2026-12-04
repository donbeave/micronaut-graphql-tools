package example;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import io.micronaut.graphql.tools.client.annotation.GraphQLClient;
import io.micronaut.graphql.tools.client.annotation.GraphQLOperation;

@GraphQLClient(schema = "books")
public interface BookClient {

    @GraphQLOperation("AbstractBook")
    AbstractBook abstractBook();

    @GraphQLOperation("ConcreteUnionBranch")
    java.util.List<ConcreteUnionResult> concreteUnionBranch();

    @GraphQLOperation("Fallback")
    java.util.List<OwnNameHit> fallback();

    @GraphQLOperation("Node")
    NodeHit node();

    @GraphQLOperation("ScalarTypename")
    java.util.List<String> scalarTypename();

    @GraphQLOperation("Wrapper")
    java.util.List<WrapperHit> wrapper();

    @GraphQLOperation("WrongDefault")
    java.util.List<WrongDefaultHit> wrongDefault();

    @GraphQLOperation("WrongNames")
    java.util.List<WrongNamesHit> wrongNames();

    @GraphQLOperation("WrongSubtype")
    java.util.List<WrongSubtypeHit> wrongSubtype();
}

abstract class AbstractBook {
    private String title;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}

record ConcreteUnionResult(String title) {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = OwnNameOther.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = OwnNameBook.class, name = "Book"),
        @JsonSubTypes.Type(value = OwnNameMagazine.class, name = "Magazine")
})
interface OwnNameHit {
}

record OwnNameBook(String title) implements OwnNameHit {
}

record OwnNameMagazine(int issue) implements OwnNameHit {
}

@JsonTypeName("Other")
record OwnNameOther() implements OwnNameHit {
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

record MagazineNodeResult(int issue) implements NodeHit {
}

record NodeOther(String id) implements NodeHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT, property = "__typename",
        defaultImpl = WrapperOther.class)
@JsonSubTypes(@JsonSubTypes.Type(value = WrapperBook.class, name = "Book"))
interface WrapperHit {
}

record WrapperBook(String title) implements WrapperHit {
}

record WrapperOther() implements WrapperHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = UnrelatedDefault.class)
@JsonSubTypes(@JsonSubTypes.Type(value = WrongDefaultBook.class, name = "Book"))
interface WrongDefaultHit {
}

record WrongDefaultBook(String title) implements WrongDefaultHit {
}

record UnrelatedDefault() {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = WrongNamesOther.class)
@JsonSubTypes(@JsonSubTypes.Type(value = WrongNamesBook.class, names = {"Novel"}))
interface WrongNamesHit {
}

record WrongNamesBook(String title) implements WrongNamesHit {
}

record WrongNamesOther() implements WrongNamesHit {
}

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "__typename", defaultImpl = WrongSubtypeOther.class)
@JsonSubTypes(@JsonSubTypes.Type(value = UnrelatedBook.class, name = "Book"))
interface WrongSubtypeHit {
}

record UnrelatedBook(String title) {
}

record WrongSubtypeOther() implements WrongSubtypeHit {
}
