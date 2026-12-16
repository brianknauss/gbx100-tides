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

rootProject.name = "gbx100-tides"

include(":app")
include(":ui")
include(":domain")
include(":provider")
include(":ble")

// Vendored GShockAPI library (git subtree at third_party/gshockapi).
include(":gshockapi")
project(":gshockapi").projectDir = file("third_party/gshockapi/api")
