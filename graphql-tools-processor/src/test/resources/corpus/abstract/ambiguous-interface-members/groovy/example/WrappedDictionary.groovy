package example

import groovy.transform.CompileStatic
import io.micronaut.context.annotation.Bean
import io.micronaut.context.annotation.Factory
import io.micronaut.graphql.tools.customizer.GraphQLSchemaMappingDictionaryCustomizer
import jakarta.inject.Singleton

@CompileStatic
@Factory
class WrappedDictionary {
    @Bean
    @Singleton
    GraphQLSchemaMappingDictionaryCustomizer members() {
        return { dictionary -> dictionary.registerType('Boxed', Boxed).registerType('Bagged', Bagged) } as GraphQLSchemaMappingDictionaryCustomizer
    }
}
