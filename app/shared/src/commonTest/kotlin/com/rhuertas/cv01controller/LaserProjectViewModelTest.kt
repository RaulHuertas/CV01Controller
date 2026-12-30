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
    }
}
