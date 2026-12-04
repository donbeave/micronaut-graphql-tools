package example;

import graphql.Scalars;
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
    GraphQLScalarMapping string() {
        GraphQLScalarType scalar = GraphQLScalarType.newScalar().name("String").coercing(Scalars.GraphQLString.getCoercing()).build();
        return GraphQLScalarMapping.of(scalar, String.class);
    }

    @Bean
    @Singleton
    GraphQLScalarMapping longValue() {
        return GraphQLScalarMapping.of(ExtendedScalars.GraphQLLong, Long.class);
    }

}
