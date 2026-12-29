# SnapConvert AI — Android

**One Photo. Your Choice. Any Format.**

SnapConvert AI is being developed as a native Android document-conversion platform. The Android implementation lives on the `android-foundation` branch so the earlier browser prototype on `main` remains preserved while the Android project is built and verified.

## Product decisions
- Native Android application.
- Hybrid processing: local operations and optional online AI assistance.
- User review and correction before final export.
- The output format selected by the user controls the conversion workflow.

## Android foundation
- Kotlin and Jetpack Compose.
- MVVM-oriented feature architecture.
- Minimum Android SDK 26; Android 11 is supported.
- Compile/target SDK 35.
- Java 17.
- Android Gradle Plugin 8.7.3 and Gradle 8.9.

## Current milestone
The first milestone adds the Gradle project, Android manifest, Compose dashboard and Android CI workflow.

**The camera, gallery, OCR, correction editor, document generators, cloud AI and PDF utilities are not implemented yet.** They will be added in separate milestones and must be tested before being described as complete.

## Build
The GitHub Actions workflow builds a debug APK using Java 17 and Gradle 8.9. After a successful run, download the `snapconvert-ai-debug` artifact from the workflow run.

For a local build with Android SDK installed:

```bash
gradle :app:assembleDebug
```

## Architecture
See [docs/ANDROID_ARCHITECTURE.md](docs/ANDROID_ARCHITECTURE.md) and [docs/BUILD_STATUS.md](docs/BUILD_STATUS.md).

## Earlier browser prototype
The initial browser prototype files remain in the repository for reference. They are not the target Android implementation.
