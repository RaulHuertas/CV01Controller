package com.rhuertas.cv01controller

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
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
    redimensionTargetImage: (Float, Float) -> Unit,
    imagePicker: ImagePicker,
    modifier: Modifier = Modifier,
) {
    var isBlackAndWhite by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.
                    safeContentPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upper 70% canvas / workspace area
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                //.weight(0.7f)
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
                    TargetImageView(
                        target = target,
                        scale = scale,
                        workspaceHeight = project.workspace.height,
                        isBlackAndWhite = isBlackAndWhite,
                        relocateTargetImage = relocateTargetImage
                    )
                }

            }
        }

        // Lower 30% area containing the "Select Image" button and manual position/size controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(1.0f)
                .padding(1.dp),
            contentAlignment = Alignment.Center
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isBlackAndWhite,
                        onCheckedChange = { isBlackAndWhite = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Black & White Preview")
                }

                Button(
                    onClick = {
                        imagePicker.pickImage(grayscale = isBlackAndWhite) { info ->
                            if (info != null) {
                                setTargetImage(info)
                            }
                        }
                    }
                ) {
                    Text("Select Image")
                }

                project.target?.let { target ->
                    val area = target.workspaceArea

                    var xText by remember(area.x) { mutableStateOf(area.x.toString()) }
                    var yText by remember(area.y) { mutableStateOf(area.y.toString()) }
                    var wText by remember(area.width) { mutableStateOf(area.width.toString()) }
                    var hText by remember(area.height) { mutableStateOf(area.height.toString()) }
                    var keepAspectRatio by remember { mutableStateOf(true) }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = xText,
                            onValueChange = { newVal ->
                                xText = newVal
                                newVal.toFloatOrNull()?.let { x ->
                                    relocateTargetImage(x, area.y)
                                }
                            },
                            label = { Text("X (mm)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = yText,
                            onValueChange = { newVal ->
                                yText = newVal
                                newVal.toFloatOrNull()?.let { y ->
                                    relocateTargetImage(area.x, y)
                                }
                            },
                            label = { Text("Y (mm)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = keepAspectRatio,
                            onCheckedChange = { keepAspectRatio = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Keep Aspect Ratio")
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = wText,
                            onValueChange = { newVal ->
                                wText = newVal
                                newVal.toFloatOrNull()?.let { w ->
                                    if (w > 0f) {
                                        if (keepAspectRatio && area.height > 0f) {
                                            val aspectRatio = area.width / area.height
                                            val newHeight = w / aspectRatio
                                            hText = newHeight.toString()
                                            redimensionTargetImage(w, newHeight)
                                        } else {
                                            redimensionTargetImage(w, area.height)
                                        }
                                    }
                                }
                            },
                            label = { Text("Width (mm)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = hText,
                            onValueChange = { newVal ->
                                hText = newVal
                                newVal.toFloatOrNull()?.let { h ->
                                    if (h > 0f) {
                                        if (keepAspectRatio && area.width > 0f) {
                                            val aspectRatio = area.width / area.height
                                            val newWidth = h * aspectRatio
                                            wText = newWidth.toString()
                                            redimensionTargetImage(newWidth, h)
                                        } else {
                                            redimensionTargetImage(area.width, h)
                                        }
                                    }
                                }
                            },
                            label = { Text("Height (mm)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }
        }
    }
}
