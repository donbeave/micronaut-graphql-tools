package example

import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer
import jakarta.inject.Singleton

@Factory
class MemoDictionary {
    @Bean
    @Singleton
    GraphQLSchemaMappingDictionaryCustomizer memoType() {
        { dictionary -> dictionary.registerType('Memo', MemoGraph) } as GraphQLSchemaMappingDictionaryCustomizer
    }
}
