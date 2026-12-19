# VYTRIQ

**Build your momentum.**

VYTRIQ is an Android-first fitness and wellbeing app built with Kotlin and Jetpack Compose. It is designed around sustainable training, balanced nutrition, recovery and measurable progress.

## Current foundation

- Native Android application (not a web wrapper)
- Kotlin + Jetpack Compose
- Dark charcoal UI with coral accents
- Five app areas: Today, Train, Fuel, Progress and Coach
- GitHub Actions workflow for debug APK builds

## Planned product areas

- Guided onboarding and goal setup
- Personalised training plans (2–6 days per week)
- Exercise library and workout player
- Rest timer with sound and vibration
- Nutrition logging, macros and meal slots
- Food search, barcode lookup and meal estimation
- Water, sleep and recovery tracking
- Progress charts, milestones and badges
- AI coaching with secure server-side integration
- Offline-first local storage and optional cloud sync

## Build

The project uses JDK 17, Android SDK 35 and Gradle 8.11.1.

```bash
gradle :app:assembleDebug
```

The debug APK is generated at:

`app/build/outputs/apk/debug/app-debug.apk`

## App identity

- Application ID: `com.vytriq.fitness`
- Version: `0.1.0`
- Minimum Android: API 26 (Android 8.0)

## Security

Never commit API keys, signing credentials, service-role keys or other secrets. AI requests and privileged cloud operations will be routed through a secure backend when those features are introduced.
