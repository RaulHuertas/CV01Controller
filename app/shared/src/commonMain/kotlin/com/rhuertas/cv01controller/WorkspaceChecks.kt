package com.rhuertas.cv01controller

import androidx.compose.ui.geometry.Offset

internal fun workspaceDragDelta(
    dragXPixels: Float,
    dragYPixels: Float,
    laserSpecs: LaserWorkspaceSpecs,
    canvasWidth: Float,
    canvasHeight: Float,
): Offset = Offset(
    x = if (canvasWidth == 0f) {
        0f
    } else {
        dragXPixels * laserSpecs.width / canvasWidth
    },
    y = if (canvasHeight == 0f) {
        0f
    } else {
        -dragYPixels * laserSpecs.height / canvasHeight
    },
)

internal fun normalizeWorkspacePosition(
    current: WorkspaceArea,
    laserSpecs: LaserWorkspaceSpecs,
    x: Float = current.x,
    y: Float = current.y,
): WorkspaceArea =
    current.copy(
        x = x.coerceIn(-current.width, laserSpecs.width),
        y = y.coerceIn(-current.height, laserSpecs.height),
    )
