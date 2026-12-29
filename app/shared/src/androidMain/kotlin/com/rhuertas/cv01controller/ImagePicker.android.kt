package com.rhuertas.cv01controller

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.preat.peekaboo.image.picker.FilterOptions
import com.preat.peekaboo.image.picker.SelectionMode
import com.preat.peekaboo.image.picker.rememberImagePickerLauncher
import java.io.File

private const val FallbackDpi = 72f
private const val PickedImagesDirectory = "picked-images"

@Composable
actual fun rememberImagePicker(): ImagePicker {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingCallback by remember { mutableStateOf<((OriginalImageInfo?) -> Unit)?>(null) }

    val handleResult: (ByteArray?) -> Unit = { bytes ->
        val picked = bytes?.let { imageBytes ->
            writeBytesToAppStorage(context, imageBytes)?.let { copiedFile ->
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(copiedFile.absolutePath, options)
                val width = options.outWidth
                val height = options.outHeight
                if (width <= 0 || height <= 0) {
                    copiedFile.delete()
                    return@let null
                }
                val dpi = options.inDensity.takeIf { it > 0 }?.toFloat() ?: FallbackDpi
                OriginalImageInfo(
                    physical_width = width * 25.4f / dpi,
                    physical_height = height * 25.4f / dpi,
                    pixelsW = width.toFloat(),
                    pixelsH = height.toFloat(),
                    uri = Uri.fromFile(copiedFile).toString(),
                )
            }
        }
        pendingCallback?.invoke(picked)
        pendingCallback = null
    }

    val defaultPicker = rememberImagePickerLauncher(
        selectionMode = SelectionMode.Single,
        scope = scope,
        filterOptions = FilterOptions.Default,
        onResult = { byteArrays -> handleResult(byteArrays.firstOrNull()) }
    )

    val grayscalePicker = rememberImagePickerLauncher(
        selectionMode = SelectionMode.Single,
        scope = scope,
        filterOptions = FilterOptions.GrayScale,
        onResult = { byteArrays -> handleResult(byteArrays.firstOrNull()) }
    )

    return remember {
        object : ImagePicker {
            override fun pickImage(grayscale: Boolean, onImagePicked: (OriginalImageInfo?) -> Unit) {
                pendingCallback = onImagePicked
                if (grayscale) {
                    grayscalePicker.launch()
                } else {
                    defaultPicker.launch()
                }
            }
        }
    }
}

private fun writeBytesToAppStorage(context: Context, bytes: ByteArray): File? {
    val targetDirectory = File(context.filesDir, PickedImagesDirectory)
    if (!targetDirectory.exists() && !targetDirectory.mkdirs()) return null

    val targetFile = File(
        targetDirectory,
        "picked-${System.currentTimeMillis()}-${kotlin.random.Random.nextInt(1000, 9999)}.png",
    )
    return runCatching {
        targetFile.writeBytes(bytes)
        targetFile
    }.getOrNull()
}
