package com.example

import com.example.model.EqPresetCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun presetCurveMapsAccuratelyAcrossBandCounts() {
        val bassPreset = EqPresetCatalog.allPresets.first { it.name == "Bass" }
        val fiveBands = EqPresetCatalog.mapCurveToBandCount(
            curve = bassPreset.curve,
            bandCount = 5,
            minMb = -1500,
            maxMb = 1500
        )
        assertEquals(5, fiveBands.size)
        assertTrue(fiveBands[0] > fiveBands[4])

        val tenBands = EqPresetCatalog.mapCurveToBandCount(
            curve = bassPreset.curve,
            bandCount = 10,
            minMb = -1500,
            maxMb = 1500
        )
        assertEquals(10, tenBands.size)
        assertTrue(tenBands[0] > tenBands[9])
    }
}
