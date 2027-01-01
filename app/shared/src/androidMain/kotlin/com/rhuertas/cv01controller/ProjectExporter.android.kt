package com.rhuertas.cv01controller

import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private fun Context.findActivity(): ComponentActivity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is ComponentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
actual fun rememberProjectExporter(project: LaserProject): ProjectExporter {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val gcodeContent = generateGCode(project)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(gcodeContent.toByteArray())
                }
                Toast.makeText(context, "Exported successfully", Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                Toast.makeText(context, "Export failed: ${e.localizedMessage ?: e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
            }
        }
    }

    return remember(launcher, project) {
        object : ProjectExporter {
            override fun export() {
                runCatching {
                    launcher.launch("export.gcode")
                }.onFailure { e ->
                    Toast.makeText(context, "Export launch failed: ${e.localizedMessage ?: e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
