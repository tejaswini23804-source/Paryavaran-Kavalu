# Paryavaran-Kavalu

Paryavaran-Kavalu is an Android application designed for community cleanliness reporting. Users can report illegal waste dumping sites (blackspots), view them on an interactive map, and mark them as cleaned to earn Eco-Points. 

The application is built entirely using modern Android architecture components.

## Features
- **User Authentication:** Secure Email/Password authentication using Firebase.
- **Waste Reporting:** Users can capture photos (Camera/Gallery), add descriptions, and categorize the waste.
- **Location Tagging:** Automatically captures exact GPS coordinates (Latitude/Longitude).
- **Map View:** View all reported blackspots dynamically on an OpenStreetMap interface (via OSMDroid).
- **Gamification:** Earn Eco-Points and dynamic badges by reporting or cleaning up waste.
- **Premium UI:** Designed using Jetpack Compose, Material 3, and a beautiful Forest Green theme.

## Tech Stack
- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose, Material 3
- **Architecture:** MVVM (Model-View-ViewModel), Coroutines, StateFlow
- **Navigation:** Jetpack Navigation Compose
- **Backend:** Firebase (Auth, Firestore, Storage)
- **Map:** OSMDroid (OpenStreetMap API)
- **Image Loading:** Coil

## Screenshots / Design
The app is built utilizing a custom environmental color palette (Forest Green & Earth Brown) and features smooth gradient animations across all screens, including glassmorphism-styled statistic cards.

## Setup Instructions
To run this project locally:
1. Clone the repository.
2. Ensure you have Android Studio installed.
3. Open the project in Android Studio.
4. **Important:** Add your `google-services.json` file inside the `app/` directory (the package name is configured as `com.AksharaDeepaTutor` based on the Firebase config provided).
5. Build and run the application on an emulator or physical device.

## Permissions Required
- Internet Access
- Camera
- Location (Fine & Coarse)
- Read External Storage / Media
