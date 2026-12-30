package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable

interface ProjectExporter {
    fun export()
}

@Composable
expect fun rememberProjectExporter(project: LaserProject): ProjectExporter
