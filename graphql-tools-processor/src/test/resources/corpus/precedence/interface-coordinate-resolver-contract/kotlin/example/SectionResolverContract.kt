package example

import io.micronaut.graphql.tools.annotation.GraphQLSchemaCoordinate
import io.micronaut.graphql.tools.annotation.GraphQLTypeResolver

@GraphQLTypeResolver(Section::class)
interface SectionResolverContract {
    @GraphQLSchemaCoordinate("Section.summary")
    fun contractSummary(section: Section): String
}
