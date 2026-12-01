// tag::imports[]
import io.micronaut.graphql.tools.gradle.options.Mode
import io.micronaut.graphql.tools.gradle.options.client.ScalarWireForm
// end::imports[]

// tag::long-number[]
graphqlTools {
    codegen {
        mode = Mode.CLIENT
        scalars {
            register("Long") {
                type = "java.lang.Long"
                wireForm = ScalarWireForm.NUMBER
            }
        }
    }
}
// end::long-number[]
