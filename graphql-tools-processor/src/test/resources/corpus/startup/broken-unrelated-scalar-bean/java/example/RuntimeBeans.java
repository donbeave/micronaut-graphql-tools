package example;

import graphql.schema.GraphQLScalarType;
import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import jakarta.inject.Singleton;

@Factory
public class RuntimeBeans {

    @Bean
    @Singleton
    GraphQLScalarType unrelated() {
        throw new IllegalStateException("broken scalar bean");
    }

}
