package com.snapconvert.ai.core.conversion

/**
 * Coordinates format-specific conversion. Recognition stops at review;
 * exporting is a separate explicit operation after user correction.
 */
class ConversionCoordinator(engines: Set<ConversionEngine>) {
    private val enginesByFormat = engines.associateBy { it.format }

    suspend fun prepareForReview(
        format: ConversionFormat,
        pages: List<ImportedPage>,
        onProgress: (ConversionProgress) -> Unit = {}
    ): ConversionOutcome {
        if (pages.isEmpty()) return ConversionOutcome.Failed("Add at least one photo first.")
        val engine = enginesByFormat[format]
            ?: return ConversionOutcome.Failed("The " + format.name + " conversion engine is not available yet.")

        return try {
            val orderedPages = pages.sortedBy { it.order }
            onProgress(ConversionProgress(
                ProcessingStage.PREPARING_IMAGES, 0, orderedPages.size,
                "Preparing " + orderedPages.size + " page(s)"
            ))
            onProgress(ConversionProgress(
                ProcessingStage.RECOGNIZING, 0, orderedPages.size,
                "Recognizing text and page content"
            ))
            val recognized = engine.recognize(orderedPages)
            onProgress(ConversionProgress(
                ProcessingStage.RECONSTRUCTING, orderedPages.size, orderedPages.size,
                "Reconstructing " + format.name + " content"
            ))
            val review = engine.reconstruct(recognized)
            onProgress(ConversionProgress(
                ProcessingStage.WAITING_FOR_REVIEW, 1, 1,
                "Review and correct the result before export"
            ))
            ConversionOutcome.ReadyForReview(review.copy(format = format))
        } catch (error: Exception) {
            onProgress(ConversionProgress(
                ProcessingStage.FAILED, 0, 0,
                error.message ?: "Conversion could not be completed"
            ))
            ConversionOutcome.Failed(
                error.message ?: "Conversion could not be completed.",
                error
            )
        }
    }

    suspend fun exportReviewed(
        review: ReviewDocument,
        displayName: String
    ): ConversionOutcome {
        val engine = enginesByFormat[review.format]
            ?: return ConversionOutcome.Failed(
                "The " + review.format.name + " export engine is not available yet."
            )
        return try {
            val safeName = displayName.trim().ifEmpty { "SnapConvert document" }
            ConversionOutcome.Exported(engine.export(review, safeName))
        } catch (error: Exception) {
            ConversionOutcome.Failed(
                error.message ?: "The document could not be exported.",
                error
            )
        }
    }
}
