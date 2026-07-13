package com.ceilingfinish.app

import com.ceilingfinish.app.data.model.*
import com.ceilingfinish.app.domain.*
import com.ceilingfinish.app.utils.Exporter
import org.junit.Assert.*
import org.junit.Test

class AlgorithmsTest {

    @Test
    fun testLayoutValidator() {
        // Valid case
        val res1 = LayoutValidator.validateDimensions(4.0, 3.0, 2.7)
        assertTrue(res1.isValid)
        assertNull(res1.message)

        // Invalid: Low height
        val res2 = LayoutValidator.validateDimensions(4.0, 3.0, 1.8)
        assertFalse(res2.isValid)
        assertEquals("Ceiling height is too low (minimum 2.0m required for safety/comfort).", res2.message)

        // Invalid: Zero dimension
        val res3 = LayoutValidator.validateDimensions(0.0, 3.0, 2.5)
        assertFalse(res3.isValid)

        // Warning/Aspect ratio
        val res4 = LayoutValidator.validateDimensions(12.0, 2.0, 2.8)
        assertTrue(res4.isValid)
        assertNotNull(res4.message)
        assertTrue(res4.message!!.contains("Warning: High aspect ratio"))
    }

    @Test
    fun testLumensDistribution() {
        val area = 15.0 // 5m x 3m
        val target = LumensDistribution.calculateTargetLumens(area, 200.0) // 15 * 200 = 3000
        assertEquals(3000.0, target, 0.001)

        val lights = listOf(Light(count = 4, powerWatts = 10.0, lumens = 800.0)) // 3200 lm
        val evaluation = LumensDistribution.evaluateLumenAdequacy(target, lights, emptyList())

        assertEquals(3200.0, evaluation.totalCalculatedLumens, 0.001)
        assertTrue(evaluation.adequacyPercentage >= 100.0)
        assertEquals("Optimal lighting level achieved.", evaluation.recommendation)
    }

    @Test
    fun testSpotlightGridGeneration() {
        val grid = LumensDistribution.generateSpotlightGrid(4.0, 3.0, 4)
        assertEquals(4, grid.size)
        // Verify coordinates are distributed inside the room bounds
        for (coord in grid) {
            assertTrue(coord.first > 0 && coord.first < 4.0)
            assertTrue(coord.second > 0 && coord.second < 3.0)
        }
    }

    @Test
    fun testPricingEstimator() {
        val ceiling = Ceiling(length = 5.0, width = 4.0, height = 2.8) // area = 20, perimeter = 18
        val lights = listOf(Light(count = 6, powerWatts = 10.0, lumens = 800.0))
        val lines = listOf(LightingLine(lengthMeters = 10.0))

        val tiers = PricingEstimator.estimateThreeTiers(ceiling, lights, lines)
        assertEquals(3, tiers.size)

        val lowTier = tiers.find { it.tierName.contains("Low") }
        assertNotNull(lowTier)
        assertTrue(lowTier!!.costDetails.totalCost > 0)

        val highTier = tiers.find { it.tierName.contains("High") }
        assertNotNull(highTier)
        assertTrue(highTier!!.costDetails.totalCost > lowTier.costDetails.totalCost)
    }

    @Test
    fun testExporterOutputs() {
        val ceiling = Ceiling(length = 3.0, width = 3.0, height = 2.5)
        val design = DesignOption(name = "Modern Coffered", style = "Modern", description = "", standardTierPrice = 200.0)

        val json = Exporter.exportToJson(ceiling, design, emptyList(), emptyList())
        assertTrue(json.contains("ceiling_details"))
        assertTrue(json.contains("\"area_m2\": 9.0"))

        val pdf = Exporter.exportToPdfReport(ceiling, design, 450.0)
        assertTrue(pdf.contains("KNAUF-STYLE CEILING DESIGN"))
        assertTrue(pdf.contains("$450.00"))
    }
}
