# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this
repository.

## Project Overview

An Android app for AI-powered image generation built with Jetpack Compose, following Clean
Architecture principles with MVI (Model-View-Intent) pattern.

**Package**: `com.ai.aiimage.aivideogenerator`

## Build & Run

### Build Variants

The project uses two product flavors:

- `appDev`: Development build with test AdMob units and debug features
- `appProd`: Production build (production ad unit IDs are commented out in build.gradle.kts)

### Common Commands

```bash
# Build the project
./gradlew build

# Build debug APK (appDev variant)
./gradlew assembleAppDevDebug

# Build release APK (appDev variant)
./gradlew assembleAppDevRelease

# Install and run on connected device
./gradlew installAppDevDebug

# Clean build
./gradlew clean
```

## Architecture

### Clean Architecture Layers

**Data Layer** (`data/`)

- `api/`: Ktor HTTP client service interfaces
- `dto/`: Data Transfer Objects for API communication
- `mapper/`: Mappers converting DTOs to domain models
- `repository/`: Repository implementations (business logic interface adapters)
- `local/database/entity/`: Room database entities
- `local/mediastore/`: MediaStore entities (images and folders)
- `local/source/`: Paging sources for local data

**Domain Layer** (`domain/`)

- `model/`: Core business models (pure Kotlin, no Android dependencies)
- `repository/`: Repository interfaces
- `usecase/`: Business logic use cases (single responsibility operations)

**Presentation Layer** (`presentation/`)

- `base/`: Base MVI ViewModel with State/Event/Effect handling
- `feature/`: Feature modules (all use `components/` folders for feature-specific UI):
  - `home/` - Home screen with category grid
  - `categorydetail/` - Category detail with style selection
  - `imagecontent/` - Image/video generation with prompt input
  - `textoimage/` - Text-to-image generation
  - `loading/` - Generation loading screen
  - `result/` - Result display screen
  - `library/` - Image library selection
  - `generate/` - Generation processing
  - `setting/` - App settings
  - `language/` - Language selection
  - `errorscreen/` - Error handling
- `components/`: Shared reusable Compose UI components
- `navigation/`: Navigation 3 type-safe routing with serializable destinations
- `theme/`: Material 3 theming
- `activity/`: Activities (splash, main)
- `eventbus/`: Event bus for cross-feature communication
- `ext/`: Compose extensions

### MVI Pattern

Each feature follows MVI with three contracts:

- **State** (`UiState`): Immutable UI state representation
- **Event** (`UiEvent`): User actions/intents
- **Effect** (`UiEffect`): One-time side effects (navigation, toasts, etc.)

Example in `presentation/feature/<feature>/<Feature>Contract.kt`

All ViewModels extend `MviViewModel<State, Event, Effect>` from `presentation/base/MviViewModel.kt`

### Navigation

Uses **Navigation 3** with type-safe routing:

- Destinations defined as serializable sealed interfaces in `presentation/navigation/Destinations.kt`
- Navigation graph in `presentation/navigation/AppNavGraph.kt`
- Main flows:
  - Text-to-Image: Home → TextToImage → Generation → Result
  - Image-to-Image/Video: Home → CategoryDetail → Library → Loading → Generation → Result
  - Quick Generate: Home → ImageContent → Loading → Generation → Result

### Dependency Injection

Uses **Koin** with module organization:

- `di/NetworkModule.kt`: Ktor HTTP client configuration
- `di/RepositoryModule.kt`: Repository implementations
- `di/UseCaseModule.kt`: Use case dependencies
- `di/ViewModelModule.kt`: ViewModel factory definitions
- `di/AppModules.kt`: Module aggregation

All modules initialized in `AIPhotoVideoMakerApplication.onCreate()`

**Utils** (`utils/`)

- `config/`: Configuration constants and keys
  - `Constants.kt`: Key, Url, MetaDataNavEntryKey, Subscriptions, CategoryType, etc.
  - `DataKey.kt`: Remote config and local data keys
  - `GenerateType.kt`: Generation mode enum
- `ads/`: Ad utilities and managers
- `ext/`: Kotlin extensions
- `manager/`: Manager classes (permissions, subscriptions, language, etc.)
- `toast/`: Custom toast system

## Key Dependencies

**Core Stack**:

- Kotlin 2.3.0 with JVM target 17
- Jetpack Compose (Material 3) - declarative UI
- Navigation 3 - type-safe navigation
- Ktor Client - HTTP networking
- Coil 3 - image loading (with Ktor integration)
- Koin 4 - dependency injection
- Kotlin Coroutines + Flow - async operations

**Monetization**:

- VisionLab/Apero SDK suite (ads-core, billing, tutorial)
- Firebase (Remote Config, Analytics)
- AdMob integration via proprietary SDKs

**Utilities**:

- Lottie Compose - animations
- Kotlinx Serialization - JSON handling

## SDK Configuration

The app integrates with VisionLab/Apero proprietary SDKs requiring authentication:

- Maven credentials in `settings.gradle.kts` (`artifactory.apero.vn`)
- AdMob test units defined in `app/build.gradle.kts` flavor configurations
- App initialization in `ImageGeneratorApp.kt` (disables app resume ads for SplashActivity)

Ad units follow naming convention: `show_<screencode>_<adtype>_<priority>`
Example: `show_101_spl_a_banner_high` = Splash screen, banner ad, high priority

## Important Patterns

### State Updates in ViewModels

```kotlin
// Use updateState { } to modify state immutably
updateState { copy(isLoading = true) }
```

### Side Effects

```kotlin
// Use sendEffect for one-time events
sendEffect(MyEffect.ShowError("message"))
```

### Navigation

```kotlin
// Type-safe navigation with data classes
backStack.add(Destination.CreateImage(sourcePhotoUri = uri))
```

### Coroutines Scope

ViewModels use `viewModelScope` automatically (provided by base class)

## Development Notes

- **No tests**: Test directories do not exist yet
- **BuildConfig**: Uses `buildConfig` feature for flavor-specific ad unit IDs
- **ViewBinding**: Enabled but primarily uses Compose
- **Minimum SDK**: 26 (Android 8.0)
- **Target SDK**: 35 (Compile SDK: 36)
- **Kotlin OptIn**: Required opt-ins enabled globally via compiler options

## Common Tasks

### Adding a New Screen

1. Create feature package in `presentation/feature/<feature>/`
2. Define `<Feature>Contract.kt` with State/Event/Effect
3. Create `<Feature>ViewModel.kt` extending MviViewModel
4. Create `<Feature>Screen.kt` composable
5. Add destination to `Destinations.kt`
6. Register in `AppNavGraph.kt` with `entry()` block
7. Add ViewModel to `di/ViewModelModule.kt`

### Adding a New Use Case

1. Create use case class in `domain/usecase/`
2. Define domain models in `domain/model/` if needed
3. Create repository interface in `domain/repository/`
4. Implement repository in `data/repository/`
5. Add DTOs in `data/dto/` for API data
6. Create mapper in `data/mapper/`
7. Register repository in `di/RepositoryModule.kt`
8. Register use case in `di/UseCaseModule.kt`

### Modifying Ad Configuration

Edit `app/build.gradle.kts` in the `productFlavors` block. Test units use Google's test IDs.
Production units are commented out and need configuration before release.