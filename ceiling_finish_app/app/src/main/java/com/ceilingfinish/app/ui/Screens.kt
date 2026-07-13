package com.ceilingfinish.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ceilingfinish.app.data.model.*
import com.ceilingfinish.app.domain.LayoutValidator
import com.ceilingfinish.app.domain.LumensDistribution
import com.ceilingfinish.app.domain.PricingEstimator

/**
 * SCREEN 1: Input Phase - Collect Ceiling Dimensions & Workspace Constraints
 */
@Composable
fun DimensionInputScreen(
    onNext: (Ceiling) -> Unit
) {
    var lengthStr by remember { mutableStateOf("4.5") }
    var widthStr by remember { mutableStateOf("3.5") }
    var heightStr by remember { mutableStateOf("2.8") }
    var hasObstacles by remember { mutableStateOf(false) }
    var obstacleDesc by remember { mutableStateOf("") }
    var materialType by remember { mutableStateOf("Knauf Gypsum") }

    var validationError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("1. Room Dimensions & Constraints") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Enter physical dimensions of the ceiling room space:", fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = lengthStr,
                onValueChange = { lengthStr = it },
                label = { Text("Length (meters)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = widthStr,
                onValueChange = { widthStr = it },
                label = { Text("Width (meters)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = heightStr,
                onValueChange = { heightStr = it },
                label = { Text("Height (meters)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Divider()

            Text("Workspace Constraints", fontWeight = FontWeight.Bold)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = hasObstacles, onCheckedChange = { hasObstacles = it })
                Text("Room has obstacles (columns, pipes, low structural beam)")
            }

            if (hasObstacles) {
                OutlinedTextField(
                    value = obstacleDesc,
                    onValueChange = { obstacleDesc = it },
                    label = { Text("Describe obstacles") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text("Ceiling Base Material:")
            val materials = listOf("Knauf Gypsum", "Standard Plasterboard", "Concrete Slab", "Wood Beams")
            materials.forEach { mat ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (materialType == mat),
                        onClick = { materialType = mat }
                    )
                    Text(mat, modifier = Modifier.padding(start = 8.dp))
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = Color.Red,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    val l = lengthStr.toDoubleOrNull() ?: 0.0
                    val w = widthStr.toDoubleOrNull() ?: 0.0
                    val h = heightStr.toDoubleOrNull() ?: 0.0
                    val result = LayoutValidator.validateDimensions(l, w, h)
                    if (result.isValid) {
                        validationError = null
                        val ceiling = Ceiling(
                            length = l,
                            width = w,
                            height = h,
                            constraints = WorkspaceConstraints(
                                hasObstacles = hasObstacles,
                                obstacleDescription = obstacleDesc.takeIf { hasObstacles },
                                ceilingMaterialType = materialType
                            )
                        )
                        onNext(ceiling)
                    } else {
                        validationError = result.message
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Generate AI Standard Designs")
            }
        }
    }
}

/**
 * SCREEN 2: AI-Assisted Design Phase - Present 3 Standard Designs Based on Dimensions
 */
@Composable
fun StandardDesignsScreen(
    ceiling: Ceiling,
    onBack: () -> Unit,
    onSelectDesign: (DesignOption) -> Unit
) {
    // Generate standard designs based on ceiling dimensions
    val designs = remember(ceiling) {
        listOf(
            DesignOption(
                name = "Minimalist Knauf Flat",
                style = "Minimalist",
                description = "Perfect flat false ceiling utilizing Knauf CD/UD profiles. Minimal height loss (approx 5cm). Clean and modern.",
                standardTierPrice = ceiling.area * 40.0
            ),
            DesignOption(
                name = "Classic Multi-Level Coffered",
                style = "Classic",
                description = "Double layer perimeter stepped frame designed for elegant recessed ambient lighting. Increases perceived ceiling height.",
                standardTierPrice = ceiling.area * 65.0
            ),
            DesignOption(
                name = "Architectural Floating Canopy",
                style = "Modern",
                description = "A central suspended ceiling island panel offset from the walls with hidden LED strip tracks, creating a floating cloud effect.",
                standardTierPrice = ceiling.area * 85.0
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("2. AI-Assisted Designs") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "AI Recommendations for room of size ${ceiling.length}m x ${ceiling.width}m (${ceiling.area} m²):",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(designs) { design ->
                    Card(
                        elevation = 4.dp,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color.LightGray)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(design.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colors.primary)
                            Text("Style: ${design.style}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(design.description, fontSize = 14.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Approx Base Price: $${String.format("%.2f", design.standardTierPrice)}", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onSelectDesign(design) },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Select & Customize Lights")
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * SCREEN 3: User Input Phase - Custom Lighting Parameters
 */
@Composable
fun LightingRequirementsScreen(
    ceiling: Ceiling,
    selectedDesign: DesignOption,
    onBack: () -> Unit,
    onCalculateFinal: (List<Light>, List<LightingLine>) -> Unit
) {
    var lightCountStr by remember { mutableStateOf("6") }
    var lightPowerStr by remember { mutableStateOf("12") } // in Watts
    var lumensTargetStr by remember { mutableStateOf("4500") } // custom target lumens
    var lineCountStr by remember { mutableStateOf("1") }
    var lineLengthStr by remember { mutableStateOf("12.0") } // total meters

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("3. Lighting Configuration") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Customize lighting details for design: ${selectedDesign.name}", fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = lightCountStr,
                onValueChange = { lightCountStr = it },
                label = { Text("Number of Spotlights") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = lightPowerStr,
                onValueChange = { lightPowerStr = it },
                label = { Text("Power per Spotlight (Watts)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = lumensTargetStr,
                onValueChange = { lumensTargetStr = it },
                label = { Text("Total Target Lumens (e.g., 4500 lm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Divider()

            Text("Lighting Lines (LED Strips & Channels)", fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = lineCountStr,
                onValueChange = { lineCountStr = it },
                label = { Text("Number of Lighting Lines") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = lineLengthStr,
                onValueChange = { lineLengthStr = it },
                label = { Text("Total Length of Lines (meters)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val count = lightCountStr.toIntOrNull() ?: 0
                    val watts = lightPowerStr.toDoubleOrNull() ?: 0.0
                    val spotlights = listOf(Light(count = count, powerWatts = watts, lumens = watts * 85.0))

                    val linesCount = lineCountStr.toIntOrNull() ?: 0
                    val len = lineLengthStr.toDoubleOrNull() ?: 0.0
                    val lightingLines = if (linesCount > 0 && len > 0.0) {
                        listOf(LightingLine(lengthMeters = len, powerWattsPerMeter = 9.6, lumensPerMeter = 800.0))
                    } else {
                        emptyList()
                    }
                    onCalculateFinal(spotlights, lightingLines)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Calculate Final Design & Pricing")
            }
        }
    }
}

/**
 * SCREEN 4: Final Design & Three-Tier Pricing Screen
 */
@Composable
fun FinalDesignsPricingScreen(
    ceiling: Ceiling,
    selectedDesign: DesignOption,
    spotlights: List<Light>,
    lightingLines: List<LightingLine>,
    onBack: () -> Unit,
    onExportPlan: (String) -> Unit
) {
    val pricingTiers = remember(ceiling, spotlights, lightingLines) {
        PricingEstimator.estimateThreeTiers(ceiling, spotlights, lightingLines)
    }

    val totalTargetLumens = LumensDistribution.calculateTargetLumens(ceiling.area)
    val lumenEvaluation = remember(totalTargetLumens, spotlights, lightingLines) {
        LumensDistribution.evaluateLumenAdequacy(totalTargetLumens, spotlights, lightingLines)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("4. Final Design & Estimates") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Final Project Estimation Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Lumen Evaluation Card
            Card(
                backgroundColor = Color(0xFFF1F8E9),
                modifier = Modifier.fillMaxWidth(),
                elevation = 2.dp
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = "Lumen Info", tint = Color(0xFF558B2F))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            "Lighting Adequacy: ${String.format("%.1f", lumenEvaluation.adequacyPercentage)}%",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF33691E)
                        )
                        Text(lumenEvaluation.recommendation, fontSize = 13.sp, color = Color(0xFF558B2F))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Estimated Budgets (3 Price Tiers):", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(pricingTiers) { tier ->
                    Card(
                        elevation = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, Color.LightGray)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(tier.tierName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colors.primary)
                            Text(tier.description, fontSize = 13.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Materials Cost:")
                                Text("$${tier.costDetails.materialCost}", fontWeight = FontWeight.SemiBold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Labor Cost:")
                                Text("$${tier.costDetails.laborCost}", fontWeight = FontWeight.SemiBold)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Lighting Fixtures Cost:")
                                Text("$${tier.costDetails.lightingCost}", fontWeight = FontWeight.SemiBold)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Total Estimated Cost:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("$${tier.costDetails.totalCost}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onExportPlan("JSON") },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Export Design Plan to JSON & PDF")
            }
        }
    }
}
