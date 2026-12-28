package com.rhuertas.cv01controller

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ProjectPersistenceTest {

    @Test
    fun persistedProjectRoundTrips() {
        val project = PersistedProject(
            project = LaserProject(
                target = TargetImage(
                    originalImage = OriginalImageInfo(
                        physical_width = 42.5f,
                        physical_height = 50.5f,
                        pixelsW = 1200f,
                        pixelsH = 800f,
                        uri = "file:///example.png",
                    ),
                    workspaceArea = WorkspaceArea(
                        width = 42.5f,
                        height = 50.5f,
                        x = 10f,
                        y = 20f,
                    ),
                ),
                laserSpecs = LaserWorkspaceSpecs(
                    width = 170f,
                    height = 200f,
                    name = "CV01",
                    xPrecision = 0.1f,
                    yPrecision = 0.1f,
                ),
                renderSettings = RenderSettings(
                    speed = 0.75f,
                    power = 0.25f,
                ),
            ),
        )

        val restored = decodePersistedProject(encodePersistedProject(project))

        assertNotNull(restored)
        assertEquals(project, restored)
    }

    @Test
    fun invalidPersistedProjectReturnsNull() {
        assertNull(decodePersistedProject("not-json"))
    }
}
