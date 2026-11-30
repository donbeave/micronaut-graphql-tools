// tag::imports[]
import io.micronaut.graphql.tools.gradle.options.Language
// end::imports[]

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.kapt")
    id("io.micronaut.library")
    id("io.micronaut.graphql.tools")
}

val graphqlToolsVersion = providers.gradleProperty("graphqlToolsVersion").get()

java {
    sourceCompatibility = JavaVersion.toVersion("21")
    targetCompatibility = JavaVersion.toVersion("21")
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        javaParameters.set(true)
    }
}

micronaut {
    version.set(providers.gradleProperty("micronautPlatformVersion"))
    processing {
        incremental(true)
        annotations("example.*")
    }
}

// The generated Kotlin sources and the hand-written ones are one source set: KAPT runs the Micronaut processor and the compile-time
// checks over both, and the plugin passes the schema directories to the checks.
dependencies {
    val graphqlToolsBom = platform("io.micronaut.graphql.tools:micronaut-graphql-tools-bom:$graphqlToolsVersion")
    implementation(graphqlToolsBom)
    kapt(graphqlToolsBom)
    kapt("io.micronaut.graphql.tools:micronaut-graphql-tools-processor")
    implementation("org.jetbrains.kotlin:kotlin-stdlib")
}

graphqlTools {
    codegen {
        language = Language.KOTLIN
        packageName = "example.api"
        schemaDirs.setFrom("src/main/resources/graphql")
    }
}
