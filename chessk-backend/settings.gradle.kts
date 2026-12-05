rootProject.name = "chessk-backend"

val sharedVersions = java.util.Properties().apply {
    file("../gradle/versions-shared.properties").inputStream().use { load(it) }
}

pluginManagement {
    repositories {
        google {
            mavenContent {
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
        create("server") {
            from(files("../gradle/server.versions.toml"))
            version("kotlin", sharedVersions.getProperty("kotlin"))
            version("serialization", sharedVersions.getProperty("serialization"))
            version("coroutines", sharedVersions.getProperty("coroutines"))
            version("datetime", sharedVersions.getProperty("datetime"))
        }
        // build.gradle.kts uses common.plugins.testBalloon / common.testBalloon.framework.core
        create("common") {
            from(files("../gradle/common.versions.toml"))
        }
    }

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

// include(":common")
// include(":websocket-service")
