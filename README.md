# Flower Launcher

An all-in-one, modern iOS-themed Android launcher inspired by Spring Launcher, built with **Kotlin** and **Jetpack Compose** (`minSdk 26`, `targetSdk 35`) supporting selectable **iOS 16**, **iOS 17**, and **iOS 26 (Liquid Glass)** visual eras.

## Build Phases
- **Phase 1 (Current):** Android launcher registration (`CATEGORY_HOME`), modular iOS Era Theme Engine (iOS 16 / iOS 17 / iOS 26 Liquid Glass), SpringBoard paged app grid, floating glass Dock, Jiggle Mode (reordering, dock pinning, uninstalling), Folders, App Library, pull-down Spotlight Search, and Flower Settings.
- **Phase 2 (Planned):** iOS Lock Screen, Control Center, Notification Center, and `AppWidgetHost` iOS-style widgets.
- **Phase 3 (Planned):** Built-in native iOS replacement apps (CameraX Camera, SMS Messages, Dialer & `InCallService`, iOS Keyboard `InputMethodService`, Calculator, Clock, Notes).

## Downloading the APK
Every push to `main` triggers the **Build Flower Launcher Debug APK** GitHub Actions workflow and uploads `Flower-Launcher-debug-apk` (`app-debug.apk`) as a downloadable build artifact.
