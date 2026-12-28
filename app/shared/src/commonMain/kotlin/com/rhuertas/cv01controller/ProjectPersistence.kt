package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class PersistedProject(
    val project: LaserProject,
)

interface ProjectStorage {
    fun load(): PersistedProject?
    fun save(project: PersistedProject)
}

@Composable
expect fun rememberProjectStorage(): ProjectStorage

private val projectJson = Json {
    encodeDefaults = true
    ignoreUnknownKeys = true
    explicitNulls = false
}

internal fun encodePersistedProject(project: PersistedProject): String =
    projectJson.encodeToString(project)

internal fun decodePersistedProject(raw: String): PersistedProject? =
    runCatching { projectJson.decodeFromString<PersistedProject>(raw) }.getOrNull()
