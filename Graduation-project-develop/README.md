# Language Translator

An Android app for AI-powered language translation built with Jetpack Compose, following Clean
Architecture principles with MVI (Model-View-Intent) pattern.

**Package**: `com.example.translatorappproject`

## Features

- **Text Translator** — translate text between languages with language auto-detection
- **Camera Translator** — point camera at text for real-time OCR translation (CameraX + ML Kit)
- **Conversation Mode** — two-way live conversation translation
- **History** — browse past translations
- **Favorites** — save and manage favorite translations
- **Checklist** — task/checklist management with categories

## Architecture

This project follows **Clean Architecture** with **MVI (Model-View-Intent)** pattern:

```
app/
├── data/                    # Data layer
│   ├── api/                 # Ktor HTTP client service interfaces
│   ├── dto/                 # Data Transfer Objects
│   ├── mapper/              # Data mappers
│   ├── repository/          # Repository implementations
│   └── local/               # Room database + DataStore
├── domain/                  # Domain layer
│   ├── model/               # Domain models
│   ├── repository/          # Repository interfaces
│   └── usecase/             # Use cases
├── presentation/            # Presentation layer
│   ├── base/                # Base MVI ViewModel
│   ├── feature/
│   │   ├── home/            # Home screen with bottom tabs
│   │   ├── texttranslator/  # Text translation screen
│   │   ├── cameratranslator/# Camera OCR translation screen
│   │   ├── conversation/    # Two-way conversation translation
│   │   ├── history/         # Translation history
│   │   ├── favorite/        # Saved favorites
│   │   └── checklist/       # Task checklist
│   ├── components/          # Shared reusable Compose components
│   ├── navigation/          # Navigation 3 type-safe routing
│   ├── theme/               # Material 3 theming
│   └── activity/            # Activities (splash, main)
└── di/                      # Koin dependency injection modules
```

## Tech Stack

- **Language**: Kotlin 2.3.0, JVM 17
- **UI**: Jetpack Compose + Material 3
- **Navigation**: Navigation 3 (type-safe)
- **Networking**: Ktor Client
- **Image Loading**: Coil 3
- **Dependency Injection**: Koin 4
- **Async**: Kotlin Coroutines + Flow
- **Database**: Room (history & favorites)
- **Local Storage**: DataStore
- **OCR / Translation**: ML Kit (Text Recognition, Language ID, Translate)
- **Camera**: CameraX
- **Video**: Media3 / ExoPlayer
- **Animations**: Lottie
- **Monetization**: AdMob (native, interstitial, banner, reward ads)
- **Analytics**: Firebase (Remote Config, Analytics, Crashlytics, Performance)

## Build Variants

| Flavor    | Description                                                       |
|-----------|-------------------------------------------------------------------|
| `appDev`  | Development — Google test AdMob unit IDs, `IS_DEV = true`         |
| `appProd` | Production — production AdMob unit IDs (configure before release) |

## Requirements

- Android SDK 26+ (Android 8.0)
- Compile/Target SDK 36
- JDK 17

## Getting Started

1. Clone the repository and open in Android Studio.

2. Sync Gradle.

3. Run on a device or emulator:

```bash
# Build debug APK (appDev flavor)
./gradlew assembleAppDevDebug

# Install directly on connected device
./gradlew installAppDevDebug

# Clean build
./gradlew clean
```

> **Note**: The project uses VisionLab/Apero SDK artifacts hosted at `artifactory.apero.vn`. Maven
> credentials must be configured in `settings.gradle.kts` before building.

## MVI Pattern

Each feature follows MVI with three contracts defined in `<Feature>Contract.kt`:

- **State** (`UiState`) — immutable UI state
- **Event** (`UiEvent`) — user actions / intents
- **Effect** (`UiEffect`) — one-time side effects (navigation, toasts)

All ViewModels extend `MviViewModel<State, Event, Effect>`.

## License

MIT License
