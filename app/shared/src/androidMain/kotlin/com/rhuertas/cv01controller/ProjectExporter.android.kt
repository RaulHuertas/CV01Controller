package com.rhuertas.cv01controller

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toFile

@Composable
actual fun rememberProjectExporter(): ProjectExporter {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri: Uri? ->
        uri?.let { destinationUri ->
            runCatching {
                context.contentResolver.openOutputStream(destinationUri)?.use { outputStream ->
                    outputStream.write("Testing!".toByteArray())
                }
                Toast.makeText(
                    context,
                    "Exported successfully to ${destinationUri.toFile().name}",
                    Toast.LENGTH_SHORT
                ).show()
            }.onFailure {
                Toast.makeText(context, "Export failed: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    return remember {
        object : ProjectExporter {
            override fun export() {
                runCatching {
                    launcher.launch("a.gcode")
                }.onFailure {
                    Toast.makeText(context, "Export failed to launch: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
