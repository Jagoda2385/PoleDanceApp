rootProject.name = "PoleDanceApp"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

include(":androidApp")
include(":shared:domain")
include(":shared:data-catalog")
include(":shared:data-user")
include(":shared:designsystem")
include(":shared:feature-catalog")
include(":shared:feature-mine")
include(":shared:app")
