package com.rhuertas.cv01controller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.preat.peekaboo.image.picker.FilterOptions
import com.preat.peekaboo.image.picker.SelectionMode
import com.preat.peekaboo.image.picker.rememberImagePickerLauncher
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToURL
import platform.UIKit.UIImage

private const val FallbackDpi = 72f

@Composable
actual fun rememberImagePicker(): ImagePicker {
    val scope = rememberCoroutineScope()
    var pendingCallback by remember { mutableStateOf<((OriginalImageInfo?) -> Unit)?>(null) }

    val handleResult: (ByteArray?) -> Unit = { bytes ->
        val picked = bytes?.let { imageBytes ->
            val fileUri = writeBytesToIosStorage(imageBytes)
            fileUri?.let { uriStr ->
                getImageInfoFromBytes(imageBytes, uriStr)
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

@OptIn(ExperimentalForeignApi::class)
private fun byteArrayToNSData(bytes: ByteArray): NSData {
    return bytes.usePinned { pinned ->
        NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun writeBytesToIosStorage(bytes: ByteArray): String? {
    val fileManager = NSFileManager.defaultManager
    val urls = fileManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask)
    val documentsDirectory = urls.firstOrNull() as? NSURL ?: return null
    val targetDirectory = documentsDirectory.URLByAppendingPathComponent("picked-images", true) ?: return null

    if (!fileManager.fileExistsAtPath(targetDirectory.path!!)) {
        fileManager.createDirectoryAtURL(targetDirectory, true, null, null)
    }

    val fileName = "picked-${System.currentTimeMillis()}-${kotlin.random.Random.nextInt(1000, 9999)}.png"
    val targetFileURL = targetDirectory.URLByAppendingPathComponent(fileName) ?: return null

    val nsData = byteArrayToNSData(bytes)
    val success = nsData.writeToURL(targetFileURL, true)
    return if (success) targetFileURL.absoluteString else null
}

@OptIn(ExperimentalForeignApi::class)
private fun getImageInfoFromBytes(bytes: ByteArray, fileUri: String): OriginalImageInfo? {
    val nsData = byteArrayToNSData(bytes)
    val image = UIImage.imageWithData(nsData) ?: return null
    val width = image.size.useContents { width }.toFloat()
    val height = image.size.useContents { height }.toFloat()
    if (width <= 0f || height <= 0f) return null
    val dpi = 72f
    return OriginalImageInfo(
        physical_width = width * 25.4f / dpi,
        physical_height = height * 25.4f / dpi,
        pixelsW = width,
        pixelsH = height,
        uri = fileUri,
    )
}
