pluginManagement {
    repositories {
        google()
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

rootProject.name = "ALeft"

include(":app")
include(":core:common")
include(":core:designsystem")
include(":core:data")
include(":core:map")
include(":core:media")
include(":feature:home")
include(":feature:flight")
include(":feature:flights")
include(":feature:stats")
include(":feature:settings")
include(":feature:plan")
include(":feature:boarding")
include(":feature:collection")
include(":feature:audio")
