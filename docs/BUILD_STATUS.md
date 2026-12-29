# Build status

## Milestone 1 — Android foundation
- [x] Create an isolated Android development branch.
- [x] Add Gradle project configuration.
- [x] Add Android manifest and Compose entry point.
- [x] Add first professional dashboard shell.
- [x] Fix conversion grid clipping.
- [x] Successful GitHub Actions debug build and artifact upload.
- [ ] Physical-device installation and Android 11 verification.

## Milestone 2 — Photo intake
- [x] Add multi-image selection through Android's document picker.
- [x] Retain granted read access to selected gallery images.
- [x] Add full-resolution camera capture through the system camera intent.
- [x] Store camera captures in app-private cache and expose them through FileProvider.
- [x] Show selected-image previews and allow removal.
- [ ] Verify camera and gallery flows on a physical Android 11 device.
- [ ] Add crop, rotate, reorder and image preparation.
- [ ] Connect the Continue action to the image preparation pipeline.

## Explicitly not implemented yet
- OCR and handwriting recognition.
- Table and layout reconstruction.
- Review and correction editor.
- PDF, Excel, Word, PowerPoint and CSV generation.
- Hybrid cloud recognition.
- PDF utilities and conversion history.

A successful CI build verifies compilation and packaging, not real-device behaviour.
