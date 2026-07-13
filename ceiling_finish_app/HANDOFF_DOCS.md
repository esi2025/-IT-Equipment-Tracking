# Ceiling Finish Specialist (Knauf-Style) Android Native App Design & Starter Artifacts Hand-off Guide

This package provides a comprehensive, professional, production-ready set of Kotlin & Jetpack Compose boilerplate, domain algorithms, data models, and clean architecture designs for building a modern mobile tool used by dry-walling and ceiling layout specialists.

---

## 1. Project Tech Stack & Architecture

### Stack Choices:
- **Platform/Language**: Native Android (Kotlin 1.9+)
- **UI Framework**: Jetpack Compose (Declarative component-driven layouts)
- **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture Boundaries
- **Local Database**: Room DB (for offline local storage cache)
- **JSON Serialization**: Kotlinx Serialization / Gson
- **Networking/AI integration**: Retrofit 2 + HTTP Client (Optional backend or direct Google Gemini SDK integration)

### Architectural Flow:
1. **Presentation Layer (`ui`)**: Declarative Composable views observe UI state from ViewModels using StateFlows. Handles dimensions entry, spotlight grid layout preview, and dynamic three-tier estimations.
2. **Domain Layer (`domain`)**: Houses the pure logic algorithms (pure Kotlin objects, fully unit-tested). Zero Android dependencies, making it easily mockable and robust.
3. **Data Layer (`data`)**: Manages offline caching (Room DB) and mock server API endpoints. Provides a clean `Repository` interface representing offline-first capability.

---

## 2. Dynamic 4-Step App Workflow

```
[ Step 1: Input Phase ] ----------> [ Step 2: AI Design Suggestions ]
- Length, Width, Height             - Generate standard design matches
- Material & Obstacles              - Dynamic aspect ratio warnings
           |                                       |
           v                                       v
[ Step 4: Final Estimates ] <-------- [ Step 3: Lighting Customization ]
- 3 Price Tiers (Low/Med/High)      - Custom spotlights & lumen metrics
- Professional PDF Export           - Aesthetic Grid distribution math
```

### Flow Walkthrough:
1. **Input Phase**: Specialist inputs physical ceiling room size (L x W x H), select base materials (e.g., Knauf Plasterboards vs Concrete), and note any workspace barriers.
2. **AI-Assisted Design Phase**: App matches dimensions to compute standard ceiling options. Returns at least 3 aesthetic design styles.
3. **Lighting Configuration Phase**: Inputs total spotlight count, target lumens, or linear lighting strip lengths to model perfect coverage.
4. **Final Design & Estimates Phase**: Calculates structured cost metrics split across three discrete market budget segments: **Low**, **Medium**, and **High**. Export the final breakdown to a shareable JSON/PDF report for clients.

---

## 3. Directory & File Structure of Starter Artifacts

```
ceiling_finish_app/
├── HANDOFF_DOCS.md   (This comprehensive design specification document)
└── app/
    └── src/
        ├── main/
        │   └── java/
        │       └── com/
        │           └── ceilingfinish/
        │               └── app/
        │                   ├── data/
        │                   │   ├── model/
        │                   │   │   └── Models.kt  <-- Core Data Models
        │                   │   └── repository/
        │                   │       └── CeilingRepository.kt <-- Room Offline Cache Contracts
        │                   ├── domain/
        │                   │   └── Algorithms.kt  <-- Layout, Lumens, pricing & validation logic
        │                   ├── ui/
        │                   │   └── Screens.kt     <-- Complete 4-Step Jetpack Compose Screens
        │                   └── utils/
        │                       └── Exporter.kt    <-- JSON & PDF Exporters
        └── test/
            └── java/
                └── com/
                    └── ceilingfinish/
                        └── app/
                            └── AlgorithmsTest.kt  <-- JUnit Core Test Suite
```

---

## 4. Source Code and Logic Documentation

### A. Core Data Models (`Models.kt`)
Located at: `com.ceilingfinish.app.data.model.Models.kt`
Encompasses complete structured metadata representing real drywall objects:
- **`Ceiling`**: Stores length, width, height, computed surface area, and perimeter.
- **`Light`**: Stores wattage, lumens, fixture type, and quantity.
- **`LightingLine`**: Models cove lighting and LED perimeter profiles.
- **`PriceTier`**: Separates price predictions across Low, Medium, and High brackets.
- **`WorkspaceConstraints`**: Tracks active physical barriers and base profile substrates.

### B. Core Business Logic Algorithms (`Algorithms.kt`)
Located at: `com.ceilingfinish.app.domain.Algorithms.kt`
- **`LayoutValidator`**: Rejects physically unbuildable dimension entries (e.g., heights below 2.0m). Displays warning guidelines for high aspect ratio spaces (ratios above 5:1) where reinforcing metal suspensions or specialized Knauf expansion joints are structural prerequisites.
- **`LumensDistribution`**: Calculates aggregate lumen ratings required per room size. Includes an elegant mathematical **grid layout solver** which maps spotlights evenly into uniform horizontal and vertical grids based on room aspect ratios.
- **`PricingEstimator`**: Translates materials, profiles, lighting items, and labor hours into a precise itemized estimate for all 3 price tiers.

### C. UI Screens / Wireframes (`Screens.kt`)
Located at: `com.ceilingfinish.app.ui.Screens.kt`
Fully built declarative screens utilizing Material Design elements:
- **`DimensionInputScreen`**: Responsive forms with numerical validation, material selection controls, and dynamic errors.
- **`StandardDesignsScreen`**: Displays design options based on the physical area.
- **`LightingRequirementsScreen`**: Customizes count and power properties of primary & secondary luminaires.
- **`FinalDesignsPricingScreen`**: Displays three expandable pricing tiers and real-time lighting target adequacy warnings.

### D. Offline-First Repository Pattern (`CeilingRepository.kt`)
Located at: `com.ceilingfinish.app.data.repository.CeilingRepository.kt`
Establishes a repository layer following clean database patterns. Contains fully implemented mocks simulating SQLite/Room cache behaviour, rendering the application immediately testable offline.

---

## 5. Development Instructions & Run Steps

### How to Compile & Build:
1. Open the `/ceiling_finish_app` folder in **Android Studio (Hedgehog or newer)**.
2. Ensure you have the **JDK 17+** configured under Project Structure settings.
3. Sync Project with Gradle Files (`build.gradle.kts` configuration utilizing standard Compose dependencies).
4. Run standard unit tests:
   ```bash
   ./gradlew test
   ```
5. Deploy to an Android Virtual Device (AVD) or physical developer phone:
   ```bash
   ./gradlew installDebug
   ```

### API Integration Guidelines (Remote AI Suggestions):
If connecting the local app suggestions with a backend API / Google Gemini LLM endpoint, use the structured interface schema found in `Models.kt` under `ApiResponse<T>`.

#### Example API Post Request Schema:
```json
{
  "dimensions": {
    "length": 4.5,
    "width": 3.5,
    "height": 2.8
  },
  "constraints": {
    "material": "Concrete Slab",
    "has_obstacles": true
  }
}
```

#### Expected API JSON Response Schema:
```json
{
  "success": true,
  "data": {
    "design_id": "a98-b892-c11",
    "name": "Floating Cove Design",
    "style": "Modern Architectural",
    "suggested_spotlights": 6,
    "suggested_cove_meters": 12.0
  }
}
```

---
*Developed as a ready-to-use boilerplate for mobile development teams.*
