rootProject.name = "kegel-multi"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        maven {
            url = uri("https://artifactory-external.vkpartner.ru/artifactory/maven")
        }
        //Новые RuStore SDK (Pay SDK, BOM) раздаются из отдельного репозитория
        maven {
            url = uri("https://artifactory-external.vkpartner.ru/artifactory/maven-rustore-exposed")
        }
    }
}

include(":composeApp")
include(":moko-permissions")
include(":moko-permissions-compose")