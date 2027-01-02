package com.rhuertas.cv01controller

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
    val imageBytes = runCatching {
        if (uri.startsWith("data:")) {
            dataUrlToByteArray(uri)
        } else if (uri.startsWith("file:")) {
            java.io.File(java.net.URI(uri)).readBytes()
        } else {
            java.io.File(uri).readBytes()
        }
    }.getOrNull()

    val skiaPixels: ByteArray? = imageBytes?.let { bytes ->
        runCatching {
            val skiaImage = org.jetbrains.skia.Image.makeFromEncoded(bytes)
            val bitmap = org.jetbrains.skia.Bitmap().apply {
                allocPixels(skiaImage.imageInfo)
                skiaImage.readPixels(this, 0, 0)
            }
            val info = bitmap.imageInfo.withColorType(org.jetbrains.skia.ColorType.RGBA_8888)
            bitmap.readPixels(info)
        }.getOrNull()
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
            val imgY = (normY * (imageHeight - 1)).toInt().coerceIn(0, imageHeight - 1)

            var intensity = 255

            if (skiaPixels != null && imageWidth > 0 && imageHeight > 0) {
                val pixelIndex = (imgY * imageWidth + imgX) * 4
                if (pixelIndex >= 0 && pixelIndex + 2 < skiaPixels.size) {
                    val red = skiaPixels[pixelIndex].toInt() and 0xff
                    val green = skiaPixels[pixelIndex + 1].toInt() and 0xff
                    val blue = skiaPixels[pixelIndex + 2].toInt() and 0xff
                    intensity = (0.299 * red + 0.587 * green + 0.114 * blue).toInt().coerceIn(0, 255)
                }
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
