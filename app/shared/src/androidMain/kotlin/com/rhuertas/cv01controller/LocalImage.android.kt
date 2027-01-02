package com.rhuertas.cv01controller

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toFile

@Composable
actual fun LocalImage(
    uri: String,
    contentDescription: String?,
    modifier: Modifier,
    isBlackAndWhite: Boolean,
    renderSettings: RenderSettings,
) {
    val context = LocalContext.current
    val image = produceState<ImageBitmap?>(initialValue = null, uri, isBlackAndWhite, renderSettings.type, renderSettings.threshold, renderSettings.invert) {
        val parsedUri = Uri.parse(uri)
        val decoded = when (parsedUri.scheme) {
            "file" -> runCatching { BitmapFactory.decodeFile(parsedUri.toFile().absolutePath) }.getOrNull()
            "data" -> dataUrlToByteArray(uri)?.let { bytes -> BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
            else -> context.contentResolver.openInputStream(parsedUri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        }

        value = if (decoded != null && isBlackAndWhite) {
            val mutable = decoded.copy(Bitmap.Config.ARGB_8888, true)
            val width = mutable.width
            val height = mutable.height
            val pixels = IntArray(width * height)
            mutable.getPixels(pixels, 0, width, 0, 0, width, height)
            val thresholdInt = (renderSettings.threshold * 255f).toInt().coerceIn(0, 255)
            for (i in pixels.indices) {
                val pixel = pixels[i]
                val alpha = (pixel shr 24) and 0xff
                val red = (pixel shr 16) and 0xff
                val green = (pixel shr 8) and 0xff
                val blue = pixel and 0xff
                val luminance = (0.299 * red + 0.587 * green + 0.114 * blue).toInt()

                val finalGray = if (renderSettings.type == ExportType.THRESHOLD) {
                    val above = luminance > thresholdInt
                    val showBlack = if (renderSettings.invert) !above else above
                    if (showBlack) 0 else 255
                } else {
                    applyGrayscaleContrast(luminance, renderSettings.threshold, renderSettings.invert)
                }

                val color = (finalGray shl 16) or (finalGray shl 8) or finalGray
                pixels[i] = (alpha shl 24) or (color and 0x00FFFFFF)
            }
            mutable.setPixels(pixels, 0, width, 0, 0, width, height)
            mutable.asImageBitmap()
        } else {
            decoded?.asImageBitmap()
        }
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
