package example

import groovy.transform.CompileStatic
import io.micronaut.graphql.tools.annotation.GraphQLType

@GraphQLType
@CompileStatic
interface Boxed extends Wrapped {
}
