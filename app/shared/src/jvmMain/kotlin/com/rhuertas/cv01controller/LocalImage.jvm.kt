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

@Composable
actual fun LocalImage(
    uri: String,
    contentDescription: String?,
    modifier: Modifier,
    isBlackAndWhite: Boolean,
) {
    val image = produceState<ImageBitmap?>(initialValue = null, uri) {
        value = runCatching {
            val bytes = if (uri.startsWith("data:")) {
                dataUrlToByteArray(uri)
            } else {
                File(URI(uri)).readBytes()
            }
            bytes?.let { Image.makeFromEncoded(it).toComposeImageBitmap() }
        }.getOrNull()
    }

    image.value?.let { bitmap ->
        val colorFilter = if (isBlackAndWhite) {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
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
