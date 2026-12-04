package example

import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer
import jakarta.inject.Singleton

@Factory
class NodeDictionary {
    @Bean
    @Singleton
    fun nodeTypes(): GraphQLSchemaMappingDictionaryCustomizer =
        GraphQLSchemaMappingDictionaryCustomizer { dictionary ->
            dictionary.registerType("User", User::class.java)
        }
}
