package com.rhuertas.cv01controller

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GCodeGeneratorTest {

    @Test
    fun testClippingInsideWorkspace() {
        val target = TargetImage(
            originalImage = OriginalImageInfo(100f, 100f, 100f, 100f, "test.png"),
            workspaceArea = WorkspaceArea(50f, 50f, 10f, 10f)
        )
        val workspace = LaserWorkspaceSpecs(170f, 200f, "CV01", 0.1f, 0.1f)
        val clipped = clipImageToWorkspace(target, workspace)
        assertNotNull(clipped)
        assertEquals(10f, clipped.x)
        assertEquals(10f, clipped.y)
        assertEquals(50f, clipped.width)
        assertEquals(50f, clipped.height)
    }

    @Test
    fun testClippingPartiallyOutside() {
        val target = TargetImage(
            originalImage = OriginalImageInfo(100f, 100f, 100f, 100f, "test.png"),
            workspaceArea = WorkspaceArea(100f, 100f, -20f, -20f)
        )
        val workspace = LaserWorkspaceSpecs(170f, 200f, "CV01", 0.1f, 0.1f)
        val clipped = clipImageToWorkspace(target, workspace)
        assertNotNull(clipped)
        assertEquals(0f, clipped.x)
        assertEquals(0f, clipped.y)
        assertEquals(80f, clipped.width)
        assertEquals(80f, clipped.height)
    }

    @Test
    fun testClippingCompletelyOutside() {
        val target = TargetImage(
            originalImage = OriginalImageInfo(100f, 100f, 100f, 100f, "test.png"),
            workspaceArea = WorkspaceArea(50f, 50f, 200f, 250f)
        )
        val workspace = LaserWorkspaceSpecs(170f, 200f, "CV01", 0.1f, 0.1f)
        val clipped = clipImageToWorkspace(target, workspace)
        assertNull(clipped)
    }

    @Test
    fun testGCodeGenerationBasic() {
        val project = LaserProject(
            target = TargetImage(
                originalImage = OriginalImageInfo(100f, 100f, 100f, 100f, "test.png"),
                workspaceArea = WorkspaceArea(1f, 1f, 0f, 0f)
            ),
            workspace = LaserWorkspaceSpecs(170f, 200f, "CV01", 1.0f, 1.0f),
            renderSettings = RenderSettings(speed = 0.5f, power = 0.5f, type = ExportType.GRAYSCALE, threshold = 0.5f)
        )
        val gcode = generateGCode(project)
        assertNotNull(gcode)
        assert(gcode.contains("G28"))
        assert(gcode.contains("M106 S130"))
        assert(gcode.contains("M107"))
        assert(gcode.contains("M0"))
    }

    @Test
    fun testGCodeGenerationZeroIntensitySkip() {
        val project = LaserProject(
            target = TargetImage(
                originalImage = OriginalImageInfo(100f, 100f, 100f, 100f, "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="),
                workspaceArea = WorkspaceArea(10f, 10f, 0f, 0f)
            ),
            workspace = LaserWorkspaceSpecs(100f, 100f, "CV01", 1.0f, 1.0f),
            renderSettings = RenderSettings(speed = 0.5f, power = 0.5f, type = ExportType.THRESHOLD, threshold = 1.0f)
        )
        val gcode = generateGCode(project)
        assertNotNull(gcode)
        assert(gcode.contains("G0"))
        assert(gcode.contains("M107"))
    }

    @Test
    fun testGCodeGenerationInvert() {
        val project = LaserProject(
            target = TargetImage(
                originalImage = OriginalImageInfo(100f, 100f, 100f, 100f, "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="),
                workspaceArea = WorkspaceArea(10f, 10f, 0f, 0f)
            ),
            workspace = LaserWorkspaceSpecs(100f, 100f, "CV01", 1.0f, 1.0f),
            renderSettings = RenderSettings(speed = 0.5f, power = 0.5f, type = ExportType.THRESHOLD, threshold = 1.0f, invert = true)
        )
        val gcode = generateGCode(project)
        assertNotNull(gcode)
        assert(gcode.contains("M106"))
    }

    @Test
    fun testGCodeGenerationBidirectional() {
        val project = LaserProject(
            target = TargetImage(
                originalImage = OriginalImageInfo(100f, 100f, 100f, 100f, "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAIAAAACCAYAAABytg0kAAAAEUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg=="),
                workspaceArea = WorkspaceArea(10f, 10f, 0f, 0f)
            ),
            workspace = LaserWorkspaceSpecs(100f, 100f, "CV01", 1.0f, 1.0f),
            renderSettings = RenderSettings(speed = 0.5f, power = 0.5f, type = ExportType.GRAYSCALE, threshold = 0.5f)
        )
        val gcode = generateGCode(project)
        assertNotNull(gcode)
        assert(gcode.contains("G0 Y"))
    }

    @Test
    fun testGrayscaleContrastAlgorithm() {
        val lowThresholdResult = applyGrayscaleContrast(128, 0.2f, false)
        val highThresholdResult = applyGrayscaleContrast(128, 0.8f, false)
        val neutralResult = applyGrayscaleContrast(128, 0.5f, false)
        assertEquals(128, neutralResult)
        assert(lowThresholdResult > 128)
        assert(highThresholdResult < 128)
    }
}
