plugins {
    alias(project.plugins.conventions.kmp.library)
    alias(app.plugins.testBalloon)
    alias(app.plugins.mokkery)
}

apply(from = "../../gradle/source-layout.gradle")

kmpConvention {
    android {
        // Only built when :androidApp is part of the build (settings.local.properties can leave it out,
        // e.g. for desktop/iOS/web builds, which then need no Android SDK).
        enabled.set(rootProject.findProject(":androidApp") != null)
        localNamespace = "shared"
        hostTest.set(true)
        hostTestConfigure {
            robolectric = true
            roborazzi = true
            composeUiTest = true
        }
    }

    ios {
        frameworkName.set("Shared")
    }

    jvm {}
    // androidx.datastore has no Kotlin/JS target, so only wasmJs is built for the web.
    js { enabled = false }
    wasm { enabled = true }

    compose {
        enabled = true
        foundation = true
        ui = true
        preview = true
        resources = true
        material3 = true
    }

    navigation3 {
        enabled = true
        runtime = true
        ui = true
        serialization = true
    }

    ktor {
        enabled = true
        websocket = true
    }
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(app.compose.material3.adaptive)
            implementation("com.techullurgy.chessk:chessk-common")
            implementation(app.datastore.core)
            implementation(app.datastore.preferences.core)
        }

        findByName("androidHostTest")?.dependencies {
            implementation(app.testBalloon.integration.robolectric)
        }

        commonTest.dependencies {
            implementation(app.testBalloon.framework.core)
            implementation(app.ktor.client.cio)
            implementation(app.ktor.client.mock)
            implementation(app.kotlinx.coroutines.test)
            implementation(app.compose.ui.test)
        }

        // Compose UI tests run headless on the JVM and need the Skia runtime for the host OS.
        getByName("jvmTest").dependencies {
            val os = System.getProperty("os.name").lowercase()
            val arch = System.getProperty("os.arch").lowercase()
            val target = when {
                "mac" in os -> if ("aarch64" in arch || "arm" in arch) "macos-arm64" else "macos-x64"
                "win" in os -> "windows-x64"
                else -> if ("aarch64" in arch || "arm" in arch) "linux-arm64" else "linux-x64"
            }
            implementation("org.jetbrains.compose.desktop:desktop-jvm-$target:${app.versions.composeMultiplatform.get()}")
        }
    }
}

tasks.withType<Test> {
    systemProperty("robolectric.graphicsMode", "NATIVE")
}