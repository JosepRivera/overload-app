@file:Suppress("UnstableApiUsage")
// Gradle still marks dependencyResolutionManagement / RepositoriesMode as @Incubating,
// yet this is the block the Android Studio template generates and the documented
// way to centralise repositories. Nothing to fix here, so silence the noise.

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Overload App"
include(":app")
