package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.util.prefs.Preferences

private const val ProjectKey = "persisted-project"
private const val ScopedProjectKey = "cv01controller.persisted-project"

private class JvmProjectStorage : ProjectStorage {
    private val preferences = Preferences.userRoot().node("com/rhuertas/cv01controller")

    override fun load(): PersistedProject? =
        listOf(ScopedProjectKey, ProjectKey)
            .asSequence()
            .mapNotNull { key -> preferences.get(key, null) }
            .mapNotNull(::decodePersistedProject)
            .firstOrNull()

    override fun save(project: PersistedProject) {
        preferences.put(ScopedProjectKey, encodePersistedProject(project))
    }
}

@Composable
actual fun rememberProjectStorage(): ProjectStorage = remember { JvmProjectStorage() }
