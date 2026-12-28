package com.rhuertas.cv01controller

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val PreferencesName = "cv01controller.project"
private const val ProjectKey = "cv01controller.persisted-project"

private class AndroidProjectStorage(
    context: Context,
) : ProjectStorage {
    private val preferences = context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE)

    override fun load(): PersistedProject? =
        preferences.getString(ProjectKey, null)?.let(::decodePersistedProject)

    override fun save(project: PersistedProject) {
        preferences.edit()
            .putString(ProjectKey, encodePersistedProject(project))
            .apply()
    }
}

@Composable
actual fun rememberProjectStorage(): ProjectStorage {
    val applicationContext = LocalContext.current.applicationContext
    return remember(applicationContext) { AndroidProjectStorage(applicationContext) }
}
