package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

private const val ProjectKey = "cv01controller.persisted-project"

private class IosProjectStorage : ProjectStorage {
    private val defaults = NSUserDefaults.standardUserDefaults()

    override fun load(): PersistedProject? =
        defaults.stringForKey(ProjectKey)?.let(::decodePersistedProject)

    override fun save(project: PersistedProject) {
        defaults.setObject(encodePersistedProject(project), forKey = ProjectKey)
    }
}

@Composable
actual fun rememberProjectStorage(): ProjectStorage = remember { IosProjectStorage() }
