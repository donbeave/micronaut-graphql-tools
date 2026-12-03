plugins {
    id("org.jetbrains.kotlin.jvm")
    id("com.apollographql.apollo")
}

java {
    sourceCompatibility = JavaVersion.toVersion("21")
    targetCompatibility = JavaVersion.toVersion("21")
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

val apolloKotlinVersion = providers.gradleProperty("apolloKotlinVersion").get()

dependencies {
    implementation("com.apollographql.apollo:apollo-runtime:$apolloKotlinVersion")
}

apollo {
    service("service") {
        packageName.set("example.graphql")
        schemaFiles.from(rootProject.layout.projectDirectory.file("application/build/graphql-schema/introspection.json"))
    }
}

tasks.named("generateServiceApolloSources") {
    dependsOn(":application:exportGraphQLSchema")
}
