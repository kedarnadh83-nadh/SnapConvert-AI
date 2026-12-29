# Build status

## Milestone 1 — Android foundation
- [x] Create an isolated Android development branch.
- [x] Add Gradle project configuration.
- [x] Add Android manifest and Compose entry point.
- [x] Add first professional dashboard shell.
- [x] Fix the conversion grid height so all eight format cards can be displayed.
- [x] Document the architecture and quality gates.
- [x] Run the first GitHub Actions Android build successfully.
- [x] Confirm the debug APK artifact was uploaded by GitHub Actions.
- [ ] Install and verify the APK on a physical Android 11 device.

## Build evidence
- Workflow run: https://github.com/kedarnadh83-nadh/SnapConvert-AI/actions/runs/52562918694
- Result: success; Gradle debug APK assembly and artifact upload completed.
- Artifact: `snapconvert-ai-debug` (available until 2027-01-12, subject to GitHub retention).
- The CI result confirms compilation and packaging, not real-device behaviour.

## Explicitly not implemented yet
- Camera capture and gallery workflow.
- Image crop, rotate and perspective correction.
- OCR and handwriting recognition.
- Hybrid cloud recognition.
- Review and correction editor.
- PDF, Excel, Word, PowerPoint and CSV generation.
- PDF utilities and conversion history.

Do not describe the app as a working converter until the relevant workflows are implemented and tested.
