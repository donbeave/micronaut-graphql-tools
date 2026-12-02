package example;

import io.micronaut.graphql.tools.annotation.GraphQLType;

@GraphQLType(MemoGraph.class)
public class MemoModel implements MemoGraph {
    public String getTitle() {
        return "Agenda";
    }

    public String getSubtitle() {
        return "draft";
    }
}
