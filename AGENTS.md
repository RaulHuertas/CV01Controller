# AGENTS.md

## Overview
Kotlin Multiplatform (KMP) and Compose Multiplatform project with a Ktor backend server, targeting Android, iOS, Desktop (JVM), Web (Wasm/JS), and Server.

## Module Structure
- `:core`: Core shared domain logic, utilities, and common models.
- `:app:shared`: Shared UI (Compose Multiplatform) and business logic across client apps.
- `:app:androidApp`: Android app entry point.
- `:app:desktopApp`: Desktop (JVM) app entry point (`MainKt`).
- `:app:webApp`: Web app entry point (Wasm and JS targets).
- `:app:iosApp`: iOS app (`/app/iosApp`, Xcode project).
- `:server`: Ktor server backend (`ApplicationKt`).

## Developer Commands

### Running Apps
- **Android App**: `./gradlew :app:androidApp:assembleDebug`
- **Desktop App**: `./gradlew :app:desktopApp:run`
- **Server**: `./gradlew :server:run`
- **Web App (Wasm)**: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- **Web App (JS)**: `./gradlew :app:webApp:jsBrowserDevelopmentRun`
- **iOS App**: Open `/app/iosApp` in Xcode and run.

### Running Tests
- **Android Host Tests**: `./gradlew :app:shared:testAndroidHostTest`
- **Desktop Tests**: `./gradlew :app:shared:jvmTest`
- **Server Tests**: `./gradlew :server:test`
- **Web Tests (Wasm)**: `./gradlew :app:shared:wasmJsTest`
- **Web Tests (JS)**: `./gradlew :app:shared:jsTest`
- **iOS Tests**: `./gradlew :app:shared:iosSimulatorArm64Test`

## Toolchain & Versions
- **Kotlin**: 2.4.10
- **Compose Multiplatform**: 1.11.1
- **Ktor**: 3.5.2
- **Java Toolchain**: Java 11 (foojay resolver convention)
