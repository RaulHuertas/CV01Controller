package com.rhuertas.cv01controller

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    MaterialTheme {
        val imagePicker = rememberImagePicker()
        val projectStorage = rememberProjectStorage()
        val viewModel = remember(projectStorage) { LaserProjectViewModel(projectStorage) }
        val project by viewModel.project.collectAsState()
        val projectExporter = rememberProjectExporter(project)

        LaserCanvas(
            project = project,
            updateProject = viewModel::updateProject,
            setTargetImage = viewModel::setTargetImage,
            relocateTargetImage = viewModel::reloacteTargetImage,
            redimensionTargetImage = viewModel::redimensionTargetImage,
            updateRenderSettings = viewModel::updateRenderSettings,
            imagePicker = imagePicker,
            projectExporter = projectExporter,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
