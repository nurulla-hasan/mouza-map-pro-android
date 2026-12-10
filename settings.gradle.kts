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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MouzaMapPro"

include(
    ":app",
    ":core:common",
    ":core:designsystem",
    ":core:network",
    ":core:database",
    ":core:offline",
    ":feature:auth",
    ":feature:subscription",
    ":feature:profile",
    ":feature:broadcast",
    ":feature:surveyor",
    ":feature:calculation",
    ":feature:tool-unit-converter",
    ":feature:tool-inheritance",
    ":feature:tool-bontok",
)
