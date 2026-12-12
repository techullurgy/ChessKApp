rootProject.name = "chessk"

// Which of the three builds to load. An optional, gitignored settings.local.properties at the repo root narrows it:
//   builds=backend            -> only these (frontend, backend, common); chessk-common is added when either needs it
//   (no file / no `builds`)   -> all three
// -Pchessk.builds=a,b overrides the file. Each build has its own module selection (see chessk-frontend/).
val allBuilds = listOf("chessk-frontend", "chessk-backend", "chessk-common")
val aliases = allBuilds.associateBy { it.removePrefix("chessk-") } + allBuilds.associateBy { it }

val localProps = java.util.Properties().apply {
    providers.fileContents(layout.rootDirectory.file("settings.local.properties")).asText.orNull
        ?.let { load(java.io.StringReader(it)) }
}
val unknownKeys = localProps.stringPropertyNames() - setOf("builds")
require(unknownKeys.isEmpty()) { "settings.local.properties: unknown keys $unknownKeys (allowed: builds)" }

val requested = (providers.gradleProperty("chessk.builds").orNull ?: localProps.getProperty("builds").orEmpty())
    .split(',', ' ').map { it.trim() }.filter { it.isNotEmpty() }
    .map { aliases[it] ?: error("settings.local.properties: unknown build `$it` (frontend, backend, common)") }

val selected = if (requested.isEmpty()) allBuilds
else allBuilds.filter { it in requested || (it == "chessk-common" && requested.isNotEmpty()) }

if (selected.size < allBuilds.size) {
    logger.lifecycle("ChessK settings: builds -> ${selected.joinToString()}")
}
selected.forEach { includeBuild(it) }
