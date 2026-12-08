
plugins {
    alias(server.plugins.kotlinJvmPlugin)
    alias(server.plugins.springPlugin)
    alias(server.plugins.springBootPlugin)
    alias(server.plugins.springDependencyManagementPlugin)
    alias(common.plugins.testBalloon)
    alias(server.plugins.kotlinSerializationPlugin)
}

apply(from = "../gradle/source-layout.gradle")


group = "com.techullurgy.chessk"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.techullurgy.chessk:chessk-common")
    implementation(server.spring.boot.starter.webmvc)
    implementation(server.spring.boot.starter.websocket)
    implementation(server.kotlin.reflect)
    implementation(server.jackson.module.kotlin)
    testImplementation(server.spring.boot.starter.webmvc.test)
    testImplementation(server.kotlin.test.junit5)
    testRuntimeOnly(server.junit.platform.launcher)

    implementation(server.kotlinx.coroutines.core)
    testImplementation(common.testBalloon.framework.core)
    testImplementation(server.mockk)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

configurations.all {
    resolutionStrategy {
        eachDependency {
            // Keep the JUnit platform (launcher/engine/commons) on one version, matching Spring Boot's JUnit BOM.
            if (requested.group == "org.junit.platform") {
                useVersion(server.versions.junitPlatform.get())
            }
        }
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
