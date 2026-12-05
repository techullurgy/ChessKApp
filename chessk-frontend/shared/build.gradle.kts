plugins {
    alias(project.plugins.conventions.kmp.library)
    alias(app.plugins.testBalloon)
}

kmpConvention {
    android {
        localNamespace = "shared"
        hostTest.set(true)
        hostTestConfigure {
            robolectric = true
            roborazzi = true
        }
    }

    ios {
        enabled.set(false)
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

        getByName("androidHostTest").dependencies {
            implementation(app.testBalloon.integration.robolectric)
        }

        commonTest.dependencies {
            implementation(app.testBalloon.framework.core)
            implementation(app.ktor.client.cio)
            implementation(app.ktor.client.mock)
            implementation(app.kotlinx.coroutines.test)
        }
    }
}

tasks.withType<Test> {
    systemProperty("robolectric.graphicsMode", "NATIVE")
}