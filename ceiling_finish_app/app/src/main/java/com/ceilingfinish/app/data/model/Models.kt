package com.ceilingfinish.app.data.model

import java.util.UUID

/**
 * Representation of the workspace constraints or limitations of the room.
 */
data class WorkspaceConstraints(
    val hasObstacles: Boolean = false,
    val obstacleDescription: String? = null,
    val ceilingMaterialType: String = "Plasterboard", // Plasterboard, Knauf, Concrete, Wood
    val accessRestrictions: String? = null
)

/**
 * Core model representing the physical dimensions and metadata of the ceiling.
 */
data class Ceiling(
    val id: String = UUID.randomUUID().toString(),
    val length: Double, // in meters
    val width: Double,  // in meters
    val height: Double, // in meters
    val area: Double = length * width,
    val perimeter: Double = 2 * (length + width),
    val constraints: WorkspaceConstraints = WorkspaceConstraints()
)

/**
 * Model representing individual lights (e.g. spotlights, chandeliers) to be integrated.
 */
data class Light(
    val id: String = UUID.randomUUID().toString(),
    val powerWatts: Double = 0.0,
    val lumens: Double = 0.0,
    val type: String = "LED Spotlight", // Spotlight, Pendant, Chandelier, Strip
    val count: Int = 1
)

/**
 * Model representing decorative lighting lines (e.g., LED strip channels, Knauf light coves).
 */
data class LightingLine(
    val id: String = UUID.randomUUID().toString(),
    val lengthMeters: Double,
    val powerWattsPerMeter: Double = 4.8,
    val lumensPerMeter: Double = 400.0,
    val location: String = "Perimeter" // Perimeter, Center, Coffered Edge
)

/**
 * Details of costs associated with a design option under a specific price tier.
 */
data class CostDetails(
    val materialCost: Double,
    val laborCost: Double,
    val lightingCost: Double,
    val totalCost: Double = materialCost + laborCost + lightingCost
)

/**
 * Price tiers representation: Low (Basic/Standard), Medium (Premium/Coffered), High (Luxury/Custom).
 */
data class PriceTier(
    val tierName: String, // Low, Medium, High
    val description: String,
    val costDetails: CostDetails
)

/**
 * Represents a compiled ceiling design option with structural configurations,
 * lighting configurations, and multi-tier pricing.
 */
data class DesignOption(
    val id: String = UUID.randomUUID().toString(),
    val name: String, // e.g., "Minimalist Knauf Flat", "Classic Coffered", "Multi-level Floating Ceiling"
    val description: String,
    val style: String, // Minimalist, Classic, Modern, Architectural
    val standardTierPrice: Double, // Baseline reference price
    val isAestheticChoice: Boolean = true,
    val priceTiers: List<PriceTier> = emptyList(),
    val recommendedLightingLines: List<LightingLine> = emptyList(),
    val recommendedSpotlights: List<Light> = emptyList()
)

/**
 * Mock/Structure for network API responses (e.g., if delegating AI suggestions to a backend/LLM)
 */
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val errorMessage: String? = null
)
