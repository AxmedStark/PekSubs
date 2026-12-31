pluginManagement {
    require(file("pek-platform/build-logic").exists()) {
        "The shared code is missing. Run this once: git submodule update --init"
    }
    includeBuild("pek-platform/build-logic")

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
    // The same versions in every Pek app.
    versionCatalogs {
        create("libs") {
            from(files("pek-platform/gradle/libs.versions.toml"))
        }
    }
}

// Lets modules be referenced as projects.core.model instead of project(":core:model"),
// which is typo-proof and navigable from the IDE.
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "PekSubs"

include(":app")

// Core
include(":core:data")
include(":core:database")
include(":core:domain")
include(":core:model")

// Shared with other Pek apps, from the repository pek-platform
apply(from = "pek-platform/modules.settings.gradle.kts")
