package com.rhuertas.cv01controller

import kotlinx.serialization.Serializable

@Serializable
data class OriginalImageInfo(
    //physical dimensions of the image in millimeters
    val physical_width: Float,
    val physical_height: Float,
    //number of pixels in the image
    val pixelsW: Float,
    val pixelsH: Float,
    //path to the image file, can be a local path or a URL
    val uri: String
)

@Serializable
data class WorkspaceArea(
    val width: Float,
    val height: Float,
    val x: Float,
    val y: Float,
)

@Serializable
data class TargetImage(
    val originalImage: OriginalImageInfo,
    //Display parameters
    val workspaceArea: WorkspaceArea,
)

enum class ExportType{
    THRESHOLD,
    GRAYSCALE,
}

@Serializable
data class RenderSettings(
    //Laser operation parameters
    val speed: Float = 0.5f,
    val power: Float = 0.5f,
    val type: ExportType = ExportType.GRAYSCALE,
    val threshold: Float = 0.5f,
    val invert: Boolean = false,
)

@Serializable
data class LaserWorkspaceSpecs(
    val width: Float,
    val height: Float,
    val name: String,
    val xPrecision: Float,
    val yPrecision: Float
)

@Serializable
data class LaserProject(
    val target: TargetImage? = null,
    val workspace: LaserWorkspaceSpecs = LaserWorkspaceSpecs(
        width = 170f,height=200f,
        name="CV01",
        xPrecision=0.1f,
        yPrecision=0.1f
    ),
    val renderSettings: RenderSettings = RenderSettings(
        speed = 0.5f,
        power = 0.5f,
        type = ExportType.GRAYSCALE,
        threshold = 0.5f,
        invert = true,
    )
) {
    fun redimensionTargetImage(newWidth: Float, newHeight: Float): LaserProject {
        val target = target ?: return this
        val originalImage = target.originalImage
        val workspaceArea = target.workspaceArea

        val newWorkspaceArea = WorkspaceArea(
            width = newWidth,
            height = newHeight,
            x = workspaceArea.x,
            y = workspaceArea.y
        )

        return copy(target = TargetImage(originalImage, newWorkspaceArea))
    }

    fun relocateTargetImage(newX: Float, newY: Float): LaserProject {
        val target = target ?: return this
        val originalImage = target.originalImage
        val workspaceArea = target.workspaceArea

        val newWorkspaceArea = WorkspaceArea(
            width = workspaceArea.width,
            height = workspaceArea.height,
            x = newX,
            y = newY
        )

        return copy(target = TargetImage(originalImage, newWorkspaceArea))
    }

    fun updateImageUri(newUri: String): LaserProject {
        val target = target ?: return this
        val originalImage = target.originalImage
        val workspaceArea = target.workspaceArea

        val newOriginalImage = OriginalImageInfo(
            physical_width = originalImage.physical_width,
            physical_height = originalImage.physical_height,
            pixelsW = originalImage.pixelsW,
            pixelsH = originalImage.pixelsH,
            uri = newUri
        )

        return copy(target = TargetImage(newOriginalImage, workspaceArea))
    }

    fun setTargetImage(info: OriginalImageInfo): LaserProject {
        var w = info.physical_width
        var h = info.physical_height
        if (w>this.workspace.width){
           val fix_scale = workspace.width / w;
           w = workspace.width
           h = h*fix_scale
        }
        if (h>this.workspace.height){
            val fix_scale = workspace.height / h;
            h = workspace.height;
            w = w*fix_scale
        }

        val newWorkspaceArea = WorkspaceArea(
            width = w,
            height = h,
            x = 0f,
            y = 0f
        )
        return copy(target = TargetImage(originalImage = info, workspaceArea = newWorkspaceArea))
    }

    fun updateRenderSettings(newSpeed: Float, newPower: Float, newType: ExportType, newThreshold: Float = renderSettings.threshold, newInvert: Boolean = renderSettings.invert): LaserProject {
        return copy(renderSettings = renderSettings.copy(speed = newSpeed, power = newPower, type = newType, threshold = newThreshold, invert = newInvert))
    }

}