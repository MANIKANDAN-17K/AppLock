pluginManagement {
    repositories {
        google()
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

rootProject.name = "AppLock"
include(":app")
include(":core:domain")
include(":core:data")
include(":core:designsystem")
include(":core:security")
include(":engine:detection")
include(":engine:lock")
include(":feature:auth")
include(":feature:applist")
include(":feature:settings")
include(":feature:onboarding")
