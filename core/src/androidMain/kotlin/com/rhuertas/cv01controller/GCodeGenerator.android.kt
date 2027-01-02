package com.rhuertas.cv01controller

import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File

private fun dataUrlToByteArray(dataUrl: String): ByteArray? {
    val commaIndex = dataUrl.indexOf(',')
    if (commaIndex == -1) return null
    val base64Data = dataUrl.substring(commaIndex + 1)
    return runCatching {
        kotlin.io.encoding.Base64.Default.decode(base64Data)
    }.getOrNull()
}

actual fun processImageForExport(
    target: TargetImage,
    workspace: LaserWorkspaceSpecs,
    renderSettings: RenderSettings,
    clipped: ClippedArea
): ProcessedImage {
    val resX = (clipped.sizeX / workspace.xPrecision).toInt().coerceAtLeast(1)
    val resY = (clipped.sizeY / workspace.yPrecision).toInt().coerceAtLeast(1)

    val pixels = ByteArray(resX * resY) { 255.toByte() }

    val thresholdInt = (renderSettings.threshold * 255f).toInt().coerceIn(0, 255)
    val imageWidth = target.originalImage.pixelsW.toInt().coerceAtLeast(1)
    val imageHeight = target.originalImage.pixelsH.toInt().coerceAtLeast(1)

    val uri = target.originalImage.uri
    val parsedUri = Uri.parse(uri)
    val decodedBitmap = runCatching {
        when (parsedUri.scheme) {
            "file" -> {
                val path = parsedUri.path ?: uri.removePrefix("file://")
                BitmapFactory.decodeFile(File(path).absolutePath)
            }
            "data" -> dataUrlToByteArray(uri)?.let { bytes -> BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
            else -> BitmapFactory.decodeFile(uri)
        }
    }.getOrNull()

    val androidPixels = decodedBitmap?.let { bmp ->
        val mutable = bmp.copy(android.graphics.Bitmap.Config.ARGB_8888, false)
        val w = mutable.width
        val h = mutable.height
        val pix = IntArray(w * h)
        mutable.getPixels(pix, 0, w, 0, 0, w, h)
        pix
    }

    for (y in 0 until resY) {
        val currentY = clipped.minY + (y * workspace.yPrecision)
        val relativeY = currentY - target.workspaceArea.y
        val normY = (relativeY / target.workspaceArea.height).coerceIn(0f, 1f)

        for (x in 0 until resX) {
            val idx = y * resX + x
            val currentX = clipped.minX + (x * workspace.xPrecision)
            val relativeX = currentX - target.workspaceArea.x
            val normX = (relativeX / target.workspaceArea.width).coerceIn(0f, 1f)

            val imgX = (normX * (imageWidth - 1)).toInt().coerceIn(0, imageWidth - 1)
            val imgY = ((1.0f-normY) * (imageHeight - 1)).toInt().coerceIn(0, imageHeight - 1)


            var intensity = 255

            if (androidPixels != null && imageWidth > 0 && imageHeight > 0) {
                val pixel = androidPixels[imgY * imageWidth + imgX]
                val red = (pixel shr 16) and 0xff
                val green = (pixel shr 8) and 0xff
                val blue = pixel and 0xff
                intensity = (0.299 * red + 0.587 * green + 0.114 * blue).toInt().coerceIn(0, 255)
            }

            if (renderSettings.type == ExportType.THRESHOLD) {
                val above = intensity > thresholdInt
                val burn = if (renderSettings.invert) !above else above
                intensity = if (burn) 255 else 0
            } else {
                intensity = applyGrayscaleContrast(intensity, renderSettings.threshold, renderSettings.invert)
            }

            pixels[idx] = intensity.toByte()
        }
    }

    return ProcessedImage(width = resX, height = resY, pixels = pixels)
}
