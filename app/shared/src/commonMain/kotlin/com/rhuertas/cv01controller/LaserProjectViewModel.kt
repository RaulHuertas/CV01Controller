package com.rhuertas.cv01controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LaserProjectViewModel(
    private val projectStorage: ProjectStorage? = null
) : ViewModel() {

    private val initialProject = projectStorage?.load()?.project ?: LaserProject()

    private val _project = MutableStateFlow(initialProject)
    val project: StateFlow<LaserProject> = _project.asStateFlow()

    private fun updateAndSave(transform: (LaserProject) -> LaserProject) {
        _project.update { current ->
            val updated = transform(current)
            projectStorage?.save(PersistedProject(updated))
            updated
        }
    }

    fun updateProject(newProject: LaserProject) {
        _project.value = newProject
        projectStorage?.save(PersistedProject(newProject))
    }

    fun redimensionTargetImage(newWidth: Float, newHeight: Float) {
        updateAndSave { it.redimensionTargetImage(newWidth, newHeight) }
    }

    fun reloacteTargetImage(newX: Float, newY: Float) {
        updateAndSave { it.relocateTargetImage(newX, newY) }
    }

    fun updateImageUri(newUri: String) {
        updateAndSave { it.updateImageUri(newUri) }
    }

    fun setTargetImage(info: OriginalImageInfo) {
        updateAndSave { it.setTargetImage(info) }
    }

    fun updateRenderSettings(newSpeed: Float, newPower: Float, newType: ExportType, newThreshold: Float = _project.value.renderSettings.threshold, newInvert: Boolean = _project.value.renderSettings.invert) {
        updateAndSave { it.updateRenderSettings(newSpeed, newPower, newType, newThreshold, newInvert) }
    }
}
