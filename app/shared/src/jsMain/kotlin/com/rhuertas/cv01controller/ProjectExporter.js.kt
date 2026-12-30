package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberProjectExporter(): ProjectExporter = remember {
    object : ProjectExporter {
        override fun export() {
            // JS export stub
        }
    }
}
