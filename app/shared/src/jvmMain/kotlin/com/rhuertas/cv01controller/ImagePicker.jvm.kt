package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import javax.swing.JFileChooser

private const val FallbackDpi = 72f

@Composable
actual fun rememberImagePicker(): ImagePicker = remember {
    object : ImagePicker {
        override fun pickImage(grayscale: Boolean, onImagePicked: (OriginalImageInfo?) -> Unit) {
            val chooser = JFileChooser()
            val result = chooser.showOpenDialog(null)
            if (result != JFileChooser.APPROVE_OPTION) {
                onImagePicked(null)
                return
            }

            val file = chooser.selectedFile
            var copiedFile = copyImageToAppStorage(file) ?: run {
                onImagePicked(null)
                return
            }
            val image = ImageIO.read(copiedFile)
            if (image == null) {
                copiedFile.delete()
                onImagePicked(null)
                return
            }

            if (grayscale) {
                val grayImage = BufferedImage(image.width, image.height, BufferedImage.TYPE_BYTE_GRAY)
                val g = grayImage.createGraphics()
                g.drawImage(image, 0, 0, null)
                g.dispose()
                val grayFile = File(copiedFile.parentFile, "gray-${copiedFile.name}")
                ImageIO.write(grayImage, "png", grayFile)
                copiedFile.delete()
                copiedFile = grayFile
            }

            val finalImage = ImageIO.read(copiedFile) ?: image
            val width = finalImage.width.toFloat()
            val height = finalImage.height.toFloat()
            onImagePicked(
                OriginalImageInfo(
                    physical_width = width * 25.4f / FallbackDpi,
                    physical_height = height * 25.4f / FallbackDpi,
                    pixelsW = width,
                    pixelsH = height,
                    uri = copiedFile.toURI().toString(),
                ),
            )
        }
    }
}

private fun copyImageToAppStorage(source: File): File? {
    val userHome = System.getProperty("user.home") ?: return null
    val targetDirectory = File(File(userHome, ".cv01controller"), "picked-images")
    if (!targetDirectory.exists() && !targetDirectory.mkdirs()) return null

    val extension = source.extension.takeIf { it.isNotBlank() } ?: "img"
    val targetFile = File(
        targetDirectory,
        "picked-${System.currentTimeMillis()}-${kotlin.random.Random.nextInt(1000, 9999)}.$extension",
    )

    return runCatching {
        source.inputStream().use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        targetFile
    }.getOrNull()
}
