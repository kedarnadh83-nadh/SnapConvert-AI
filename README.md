# SnapConvert AI

**One Photo. Your Choice. Any Format.**

SnapConvert AI is a browser-based photo-to-document workspace. Users choose the output tool first, then capture or upload photos, review their selection and create the requested file.

## Current implementation
- Photo to PDF: multi-photo PDF, one image per page.
- Photo to Excel: browser OCR + editable XLSX worksheet.
- Photo to CSV: browser OCR + CSV export.
- Photo to Word: browser OCR + editable DOCX paragraphs.
- Photo to PowerPoint: browser OCR + generated PPTX slides.
- Photo to Text: browser OCR + TXT export.
- JPG/PNG: image format conversion for one image at a time.
- Camera capture, gallery selection, drag-and-drop and removing selected photos.
- Responsive interface; processing happens locally in the browser.

## Run locally
Open `index.html` in a modern browser with internet access. Libraries are loaded from public CDNs.

## Publish with GitHub Pages
1. Open repository **Settings → Pages**.
2. Under **Build and deployment**, choose **GitHub Actions**.
3. Pushes to `main` publish the site using the included workflow.
4. The public site will appear at the GitHub Pages URL shown in Settings → Pages.

## Important accuracy notes
OCR output depends on image clarity, lighting, language and handwriting. The initial spreadsheet reconstruction uses text spacing, tabs, pipes and commas as column hints; it cannot reliably infer every complex table layout. Word and PowerPoint output reconstruct editable text, not exact original page styling. The first release uses English OCR. Multi-language selection, robust handwritten recognition, manual table-grid correction, PDF utilities and batch image archives are planned enhancements.

## Privacy
Photos are processed in the user's browser by the app. Third-party libraries are downloaded from their public CDNs; image files are not intentionally uploaded to a SnapConvert server. Do not use this prototype for highly confidential documents until independently reviewed.
