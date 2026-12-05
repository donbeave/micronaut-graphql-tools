package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType
public interface MemoGraph extends EntryGraph {
    String getTitle();
}
