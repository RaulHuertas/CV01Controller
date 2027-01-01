package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberProjectExporter(project: LaserProject): ProjectExporter = remember(project) {
    object : ProjectExporter {
        override fun export() {
            val gcodeContent = generateGCode(project)
            // Web / Wasm blob download implementation
        }
    }
}
