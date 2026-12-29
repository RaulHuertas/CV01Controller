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
