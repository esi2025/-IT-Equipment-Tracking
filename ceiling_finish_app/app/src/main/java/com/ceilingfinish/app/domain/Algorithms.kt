package com.ceilingfinish.app.domain

import com.ceilingfinish.app.data.model.*
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Validates ceiling layout dimensions, proportions, and installation space feasibility.
 */
object LayoutValidator {

    /**
     * Checks if the physical size and ratio are buildable with standard Knauf/Plasterboard profiles.
     * Standard profiles are 3m or 4m. Extremely narrow rooms or excessively wide rooms need special care.
     */
    fun validateDimensions(length: Double, width: Double, height: Double): ValidationResult {
        if (length <= 0 || width <= 0 || height <= 0) {
            return ValidationResult(isValid = false, "Dimensions must be greater than 0.")
        }
        if (length < 1.0 || width < 1.0) {
            return ValidationResult(isValid = false, "Minimum recommended dimension for ceiling installation is 1.0m.")
        }
        if (height < 2.0) {
            return ValidationResult(isValid = false, "Ceiling height is too low (minimum 2.0m required for safety/comfort).")
        }

        val ratio = if (length > width) length / width else width / length
        if (ratio > 5.0) {
            return ValidationResult(
                isValid = true,
                "Warning: High aspect ratio ($ratio:1). Rigid expansion joints and longitudinal metal frame reinforcement will be required."
            )
        }

        return ValidationResult(isValid = true)
    }
}

/**
 * Distributes light sources and calculates total lumen levels based on architectural layout
 * and recommended lighting targets (e.g., standard residential living is ~150-300 lux, kitchens 300-500 lux).
 */
object LumensDistribution {

    /**
     * Calculates the required total lumens based on room area and desired lux target.
     * Formula: Lumens = Lux * Area (Square Meters)
     */
    fun calculateTargetLumens(area: Double, luxTarget: Double = 250.0): Double {
        return area * luxTarget
    }

    /**
     * Checks if user's custom lighting choices meet the safety/design target lumens.
     */
    fun evaluateLumenAdequacy(
        targetLumens: Double,
        spotlights: List<Light>,
        lightingLines: List<LightingLine>
    ): LumenEvaluation {
        var totalSpotlightLumens = 0.0
        for (light in spotlights) {
            val lightLumens = if (light.lumens > 0) {
                light.lumens
            } else {
                light.powerWatts * 80.0 // Default assumption of 80 lm/W for standard residential LEDs
            }
            totalSpotlightLumens += lightLumens * light.count
        }

        var totalLineLumens = 0.0
        for (line in lightingLines) {
            val lineLumens = if (line.lumensPerMeter > 0) {
                line.lumensPerMeter * line.lengthMeters
            } else {
                line.powerWattsPerMeter * 90.0 * line.lengthMeters // Default assumption of 90 lm/W for quality strip
            }
            totalLineLumens += lineLumens
        }

        val overallLumens = totalSpotlightLumens + totalLineLumens
        val percentageOfTarget = if (targetLumens > 0) (overallLumens / targetLumens) * 100.0 else 100.0

        val recommendation = when {
            percentageOfTarget < 75.0 -> "Under-lit! Consider adding more spotlights or a secondary LED perimeter line."
            percentageOfTarget > 150.0 -> "Extremely bright! Recommend installing a trailing-edge dimmer system."
            else -> "Optimal lighting level achieved."
        }

        return LumenEvaluation(
            totalCalculatedLumens = overallLumens,
            targetLumens = targetLumens,
            adequacyPercentage = percentageOfTarget,
            recommendation = recommendation
        )
    }

    /**
     * Recommends a standard aesthetic grid layout for spotlights.
     * Distributes spotlights evenly in rows and columns based on a room's aspect ratio.
     */
    fun generateSpotlightGrid(length: Double, width: Double, spotlightCount: Int): List<Pair<Double, Double>> {
        if (spotlightCount <= 0) return emptyList()

        val ratio = length / width
        // Estimate rows and columns
        val colsRaw = sqrt(spotlightCount * ratio)
        var cols = Math.round(colsRaw).toInt().coerceAtLeast(1)
        var rows = Math.round(spotlightCount.toDouble() / cols).toInt().coerceAtLeast(1)

        // Adjust to match the requested spotlight count exactly
        if (cols * rows < spotlightCount) {
            if (length > width) cols++ else rows++
        }

        val coordinates = mutableListOf<Pair<Double, Double>>()
        val dx = length / (cols + 1)
        val dy = width / (rows + 1)

        for (c in 1..cols) {
            for (r in 1..rows) {
                if (coordinates.size < spotlightCount) {
                    coordinates.add(Pair(c * dx, r * dy))
                }
            }
        }
        return coordinates
    }
}

/**
 * Validates physical and financial consistency of the configuration plans.
 */
object PlanValidation {

    /**
     * Checks if the requested custom configurations fit the ceiling perimeter and bounds safely.
     */
    fun validatePlanFeasibility(ceiling: Ceiling, designOption: DesignOption): ValidationResult {
        // Validation 1: Lighting line total length shouldn't exceed ceiling outline unless multicove
        val totalLineLength = designOption.recommendedLightingLines.sumOf { it.lengthMeters }
        val perimeter = ceiling.perimeter

        if (totalLineLength > perimeter * 2.5) {
            return ValidationResult(
                isValid = false,
                "Requested lighting line length ($totalLineLength m) exceeds structural capacity of the ceiling perimeter ($perimeter m)."
            )
        }

        // Validation 2: Access & Obstacles check
        if (ceiling.constraints.hasObstacles && ceiling.constraints.ceilingMaterialType.lowercase() == "concrete") {
            return ValidationResult(
                isValid = true,
                "Warning: Installing under concrete with known obstacles. Special Hilti anchors and profile levelling hangers will be required."
            )
        }

        return ValidationResult(isValid = true)
    }
}

/**
 * Computes exact estimates across Low (Standard), Medium (Comfort/Design), and High (Premium Lux) price points.
 * Leverages material counts, labor standards, and lighting complexity factors.
 */
object PricingEstimator {

    private const val BASE_LABOR_RATE_M2 = 25.0 // Cost per m2
    private const val BASE_MATERIAL_RATE_M2 = 18.0 // Basic Knauf board + profiles per m2

    /**
     * Calculates the pricing estimates.
     */
    fun estimateThreeTiers(
        ceiling: Ceiling,
        spotlights: List<Light>,
        lightingLines: List<LightingLine>
    ): List<PriceTier> {
        val area = ceiling.area
        val perimeter = ceiling.perimeter

        // Calculate direct lighting itemized cost
        val spotlightCost = spotlights.sumOf { it.count * (if (it.powerWatts > 0) it.powerWatts * 2.5 else 15.0) }
        val lineCost = lightingLines.sumOf { it.lengthMeters * (if (it.powerWattsPerMeter > 0) it.powerWattsPerMeter * 3.5 else 20.0) }
        val baseLightingCost = spotlightCost + lineCost

        // Tier 1: Low (Basic Flat, simple profile, standard plasterboard)
        val lowMaterial = (area * BASE_MATERIAL_RATE_M2) + (perimeter * 5.0)
        val lowLabor = (area * BASE_LABOR_RATE_M2)
        val lowCostDetails = CostDetails(
            materialCost = Math.round(lowMaterial * 100.0) / 100.0,
            laborCost = Math.round(lowLabor * 100.0) / 100.0,
            lightingCost = Math.round(baseLightingCost * 100.0) / 100.0
        )

        // Tier 2: Medium (Moisture-resistant boards, suspended multi-level ceiling grid, integrated light pockets)
        val medMaterial = (area * BASE_MATERIAL_RATE_M2 * 1.5) + (perimeter * 8.5)
        val medLabor = (area * BASE_LABOR_RATE_M2 * 1.6) + (perimeter * 12.0)
        val medCostDetails = CostDetails(
            materialCost = Math.round(medMaterial * 100.0) / 100.0,
            laborCost = Math.round(medLabor * 100.0) / 100.0,
            lightingCost = Math.round(baseLightingCost * 1.2 * 100.0) / 100.0 // Premium wiring + dimmers
        )

        // Tier 3: High (Fire-resistant / Acoustic Knauf Cleaneo panels, floating design, custom shadows gaps)
        val highMaterial = (area * BASE_MATERIAL_RATE_M2 * 2.8) + (perimeter * 15.0)
        val highLabor = (area * BASE_LABOR_RATE_M2 * 2.5) + (perimeter * 25.0)
        val highCostDetails = CostDetails(
            materialCost = Math.round(highMaterial * 100.0) / 100.0,
            laborCost = Math.round(highLabor * 100.0) / 100.0,
            lightingCost = Math.round(baseLightingCost * 1.6 * 100.0) / 100.0 // Advanced smart home integration / high-end drivers
        )

        return listOf(
            PriceTier(
                tierName = "Low (Standard Flat)",
                description = "Perfect flat plasterboard ceiling with standard perimeter metal frame, taped and filled joints, ready for paint.",
                costDetails = lowCostDetails
            ),
            PriceTier(
                tierName = "Medium (Modern Coffered)",
                description = "Multi-level recessed ceiling with plasterboard light coves, offering premium shadow profiles and integrated wiring.",
                costDetails = medCostDetails
            ),
            PriceTier(
                tierName = "High (Aesthetic/Acoustic Luxury)",
                description = "Sophisticated architectural ceiling utilizing premium acoustic drywall, complex curved floating frames, and high-density light recesses.",
                costDetails = highCostDetails
            )
        )
    }
}

/**
 * Result of plan or layout validation check.
 */
data class ValidationResult(
    val isValid: Boolean,
    val message: String? = null
)

/**
 * Result of lighting/lumen evaluation check.
 */
data class LumenEvaluation(
    val totalCalculatedLumens: Double,
    val targetLumens: Double,
    val adequacyPercentage: Double,
    val recommendation: String
)
