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

rootProject.name = "Expense Vision"
include(":app")
include(":core:model")
include(":core:database")
include(":core:ocr")
include(":core:designsystem")
include(":feature:scan")
include(":feature:receipts")
include(":core:settings")
include(":feature:settings")
include(":feature:home")
include(":feature:analytics")
include(":feature:details")
