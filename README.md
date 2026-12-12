# SEEYA - AI Visual Companion

SEEYA is a native Android accessibility application that uses AI to help users understand their visual surroundings.

## Technology Stack

- Kotlin
- Jetpack Compose
- Material 3
- CameraX
- Google Gemini API
- Android Text-to-Speech
- SharedPreferences for local persistence

## Main Features

- AI-powered image analysis
- Camera and photo gallery input
- Tap-to-Inspect for specific objects
- Follow-up questions about analyzed images
- Listen Aloud with adjustable speech speed
- Multiple language support
- Profile editing and local account management
- Light, Dark, and System appearance modes
- My Discoveries with saved and starred scans
- Achievement badges
- Local history and preferences

## Requirements

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Gemini API key
- Android 8.0 (API 26) or newer

## Setup Instructions

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync.
4. Open the root `local.properties` file.
5. Configure your Android SDK path and Gemini API key.

Example:

    sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk
    GEMINI_API_KEY=YOUR_GEMINI_API_KEY

Never upload `local.properties` or your API key to GitHub.

## Build Instructions

To build a debug APK using Windows PowerShell:

    .\gradlew.bat assembleDebug

The debug APK is generated at:

    app/build/outputs/apk/debug/app-debug.apk

To create a signed release APK, use Android Studio's Generate Signed Bundle / APK option and your own signing keystore.

Never upload your private keystore or passwords to GitHub.

## Project Information

- Application: SEEYA
- Package ID: com.seeya.visualcompanion
- Platform: Native Android
- Language: Kotlin
- UI Framework: Jetpack Compose

## Developer

Lyza Isabelle N. Lachica

Davao Oriental State University
BS Information Technology
