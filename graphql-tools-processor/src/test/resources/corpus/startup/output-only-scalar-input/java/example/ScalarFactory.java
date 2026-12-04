package example;

import graphql.scalars.ExtendedScalars;
import graphql.schema.GraphQLScalarType;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.graphql.tools.mapping.GraphQLScalarMapping;
import jakarta.inject.Singleton;

@Factory
public class ScalarFactory {

    @Bean
    @Singleton
    GraphQLScalarMapping count() {
        GraphQLScalarType scalar = GraphQLScalarType.newScalar().name("Count").coercing(ExtendedScalars.GraphQLLong.getCoercing()).build();
        return GraphQLScalarMapping.builder(scalar).outputClasses(Long.class).build();
    }

}
