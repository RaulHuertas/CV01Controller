package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

@Composable
actual fun rememberProjectExporter(project: LaserProject): ProjectExporter = remember(project) {
    object : ProjectExporter {
        override fun export() {
            val chooser = JFileChooser().apply {
                dialogTitle = "Save G-Code Export"
                selectedFile = File("export.gcode")
                fileFilter = FileNameExtensionFilter("G-Code Files (*.gcode)", "gcode")
            }
            val result = chooser.showSaveDialog(null)
            if (result == JFileChooser.APPROVE_OPTION) {
                var file = chooser.selectedFile
                if (file != null) {
                    if (!file.name.lowercase().endsWith(".gcode")) {
                        file = File(file.parentFile, "${file.name}.gcode")
                    }
                    val gcodeContent = generateGCode(project)
                    runCatching {
                        file.writeText(gcodeContent)
                    }
                }
            }
        }
    }
}
