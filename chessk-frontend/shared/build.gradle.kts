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
    js { enabled = true }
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
    }
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(app.compose.material3.adaptive)
            implementation(app.datastore.core)
            implementation(app.datastore.preferences.core)
        }

        getByName("androidHostTest").dependencies {
            implementation(app.testBalloon.integration.robolectric)
        }

        commonTest.dependencies {
            implementation(app.testBalloon.framework.core)
            implementation(app.ktor.client.cio)
        }
    }
}

tasks.withType<Test> {
    systemProperty("robolectric.graphicsMode", "NATIVE")
}