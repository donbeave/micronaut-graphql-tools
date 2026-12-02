package example;

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate;
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver;

@GraphQLTypeResolver(Section.class)
public interface SectionResolverContract {
    @GraphQLSchemaCoordinate("Section.summary")
    String contractSummary(Section section);
}
