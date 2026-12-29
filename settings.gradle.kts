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

rootProject.name = "BurpDroid"

include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":core:datastore")
include(":core:network-engine")
include(":domain")
include(":feature:dashboard")
include(":feature:history")
include(":feature:repeater")
include(":feature:matchreplace")
include(":feature:cookieeditor")
include(":feature:intercept")
include(":feature:settings")
include(":feature:decoder")
include(":feature:scope")
include(":feature:intruder")
include(":feature:sequencer")
include(":feature:websocket")
include(":feature:apitools")
include(":feature:scanner")
include(":feature:comparer")
