package com.snapconvert.ai.core.recognition

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Local on-device OCR. No image is uploaded by this component. */
data class OcrTextBlock(
    val text: String,
    val pageIndex: Int,
    val confidence: Float,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

data class OcrPageResult(
    val pageIndex: Int,
    val imageWidth: Int,
    val imageHeight: Int,
    val blocks: List<OcrTextBlock>
)

class LocalTextRecognizer(context: Context) : AutoCloseable {
    private val appContext = context.applicationContext
    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun recognize(uri: Uri, pageIndex: Int): OcrPageResult {
        val image = InputImage.fromFilePath(appContext, uri)
        val result = suspendCancellableCoroutine { continuation ->
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    if (continuation.isActive) continuation.resume(visionText)
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
        }

        val width = image.width.coerceAtLeast(1)
        val height = image.height.coerceAtLeast(1)
        val blocks = result.textBlocks.flatMap { it.lines }.mapNotNull { line ->
            val bounds = line.boundingBox ?: return@mapNotNull null
            val text = line.text.trim()
            if (text.isEmpty()) return@mapNotNull null
            OcrTextBlock(
                text = text,
                pageIndex = pageIndex,
                confidence = 0f,
                left = (bounds.left.toFloat() / width).coerceIn(0f, 1f),
                top = (bounds.top.toFloat() / height).coerceIn(0f, 1f),
                right = (bounds.right.toFloat() / width).coerceIn(0f, 1f),
                bottom = (bounds.bottom.toFloat() / height).coerceIn(0f, 1f)
            )
        }
        return OcrPageResult(pageIndex, width, height, blocks)
    }

    override fun close() {
        recognizer.close()
    }
}
