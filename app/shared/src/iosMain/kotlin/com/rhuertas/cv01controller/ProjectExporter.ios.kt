package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToURL

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberProjectExporter(project: LaserProject): ProjectExporter = remember(project) {
    object : ProjectExporter {
        override fun export() {
            val fileManager = NSFileManager.defaultManager
            val urls = fileManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
            val documentsDirectory = urls.firstOrNull() as? NSURL ?: return
            val targetFileURL = documentsDirectory.URLByAppendingPathComponent("export.gcode") ?: return
            val gcodeContent = generateGCode(project)
            val data = gcodeContent.encodeToByteArray()
            val nsData = data.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = data.size.toULong())
            }
            nsData.writeToURL(targetFileURL, true)
        }
    }
}
