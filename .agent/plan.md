# Project Plan

Paryavaran-Kavalu (Environment) - A geo-tagging tool for community cleanliness.
Illegal garbage dumping in open spaces, known as "Waste Blackspots," poses a significant health risk. Local cleanup volunteers often miss these spots because they don't have a centralized reporting system with precise location data.
Paryavaran-Kavalu empowers citizens to report environmental hazards instantly. When a user sees a waste blackspot, they hit "Report". The app grabs the location and categorizes the waste. This data is visualized on a "Cleanliness Map" for volunteer groups.
Features:
- Quick Report: Photo, waste type selection.
- Geo-Tagging: Automatic GPS coordinates.
- Community Map: Red (Pending) and Green (Cleaned) pins.
- Points System: "Eco-Karma" points.
- Volunteer Simulation: "Mark as Cleaned" button.
Tech: Google Maps API, FusedLocationProviderClient, Jetpack Compose, Material Design 3.
Impact: Swachh Bharat 2.0, Environmental Stewardship, Public Health.
Success Criteria: Capture Lat/Long, Status-based marker colors, Photo compression (<500KB), Clean architecture.

## Project Brief

# Project Brief: Paryavaran-Kavalu

Paryavaran-Kavalu is
 a community-driven geo-tagging application designed to identify and eliminate "Waste Blackspots." By empowering citizens to report
 environmental hazards with precise location data and photos, the app bridges the gap between concerned residents and cleanup volunteers, supporting public health and environmental stewardship
.

### Features
*   **Quick Report with Geo-Tagging**: Capture photos of waste sites with automatic GPS coordinate
 attachment and waste categorization.
*   **Interactive Cleanliness Map**: A real-time visualization tool displaying Red (Pending
) and Green (Cleaned) pins to help volunteers prioritize cleanup efforts.
*   **Volunteer Action**: A streamlined "Mark
 as Cleaned" feature that allows users to update the status of a blackspot after a cleanup activity.
*   
**Eco-Karma Points**: A gamification system that awards points to users for reporting and cleaning, encouraging consistent civic engagement
.

### High-Level Technical Stack
*   **Language**: Kotlin
*   **UI Framework**: Jetpack
 Compose with **Material Design 3** (utilizing a vibrant, energetic color scheme and full edge-to-edge display).

*   **Navigation**: **Jetpack Navigation 3** (State-driven architecture).
*   **Adaptive Layout**:
 **Compose Material Adaptive** library for seamless support across different device configurations.
*   **Concurrency**: Kotlin Coroutines for
 non-blocking operations.
*   **Location Services**: Google Play Services `FusedLocationProviderClient` for precise Lat/Long capture
.
*   **Media & Networking**: **CameraX** for photo capture, **Retrofit** for API communication
, and **Coil** for optimized image loading.

## Implementation Steps

### Task_1_CoreFoundation: Set up the application's foundational structure using Material Design 3, Edge-to-Edge display, and Navigation 3. Create the scaffold for the Home, Report, and Map screens.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Material 3 theme with vibrant color scheme implemented
  - Edge-to-Edge display enabled
  - Navigation 3 host configured with initial screen routing
  - Adaptive layout scaffold using Compose Material Adaptive is functional
- **StartTime:** 2026-05-07 09:22:19 IST

### Task_2_ReportingModule: Develop the 'Quick Report' feature integrating CameraX for photo capture and FusedLocationProviderClient for automatic geo-tagging.
- **Status:** PENDING
- **Acceptance Criteria:**
  - CameraX captures photos with compression (<500KB)
  - Automatic GPS coordinate fetching (Lat/Long) on report
  - Report screen UI allows waste type selection and displays captured photo
  - Location permissions handled correctly

### Task_3_CleanlinessMap: Integrate Google Maps to visualize waste blackspots with status-based markers and implement the 'Mark as Cleaned' volunteer action.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Google Maps API integration successful (API key integrated)
  - Map displays Red pins for 'Pending' and Green pins for 'Cleaned' spots
  - 'Mark as Cleaned' button updates marker status and persists change
  - Marker info windows show report details

### Task_4_FinalizeAndVerify: Implement the Eco-Karma points system, Room database for local storage, create an adaptive app icon, and perform final verification.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Room database stores reports and user points locally
  - Eco-Karma points awarded for reporting and cleaning actions
  - Adaptive app icon created and matching the theme
  - Build passes and application is stable with no crashes
  - Final Run and Verify: App aligns with requirements and UI is consistent

