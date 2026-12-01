// tag::imports[]
import io.micronaut.graphql.tools.gradle.options.Mode
import io.micronaut.graphql.tools.gradle.options.client.ClientPackageLayout
import io.micronaut.graphql.tools.gradle.options.client.ClientStyle
import io.micronaut.graphql.tools.gradle.options.client.DuplicateOperations
// end::imports[]

// tag::client-block[]
graphqlTools {
    codegen('legacy') {
        mode = Mode.CLIENT
        packageName = 'example.legacy'
        schemaDirs.setFrom('src/main/graphql/catalog')
        client {
            style = ClientStyle.APOLLO_LEGACY
            packageLayout = ClientPackageLayout.SPLIT
            interfaceName = 'LegacyClient'
            duplicateOperations = DuplicateOperations.DEDUPLICATE
            operations {
                dirs.from('src/main/graphql/ops')
                excludes.add('**/draft/**')
            }
        }
    }
}
// end::client-block[]
