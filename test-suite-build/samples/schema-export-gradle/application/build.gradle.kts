plugins {
    id("io.micronaut.library")
    id("io.micronaut.graphql.tools")
}

val graphqlToolsVersion = providers.gradleProperty("graphqlToolsVersion").get()

micronaut {
    version.set(providers.gradleProperty("micronautPlatformVersion"))
    processing {
        incremental(true)
        annotations("example.*")
    }
}

dependencies {
    val micronautPlatform = platform("io.micronaut.platform:micronaut-platform:${providers.gradleProperty("micronautPlatformVersion").get()}")
    val graphqlToolsBom = platform("io.micronaut.graphql.tools:micronaut-graphql-tools-bom:$graphqlToolsVersion")
    implementation(micronautPlatform)
    implementation(graphqlToolsBom)
    annotationProcessor(micronautPlatform)
    annotationProcessor(graphqlToolsBom)
    implementation("io.micronaut.graphql.tools:micronaut-graphql-tools")
    implementation("io.micronaut.serde:micronaut-serde-jackson")
    annotationProcessor("io.micronaut:micronaut-inject-java")
    annotationProcessor("io.micronaut.graphql.tools:micronaut-graphql-tools-processor")
    annotationProcessor("io.micronaut.serde:micronaut-serde-processor")
}
