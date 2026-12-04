package example

import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer
import jakarta.inject.Singleton

@Factory
class WrappedDictionary {
    @Bean
    @Singleton
    fun members(): GraphQLSchemaMappingDictionaryCustomizer =
        GraphQLSchemaMappingDictionaryCustomizer { dictionary ->
            dictionary.registerType("Boxed", Boxed::class.java).registerType("Bagged", Bagged::class.java)
        }
}
