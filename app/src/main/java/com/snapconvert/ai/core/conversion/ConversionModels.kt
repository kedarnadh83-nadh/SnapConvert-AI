package com.snapconvert.ai.core.conversion

import android.net.Uri

/** The user's selected output is the authoritative conversion target. */
enum class ConversionFormat {
    PDF, XLSX, DOCX, PPTX, TXT, CSV, JPEG, PNG
}

enum class ProcessingStage {
    IMPORTING, PREPARING_IMAGES, RECOGNIZING, RECONSTRUCTING,
    WAITING_FOR_REVIEW, EXPORTING, COMPLETE, FAILED
}

data class ImportedPage(
    val id: String,
    val source: Uri,
    val rotationDegrees: Int = 0,
    val order: Int = 0
)

data class ConversionProgress(
    val stage: ProcessingStage,
    val completedUnits: Int = 0,
    val totalUnits: Int = 0,
    val message: String
) {
    val fraction: Float
        get() = if (totalUnits <= 0) 0f
        else (completedUnits.toFloat() / totalUnits).coerceIn(0f, 1f)
}

/** Normalized OCR output. Format-specific reconstruction consumes these blocks. */
data class RecognizedBlock(
    val text: String,
    val pageIndex: Int,
    val confidence: Float,
    val bounds: NormalizedBounds,
    val kind: BlockKind = BlockKind.TEXT
)

data class NormalizedBounds(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

enum class BlockKind { TEXT, TABLE, HANDWRITING, UNKNOWN }

data class RecognitionDocument(
    val pages: List<ImportedPage>,
    val blocks: List<RecognizedBlock>,
    val languageHints: List<String> = emptyList()
)

data class ReviewDocument(
    val format: ConversionFormat,
    val recognition: RecognitionDocument,
    val warnings: List<String> = emptyList()
)

data class ExportedDocument(
    val format: ConversionFormat,
    val uri: Uri,
    val displayName: String,
    val mimeType: String
)

/** Engines are format-specific; a PDF engine must not silently produce a spreadsheet. */
interface ConversionEngine {
    val format: ConversionFormat
    suspend fun recognize(pages: List<ImportedPage>): RecognitionDocument
    suspend fun reconstruct(document: RecognitionDocument): ReviewDocument
    suspend fun export(review: ReviewDocument, displayName: String): ExportedDocument
}

sealed interface ConversionOutcome {
    data class ReadyForReview(val document: ReviewDocument) : ConversionOutcome
    data class Exported(val document: ExportedDocument) : ConversionOutcome
    data class Failed(val reason: String, val cause: Throwable? = null) : ConversionOutcome
}
