package com.ceilingfinish.app.utils

import com.ceilingfinish.app.data.model.Ceiling
import com.ceilingfinish.app.data.model.DesignOption
import com.ceilingfinish.app.data.model.Light
import com.ceilingfinish.app.data.model.LightingLine

/**
 * Handles importing and exporting layout plans and pricing models to standard exportable formats (JSON or simulated PDF).
 */
object Exporter {

    /**
     * Serializes the ceiling layout configuration and pricing tiers into a structured JSON payload
     * that can be sent to standard backends or saved as a local backup file (.json).
     */
    fun exportToJson(
        ceiling: Ceiling,
        designOption: DesignOption,
        spotlights: List<Light>,
        lightingLines: List<LightingLine>
    ): String {
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"version\": 1,\n")
        sb.append("  \"ceiling_details\": {\n")
        sb.append("    \"id\": \"${ceiling.id}\",\n")
        sb.append("    \"length_meters\": ${ceiling.length},\n")
        sb.append("    \"width_meters\": ${ceiling.width},\n")
        sb.append("    \"height_meters\": ${ceiling.height},\n")
        sb.append("    \"area_m2\": ${ceiling.area},\n")
        sb.append("    \"perimeter_m\": ${ceiling.perimeter},\n")
        sb.append("    \"material\": \"${ceiling.constraints.ceilingMaterialType}\"\n")
        sb.append("  },\n")
        sb.append("  \"selected_design\": {\n")
        sb.append("    \"name\": \"${designOption.name}\",\n")
        sb.append("    \"style\": \"${designOption.style}\"\n")
        sb.append("  },\n")
        sb.append("  \"lighting_configuration\": {\n")
        sb.append("    \"spotlights_count\": ${spotlights.sumOf { it.count }},\n")
        sb.append("    \"lighting_lines_total_meters\": ${lightingLines.sumOf { it.lengthMeters }}\n")
        sb.append("  }\n")
        sb.append("}")
        return sb.toString()
    }

    /**
     * Mocks the generation of a professional, print-ready PDF estimate document containing client billing info.
     */
    fun exportToPdfReport(
        ceiling: Ceiling,
        designOption: DesignOption,
        estimatedTotal: Double
    ): String {
        return """
            ==================================================
                 KNAUF-STYLE CEILING DESIGN & INSTALLATION ESTIMATE
            ==================================================
            Project Reference ID: ${ceiling.id.take(8).uppercase()}
            Room Dimensions:      ${ceiling.length}m x ${ceiling.width}m
            Total Surface Area:   ${ceiling.area} sq m
            Perimeter Profile:    ${ceiling.perimeter} m
            Base Material:        ${ceiling.constraints.ceilingMaterialType}
            --------------------------------------------------
            Selected Theme:       ${designOption.name} Style
            Total Estimated Cost: $${String.format("%.2f", estimatedTotal)}
            --------------------------------------------------
            Generated via Ceiling Finish AI Specialist Android App.
            ==================================================
        """.trimIndent()
    }
}
