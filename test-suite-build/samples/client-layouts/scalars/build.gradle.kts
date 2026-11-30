// tag::imports[]
import io.micronaut.graphql.tools.gradle.options.Mode
// end::imports[]

// tag::scalars[]
graphqlTools {
    codegen {
        mode = Mode.CLIENT
        packageName = "example.books"
        typeMappings.put("Big", "java.lang.Long")
        scalarWireForms.put("Big", "STRING")
    }
}
// end::scalars[]
