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
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL

private fun applyProcessingToSkiaImage(skiaImage: org.jetbrains.skia.Image, renderSettings: RenderSettings): ImageBitmap {
    val bitmap = org.jetbrains.skia.Bitmap().apply {
        allocPixels(skiaImage.imageInfo)
        skiaImage.readPixels(this, 0, 0)
    }
    val info = bitmap.imageInfo.withColorType(org.jetbrains.skia.ColorType.RGBA_8888)
    val pixels = bitmap.readPixels(info) ?: return skiaImage.toComposeImageBitmap()

    val thresholdInt = (renderSettings.threshold * 255f).toInt().coerceIn(0, 255)
    var i = 0
    while (i < pixels.size) {
        val red = pixels[i].toInt() and 0xff
        val green = pixels[i + 1].toInt() and 0xff
        val blue = pixels[i + 2].toInt() and 0xff
        val luminance = (0.299 * red + 0.587 * green + 0.114 * blue).toInt()

        val newVal = if (renderSettings.type == ExportType.THRESHOLD) {
            val above = luminance > thresholdInt
            val showBlack = if (renderSettings.invert) !above else above
            if (showBlack) 0 else 255
        } else {
            applyGrayscaleContrast(luminance, renderSettings.threshold, renderSettings.invert)
        }

        pixels[i] = newVal.toByte()
        pixels[i + 1] = newVal.toByte()
        pixels[i + 2] = newVal.toByte()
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
                @OptIn(ExperimentalForeignApi::class)
                val nsUrl = NSURL.URLWithString(uri)
                val nsData = nsUrl?.let { NSData.dataWithContentsOfURL(it) }
                nsData?.let { data ->
                    val bytesArray = ByteArray(data.length.toInt())
                    if (bytesArray.isNotEmpty()) {
                        bytesArray.usePinned { pinned ->
                            platform.posix.memcpy(pinned.addressOf(0), data.bytes, data.length)
                        }
                    }
                    bytesArray
                }
            }
            bytes?.let { 
                val skiaImage = Image.makeFromEncoded(it)
                if (isBlackAndWhite) {
                    applyProcessingToSkiaImage(skiaImage, renderSettings)
                } else {
                    skiaImage.toComposeImageBitmap()
                }
            }
        }.getOrNull()
    }

    image.value?.let { bitmap ->
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.FillBounds,
            modifier = modifier,
        )
    }
}
