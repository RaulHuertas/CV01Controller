package com.rhuertas.cv01controller

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontVariation.width
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

private const val TAG = "LaserCanvas"

@Composable
fun LaserCanvas(
    project: LaserProject,
    updateProject: (LaserProject) -> Unit,
    setTargetImage: (OriginalImageInfo) -> Unit,
    relocateTargetImage: (Float, Float) -> Unit,
    imagePicker: ImagePicker,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper 70% canvas / workspace area
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f)
                .background(Color(0xFFF0F0F0)),
            contentAlignment = Alignment.Center
        ) {
            val workspaceAspectRatio = project.workspace.width / project.workspace.height;

            val containerWidth = constraints.maxWidth.toFloat()
            //val containerHeight = constraints.maxHeight.toFloat()
            val containerHeight = containerWidth / workspaceAspectRatio
            //val specWidth = project.workspace.width
            //val specHeight = project.workspace.height

            val scaleX = containerWidth / project.workspace.width
            val scaleY = containerHeight / project.workspace.height
            //val scale = minOf(scaleX, scaleY)
            val scale = scaleX;
            val workspacePixelWidth = project.workspace.width * scale
            val workspacePixelHeight = project.workspace.height * scale

            //image view
            Box(
                modifier = Modifier
                    .size(
                        width = with(LocalDensity.current) { workspacePixelWidth.toDp() },
                        height = with(LocalDensity.current) { workspacePixelHeight.toDp() }
                    )
                    .background(Color.White)
            ) {
                // Draw workspace border
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        color = Color.Gray,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                    )
                }

                //Render target image if present
                project.target?.let { target ->
                    val imgW = target.workspaceArea.width * scale
                    val imgH = target.workspaceArea.height * scale
                    val imgX = target.workspaceArea.x * scale
                    val imgY = target.workspaceArea.y * scale

                    val currentTarget by rememberUpdatedState(target)
                    val currentRelocate by rememberUpdatedState(relocateTargetImage)
                    val currentScale by rememberUpdatedState(scale)

                    Box(
                        modifier = Modifier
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
                                    val deltaYmm = dragAmount.y / currentScale
                                    accumulatedX += deltaXmm
                                    accumulatedY += deltaYmm
                                    currentRelocate(accumulatedX, accumulatedY)
                                }
                            }
                    ) {
                        LocalImage(
                            uri = target.originalImage.uri,
                            contentDescription = "Target Image",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

            }
        }

        // Lower 30% area containing the "Select Image" button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.3f)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    imagePicker.pickImage { info ->
                        if (info != null) {
                            setTargetImage(info)
                        }
                    }
                }
            ) {
                Text("Select Image")
            }
        }
    }
}

