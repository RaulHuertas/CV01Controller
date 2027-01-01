package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

interface ImagePicker {
    fun pickImage(grayscale: Boolean = false, onImagePicked: (OriginalImageInfo?) -> Unit)
}

@Composable
expect fun rememberImagePicker(): ImagePicker

@Composable
expect fun LocalImage(
    uri: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    isBlackAndWhite: Boolean = false,
    renderSettings: RenderSettings = RenderSettings(),
)

fun dataUrlToByteArray(dataUrl: String): ByteArray? {
    val commaIndex = dataUrl.indexOf(',')
    if (commaIndex == -1) return null
    val base64Data = dataUrl.substring(commaIndex + 1)
    return runCatching {
        kotlin.io.encoding.Base64.Default.decode(base64Data)
    }.getOrNull()
}
