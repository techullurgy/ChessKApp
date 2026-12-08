@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
	alias(app.plugins.kotlinMultiplatform)
	alias(app.plugins.kotlin.serialization)
}

apply(from = "../gradle/source-layout.gradle")

group = "com.techullurgy.chessk"
version = "0.0.1"

kotlin {
	jvm()
	iosArm64()
	iosSimulatorArm64()

	js()
	wasmJs()

	sourceSets {
		commonMain.dependencies {
			api(app.kotlinx.serialization.json)
		}
		commonTest.dependencies {
			implementation(app.kotlin.test)
		}
	}
}
