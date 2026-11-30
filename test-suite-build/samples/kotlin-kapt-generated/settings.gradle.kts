pluginManagement {
    repositories {
        maven(url = providers.gradleProperty("graphqlToolsRepository").get())
        gradlePluginPortal()
        mavenCentral()
    }
    plugins {
        id("io.micronaut.library") version providers.gradleProperty("micronautGradlePluginVersion").get()
        id("org.jetbrains.kotlin.jvm") version providers.gradleProperty("kotlinVersion").get()
        id("org.jetbrains.kotlin.kapt") version providers.gradleProperty("kotlinVersion").get()
        id("io.micronaut.graphql.tools") version providers.gradleProperty("graphqlToolsVersion").get()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven(url = providers.gradleProperty("graphqlToolsRepository").get())
    }
}

buildCache {
    local {
        providers.gradleProperty("sampleBuildCache").orNull?.let { directory = file(it) }
    }
}

rootProject.name = "kotlin-kapt-generated"
