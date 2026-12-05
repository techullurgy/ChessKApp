rootProject.name = "chesskapp"

val sharedVersions = java.util.Properties().apply {
    file("../gradle/versions-shared.properties").inputStream().use { load(it) }
}

pluginManagement {
    includeBuild("build-logic")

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
    includeBuild("../chessk-common") {
        dependencySubstitution {
            substitute(module("com.techullurgy.chessk:chessk-common"))
                .using(project(":"))
        }
    }

    versionCatalogs {
        create("app") {
            from(files("../gradle/app.versions.toml"))
            version("kotlin", sharedVersions.getProperty("kotlin"))
            version("serialization", sharedVersions.getProperty("serialization"))
            version("coroutines", sharedVersions.getProperty("coroutines"))
            version("datetime", sharedVersions.getProperty("datetime"))
        }
        create("project") {
            from(files("../gradle/project.versions.toml"))
        }
        // The convention plugins look this catalog up by the name "projectLibs".
        create("projectLibs") {
            from(files("../gradle/project.versions.toml"))
        }
    }

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":androidApp")
//include(":desktopApp")

include(":shared")
