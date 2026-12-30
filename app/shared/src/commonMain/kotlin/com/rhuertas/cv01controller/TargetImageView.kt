package com.rhuertas.cv01controller

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset


@Composable
fun TargetImageView(
    target: TargetImage,
    scale: Float,
    workspaceHeight: Float,
    modifier: Modifier = Modifier,
    isBlackAndWhite: Boolean = false,
    renderSettings: RenderSettings = RenderSettings(),
    relocateTargetImage: (Float, Float) -> Unit,
) {
    val imgW = target.workspaceArea.width * scale
    val imgH = target.workspaceArea.height * scale
    val imgX = target.workspaceArea.x * scale
    val workspacePixelHeight = workspaceHeight * scale
    val imgY = workspacePixelHeight - (target.workspaceArea.y * scale) - imgH

    val currentTarget by rememberUpdatedState(target)
    val currentRelocate by rememberUpdatedState(relocateTargetImage)
    val currentScale by rememberUpdatedState(scale)

    Box(
        modifier = modifier
            .offset {
                IntOffset(imgX.toInt(), imgY.toInt())
            }
            .size(
                width = with(LocalDensity.current) { imgW.toDp() },
                height = with(LocalDensity.current) { imgH.toDp() }
            )
            .pointerInput(Unit) {
                var accumulatedX = currentTarget.workspaceArea.x
                var accumulatedY = currentTarget.workspaceArea.y
                detectDragGestures(
                    onDragStart = {
                        accumulatedX = currentTarget.workspaceArea.x
                        accumulatedY = currentTarget.workspaceArea.y
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val deltaXmm = dragAmount.x / currentScale
                    val deltaYmm = -dragAmount.y / currentScale
                    accumulatedX += deltaXmm
                    accumulatedY += deltaYmm
                    currentRelocate(accumulatedX, accumulatedY)
                }
            }
    ) {
        LocalImage(
            uri = target.originalImage.uri,
            contentDescription = "Target Image",
            modifier = Modifier.fillMaxSize(),
            isBlackAndWhite = isBlackAndWhite,
            renderSettings = renderSettings
        )
    }
}
