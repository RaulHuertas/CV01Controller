package com.rhuertas.cv01controller

import android.os.Environment
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File

@Composable
actual fun rememberProjectExporter(): ProjectExporter {
    val context = LocalContext.current
    return remember(context) {
        object : ProjectExporter {
            override fun export() {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                    ?: context.getExternalFilesDir(null)
                    ?: context.filesDir
                if (dir != null) {
                    if (!dir.exists()) dir.mkdirs()
                    val gcodeFile = File(dir, "a.gcode")
                    runCatching {
                        gcodeFile.writeText("Testing!")
                        Toast.makeText(context, "Exported to ${gcodeFile.absolutePath}", Toast.LENGTH_LONG).show()
                    }.onFailure {
                        Toast.makeText(context, "Export failed: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
