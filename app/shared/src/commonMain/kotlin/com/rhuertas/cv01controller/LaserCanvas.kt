package com.rhuertas.cv01controller

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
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
    updateRenderSettings: (Float, Float, ExportType, Float, Boolean) -> Unit,
    imagePicker: ImagePicker,
    projectExporter: ProjectExporter,
    modifier: Modifier = Modifier,
) {
    var isBlackAndWhite by remember { mutableStateOf(false) }
    var showRenderSettingsDialog by remember { mutableStateOf(false) }

    if (showRenderSettingsDialog) {
        RenderSettingsDialog(
            renderSettings = project.renderSettings,
            onDismiss = { showRenderSettingsDialog = false },
            onConfirm = { speed, power, type, invert ->
                updateRenderSettings(speed, power, type, project.renderSettings.threshold, invert)
                showRenderSettingsDialog = false
            }
        )
    }

    Column(
        modifier = modifier
                    .safeContentPadding()
                    //.imePadding()
        ,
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
            if (constraints.maxWidth > 0) {
                val workspaceAspectRatio = project.workspace.width / project.workspace.height

                val containerWidth = constraints.maxWidth.toFloat()
                val containerHeight = containerWidth / workspaceAspectRatio

                val scale = containerWidth / project.workspace.width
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
                            renderSettings = project.renderSettings,
                            relocateTargetImage = relocateTargetImage
                        )
                    }

                }
            }
        }

        // Lower 30% area containing the "Select Image" button and manual position/size controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
            ,
            contentAlignment = Alignment.Center
        ) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                ,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    //Text(
                    //    text = "Threshold: ${((project.renderSettings.threshold * 100f).coerceIn(0f, 100f)).toInt()}%"
                    //)
                    Slider(
                        value = project.renderSettings.threshold * 100f,
                        onValueChange = { newValue ->
                            updateRenderSettings(
                                project.renderSettings.speed,
                                project.renderSettings.power,
                                project.renderSettings.type,
                                newValue / 100f,
                                project.renderSettings.invert
                            )
                        },
                        valueRange = 0f..100f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Checkbox(
                            checked = isBlackAndWhite,
                            onCheckedChange = { isBlackAndWhite = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Preview")
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Checkbox(
                            checked = project.renderSettings.invert,
                            onCheckedChange = { isInv ->
                                updateRenderSettings(
                                    project.renderSettings.speed,
                                    project.renderSettings.power,
                                    project.renderSettings.type,
                                    project.renderSettings.threshold,
                                    isInv
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Invert")
                    }
                    Button(
                        onClick = {
                            imagePicker.pickImage(grayscale = isBlackAndWhite) { info ->
                                if (info != null) {
                                    setTargetImage(info)
                                }
                            }
                        },
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Select Image")
                    }
                    Button(
                        onClick = { showRenderSettingsDialog = true },
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Render Settings")
                    }
                    Button(
                        onClick = {
                            projectExporter.export()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Export")
                    }
                }

                project.target?.let { target ->
                    val area = target.workspaceArea

                    val xText = area.x.toString()
                    val yText = area.y.toString()
                    val wText = area.width.toString()
                    val hText = area.height.toString()
                    var keepAspectRatio by remember { mutableStateOf(true) }
                    var activeDialogField by remember { mutableStateOf<TargetField?>(null) }

                    activeDialogField?.let { field ->
                        val initialVal = when (field) {
                            TargetField.X -> xText
                            TargetField.Y -> yText
                            TargetField.Width -> wText
                            TargetField.Height -> hText
                        }
                        NumberInputDialog(
                            field = field,
                            initialValue = initialVal,
                            onDismiss = { activeDialogField = null },
                            onConfirm = { newVal ->
                                newVal.toFloatOrNull()?.let { value ->
                                    if (value >= 0f) {
                                        when (field) {
                                            TargetField.X -> relocateTargetImage(value, area.y)
                                            TargetField.Y -> relocateTargetImage(area.x, value)
                                            TargetField.Width -> {
                                                if (value > 0f) {
                                                    if (keepAspectRatio && area.height > 0f) {
                                                        val aspectRatio = area.width / area.height
                                                        val newHeight = value / aspectRatio
                                                        redimensionTargetImage(value, newHeight)
                                                    } else {
                                                        redimensionTargetImage(value, area.height)
                                                    }
                                                }
                                            }
                                            TargetField.Height -> {
                                                if (value > 0f) {
                                                    if (keepAspectRatio && area.width > 0f) {
                                                        val aspectRatio = area.width / area.height
                                                        val newWidth = value * aspectRatio
                                                        redimensionTargetImage(newWidth, value)
                                                    } else {
                                                        redimensionTargetImage(area.width, value)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                activeDialogField = null
                            }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeDialogField = TargetField.X }
                        ) {
                            TextField(
                                value = xText,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("X (mm)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { activeDialogField = TargetField.X }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeDialogField = TargetField.Y }
                        ) {
                            TextField(
                                value = yText,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Y (mm)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { activeDialogField = TargetField.Y }
                            )
                        }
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
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeDialogField = TargetField.Width }
                        ) {
                            TextField(
                                value = wText,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Width (mm)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { activeDialogField = TargetField.Width }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeDialogField = TargetField.Height }
                        ) {
                            TextField(
                                value = hText,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Height (mm)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { activeDialogField = TargetField.Height }
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class TargetField(val label: String) {
    X("X (mm)"),
    Y("Y (mm)"),
    Width("Width (mm)"),
    Height("Height (mm)")
}

@Composable
private fun NumberInputDialog(
    field: TargetField,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var textValue by remember(initialValue) {
        mutableStateOf(TextFieldValue(initialValue, selection = TextRange(initialValue.length)))
    }
    val focusRequester = remember { FocusRequester() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(field.label) },
        text = {
            TextField(
                value = textValue,
                onValueChange = { textValue = it },
                singleLine = true,
                label = { Text(field.label) },
                modifier = Modifier.focusRequester(focusRequester)
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(textValue.text) }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

@Composable
private fun RenderSettingsDialog(
    renderSettings: RenderSettings,
    onDismiss: () -> Unit,
    onConfirm: (Float, Float, ExportType, Boolean) -> Unit
) {
    var speedText by remember(renderSettings.speed) {
        mutableStateOf(TextFieldValue(renderSettings.speed.toString(), selection = TextRange(renderSettings.speed.toString().length)))
    }
    var powerText by remember(renderSettings.power) {
        mutableStateOf(TextFieldValue(renderSettings.power.toString(), selection = TextRange(renderSettings.power.toString().length)))
    }
    var exportType by remember(renderSettings.type) { mutableStateOf(renderSettings.type) }
    var invertState by remember(renderSettings.invert) { mutableStateOf(renderSettings.invert) }
    val focusRequester = remember { FocusRequester() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Render Settings") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = speedText,
                    onValueChange = { speedText = it },
                    singleLine = true,
                    label = { Text("Speed") },
                    modifier = Modifier.focusRequester(focusRequester)
                )
                TextField(
                    value = powerText,
                    onValueChange = { powerText = it },
                    singleLine = true,
                    label = { Text("Power") }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Type:")
                    Button(
                        onClick = { exportType = ExportType.GRAYSCALE },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (exportType == ExportType.GRAYSCALE) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    ) {
                        Text("Grayscale")
                    }
                    Button(
                        onClick = { exportType = ExportType.THRESHOLD },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (exportType == ExportType.THRESHOLD) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    ) {
                        Text("Threshold")
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Checkbox(
                        checked = invertState,
                        onCheckedChange = { invertState = it }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Invert")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val s = speedText.text.toFloatOrNull() ?: renderSettings.speed
                    val p = powerText.text.toFloatOrNull() ?: renderSettings.power
                    onConfirm(s, p, exportType, invertState)
                }
            ) {
                Text("Accept")
            }
        },
        dismissButton = {
            Button(
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
