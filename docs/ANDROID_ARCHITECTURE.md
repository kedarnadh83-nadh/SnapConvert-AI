# SnapConvert AI — Android architecture

## Product decisions
- Platform: native Android application.
- Processing: hybrid local and optional online recognition.
- Recognition: users review and correct extracted content before final export.
- Conversion intent: the user's selected output format is authoritative.

## Architecture principles
- Kotlin + Jetpack Compose UI.
- MVVM with clear UI, domain and data boundaries.
- Independent feature modules as the application grows.
- A shared, typed recognition result model between local and cloud engines.
- Format-specific reconstruction and export engines.
- No private cloud credentials embedded in the APK.
- Basic conversion must not depend on a paid AI service.

## Planned feature boundaries
- app: application entry point and navigation.
- core: shared models, errors, dispatchers and design system.
- camera: camera capture.
- media: gallery and imported media.
- imageprocessing: crop, rotate, perspective correction and enhancement.
- recognition: local OCR and recognition result normalization.
- cloud: optional secure online recognition adapter.
- tables: table, row, column and cell reconstruction.
- editor: correction and document preview.
- export: PDF, XLSX, CSV, DOCX, PPTX, TXT and image output.
- utilities: PDF and image utilities.
- history: local conversion history and file management.

## Initial implementation scope
The first milestone establishes a buildable Android application shell and professional dashboard. Camera, OCR, document generation and cloud processing are deliberately not represented as complete until their own milestones are implemented and tested.

## Compatibility
- Minimum SDK: 26 (Android 8.0); Android 11 is supported.
- Compile and target SDK: 35.
- Java/Kotlin target: 17.
- Build system: Android Gradle Plugin 8.7.3 and Gradle 8.9.

## Quality gates
1. Gradle configuration resolves.
2. Debug APK assembles.
3. App installs and launches on Android 11.
4. Navigation and tool selection are verified.
5. Each conversion engine has format-specific automated tests before release.
