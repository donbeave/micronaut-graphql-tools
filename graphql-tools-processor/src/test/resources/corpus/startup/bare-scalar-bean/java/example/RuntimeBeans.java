package example;

import graphql.Scalars;
import graphql.schema.GraphQLScalarType;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import jakarta.inject.Singleton;

@Factory
public class RuntimeBeans {

    @Bean
    @Singleton
    GraphQLScalarType localDate() {
        return GraphQLScalarType.newScalar().name("LocalDate").coercing(Scalars.GraphQLString.getCoercing()).build();
    }

}
