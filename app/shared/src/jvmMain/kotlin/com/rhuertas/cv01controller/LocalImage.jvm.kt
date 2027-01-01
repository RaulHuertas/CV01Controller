package com.rhuertas.cv01controller

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.io.File
import java.net.URI
import org.jetbrains.skia.Image

private fun applyThresholdToSkiaImage(skiaImage: org.jetbrains.skia.Image, threshold: Float, invert: Boolean): ImageBitmap {
    val bitmap = org.jetbrains.skia.Bitmap().apply {
        allocPixels(skiaImage.imageInfo)
        skiaImage.readPixels(this, 0, 0)
    }
    val info = bitmap.imageInfo.withColorType(org.jetbrains.skia.ColorType.RGBA_8888)
    val pixels = bitmap.readPixels(info) ?: return skiaImage.toComposeImageBitmap()

    val thresholdInt = (threshold * 255f).toInt().coerceIn(0, 255)
    var i = 0
    while (i < pixels.size) {
        val red = pixels[i].toInt() and 0xff
        val green = pixels[i + 1].toInt() and 0xff
        val blue = pixels[i + 2].toInt() and 0xff
        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue).toInt()
        val above = luminance > thresholdInt
        val showBlack = if (invert) !above else above
        val newVal = if (showBlack) 0.toByte() else 255.toByte()

        pixels[i] = newVal
        pixels[i + 1] = newVal
        pixels[i + 2] = newVal
        i += 4
    }

    val newBitmap = org.jetbrains.skia.Bitmap().apply {
        allocPixels(info)
        installPixels(info, pixels, info.minRowBytes)
    }
    return org.jetbrains.skia.Image.makeFromBitmap(newBitmap).toComposeImageBitmap()
}

@Composable
actual fun LocalImage(
    uri: String,
    contentDescription: String?,
    modifier: Modifier,
    isBlackAndWhite: Boolean,
    renderSettings: RenderSettings,
) {
    val image = produceState<ImageBitmap?>(initialValue = null, uri, isBlackAndWhite, renderSettings.type, renderSettings.threshold, renderSettings.invert) {
        value = runCatching {
            val bytes = if (uri.startsWith("data:")) {
                dataUrlToByteArray(uri)
            } else {
                File(URI(uri)).readBytes()
            }
            bytes?.let { 
                val skiaImage = Image.makeFromEncoded(it)
                if (isBlackAndWhite && renderSettings.type == ExportType.THRESHOLD) {
                    applyThresholdToSkiaImage(skiaImage, renderSettings.threshold, renderSettings.invert)
                } else {
                    skiaImage.toComposeImageBitmap()
                }
            }
        }.getOrNull()
    }

    image.value?.let { bitmap ->
        val colorFilter = if (isBlackAndWhite && renderSettings.type == ExportType.GRAYSCALE) {
            if (renderSettings.invert) {
                ColorFilter.colorMatrix(ColorMatrix(
                    floatArrayOf(
                        -0.299f, -0.587f, -0.114f, 0f, 255f,
                        -0.299f, -0.587f, -0.114f, 0f, 255f,
                        -0.299f, -0.587f, -0.114f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    )
                ))
            } else {
                ColorFilter.colorMatrix(ColorMatrix(
                    floatArrayOf(
                        0.299f, 0.587f, 0.114f, 0f, 0f,
                        0.299f, 0.587f, 0.114f, 0f, 0f,
                        0.299f, 0.587f, 0.114f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                ))
            }
        } else {
            null
        }
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.FillBounds,
            modifier = modifier,
            colorFilter = colorFilter,
        )
    }
}
