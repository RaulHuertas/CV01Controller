package com.rhuertas.cv01controller

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class LaserProjectViewModelTest {

    @Test
    fun testViewModelInitializationAndUpdates() {
        val initialTarget = TargetImage(
            originalImage = OriginalImageInfo(100f, 100f, 10f, 10f, "old.png"),
            workspaceArea = WorkspaceArea(100f, 100f, 0f, 0f)
        )
        val fakeStorage = object : ProjectStorage {
            var stored: PersistedProject? = PersistedProject(LaserProject(target = initialTarget))
            override fun load(): PersistedProject? = stored
            override fun save(project: PersistedProject) {
                stored = project
            }
        }

        val viewModel = LaserProjectViewModel(fakeStorage)
        assertNotNull(viewModel.project.value.target)

        viewModel.updateImageUri("test_uri.png")
        assertEquals("test_uri.png", viewModel.project.value.target?.originalImage?.uri)

        val newInfo = OriginalImageInfo(50f, 60f, 500f, 600f, "new_image.png")
        viewModel.setTargetImage(newInfo)
        assertEquals("new_image.png", viewModel.project.value.target?.originalImage?.uri)
        assertEquals(50f, viewModel.project.value.target?.workspaceArea?.width)
        assertEquals(60f, viewModel.project.value.target?.workspaceArea?.height)
        assertEquals(0f, viewModel.project.value.target?.workspaceArea?.x)
        assertEquals(0f, viewModel.project.value.target?.workspaceArea?.y)

        // Test large image fitting within workspace bounds and positioning at 0,0
        val largeInfo = OriginalImageInfo(500f, 1000f, 5000f, 10000f, "large_image.png")
        viewModel.setTargetImage(largeInfo)
        val targetArea = viewModel.project.value.target?.workspaceArea
        assertNotNull(targetArea)
        assertEquals(0f, targetArea.x)
        assertEquals(0f, targetArea.y)
        assertEquals(160f, targetArea.height) // constrained by max workspace height (160f)
        assertEquals(80f, targetArea.width) // constrained proportionally (500/1000 * 160 = 80)
    }
}
