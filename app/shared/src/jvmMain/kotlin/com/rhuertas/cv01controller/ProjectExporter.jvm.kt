package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File
import javax.swing.JFileChooser
import javax.swing.filechooser.FileSystemView

@Composable
actual fun rememberProjectExporter(): ProjectExporter = remember {
    object : ProjectExporter {
        override fun export() {
            val fsv = FileSystemView.getFileSystemView()
            val roots = File.listRoots()
            val externalDrive = roots?.firstOrNull { root ->
                val desc = fsv.getSystemTypeDescription(root)?.lowercase() ?: ""
                val isRemovable = desc.contains("removable") || desc.contains("external") || desc.contains("usb")
                val pathStr = root.absolutePath.lowercase()
                val isNonRootWin = pathStr.startsWith("d:") || pathStr.startsWith("e:") || pathStr.startsWith("f:") || pathStr.startsWith("g:")
                val isUnixExternal = pathStr.contains("/media/") || pathStr.contains("/volumes/")
                (isRemovable || isNonRootWin || isUnixExternal) && root.exists() && root.canWrite()
            } ?: roots?.firstOrNull { root ->
                val pathStr = root.absolutePath.lowercase()
                val isNotC = !pathStr.startsWith("c:")
                isNotC && root.exists() && root.canWrite()
            }

            val defaultDir = externalDrive
                ?: File(System.getProperty("user.home"), "Documents").takeIf { it.exists() }
                ?: File(System.getProperty("user.home"))

            val chooser = JFileChooser().apply {
                fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
                currentDirectory = defaultDir
                dialogTitle = "Select Export Destination Directory"
            }

            val result = chooser.showOpenDialog(null)
            if (result == JFileChooser.APPROVE_OPTION) {
                val dir = chooser.selectedFile?.takeIf { it.isDirectory } ?: chooser.currentDirectory
                if (dir != null) {
                    val gcodeFile = File(dir, "a.gcode")
                    runCatching {
                        gcodeFile.writeText("Testing!")
                    }
                }
            }
        }
    }
}
