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

// ---------------------------------------------------------------------------------------------------------------------
// Module selection
//
// An optional, gitignored chessk-frontend/settings.local.properties narrows the build so a run for one target loads
// (and needs the SDK of) only what it uses. See settings.local.properties.example and CLAUDE.md.
//   modules=desktopApp          -> only these modules plus the modules they depend on (read from build.gradle.kts)
//   (no file / no `modules`)    -> every module
// A -Pchessk.modules=a,b Gradle property overrides the file.
// ---------------------------------------------------------------------------------------------------------------------
val allModules = mapOf(
    "androidApp" to "androidApp",
    "desktopApp" to "desktopApp",
    "shared" to "shared",
)

fun readRootFile(name: String): String? =
    providers.fileContents(layout.rootDirectory.file(name)).asText.orNull

fun splitModuleList(value: String): List<String> =
    value.split(',', ' ', '\t').map { it.trim().removeSurrounding("\"").removeSurrounding("'") }.filter { it.isNotEmpty() }

val localProps = java.util.Properties().apply {
    readRootFile("settings.local.properties")?.let { load(java.io.StringReader(it)) }
}
val unknownKeys = localProps.stringPropertyNames() - setOf("modules")
require(unknownKeys.isEmpty()) { "settings.local.properties: unknown keys $unknownKeys (allowed: modules)" }

val requestedModules = splitModuleList(
    providers.gradleProperty("chessk.modules").orNull ?: localProps.getProperty("modules").orEmpty()
)

val projectPathRef = Regex("""project\(\s*"\s*:([^"]+?)\s*"\s*\)""")
fun dependenciesOf(module: String): Set<String> =
    readRootFile("${allModules.getValue(module)}/build.gradle.kts")
        ?.let { script -> projectPathRef.findAll(script).map { it.groupValues[1] }.toSet() }
        .orEmpty()

val selectedModules: Set<String> =
    if (requestedModules.isEmpty()) allModules.keys
    else {
        val unknown = requestedModules.filter { it !in allModules }
        require(unknown.isEmpty()) { "unknown modules $unknown (available: ${allModules.keys.joinToString()})" }
        val selected = linkedSetOf<String>()
        val queue = ArrayDeque(requestedModules)
        while (queue.isNotEmpty()) {
            val module = queue.removeFirst()
            if (selected.add(module)) queue += dependenciesOf(module) - selected
        }
        selected
    }

if (selectedModules.size < allModules.size) {
    logger.lifecycle("ChessK settings: modules -> ${selectedModules.joinToString()} (${selectedModules.size} of ${allModules.size})")
}

allModules.filterKeys { it in selectedModules }.forEach { (name, dir) ->
    include(":$name")
    project(":$name").projectDir = file(dir)
}
