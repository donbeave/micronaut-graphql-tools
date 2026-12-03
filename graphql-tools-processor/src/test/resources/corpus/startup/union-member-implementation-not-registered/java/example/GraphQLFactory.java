package example;

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer;
import jakarta.inject.Singleton;

@Factory
public class GraphQLFactory {

    @Bean
    @Singleton
    GraphQLSchemaMappingDictionaryCustomizer schemaMappingDictionaryCustomizer() {
        return dictionary -> dictionary.registerType("SecurityError", SecurityError.class);
    }
}
