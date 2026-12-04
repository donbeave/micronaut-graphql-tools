package example;

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer;
import jakarta.inject.Singleton;

@Factory
public class MemoDictionary {
    @Bean
    @Singleton
    GraphQLSchemaMappingDictionaryCustomizer memoType() {
        return dictionary -> dictionary.registerType("Memo", MemoGraph.class);
    }
}
