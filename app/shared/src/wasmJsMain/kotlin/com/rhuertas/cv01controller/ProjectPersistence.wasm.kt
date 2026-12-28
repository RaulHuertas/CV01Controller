package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.localStorage
import org.w3c.dom.Storage

private const val ProjectKey = "cv01controller.persisted-project"

private class WasmProjectStorage(
    private val storage: Storage?,
) : ProjectStorage {
    override fun load(): PersistedProject? =
        runCatching { storage?.getItem(ProjectKey) }
            .getOrNull()
            ?.let(::decodePersistedProject)

    override fun save(project: PersistedProject) {
        runCatching { storage?.setItem(ProjectKey, encodePersistedProject(project)) }
    }
}

@Composable
actual fun rememberProjectStorage(): ProjectStorage = remember {
    WasmProjectStorage(localStorage)
}
