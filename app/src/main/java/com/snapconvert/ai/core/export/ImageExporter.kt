package com.snapconvert.ai.core.export

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

data class ImageCrop(val left: Float = 0f, val top: Float = 0f, val right: Float = 0f, val bottom: Float = 0f)

enum class ImageOutputFormat(val mimeType: String, val extension: String, val quality: Int) {
    JPG("image/jpeg", "jpg", 94),
    PNG("image/png", "png", 100)
}

object ImageExporter {
    suspend fun save(
        resolver: ContentResolver,
        source: Uri,
        destination: Uri,
        format: ImageOutputFormat,
        rotationDegrees: Float = 0f,
        crop: ImageCrop = ImageCrop()
    ) = withContext(Dispatchers.IO) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            ?: throw IOException("Unable to open the selected photo.")
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("The selected file is not a supported image.")
        }

        // Limit decoded dimensions to keep memory use practical on lower-memory phones.
        val options = BitmapFactory.Options().apply {
            inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, 4096)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(source)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IOException("Unable to decode the selected photo.")

        val left = (decoded.width * crop.left.coerceIn(0f, 0.45f)).toInt()
        val top = (decoded.height * crop.top.coerceIn(0f, 0.45f)).toInt()
        val right = (decoded.width * (1f - crop.right.coerceIn(0f, 0.45f))).toInt()
        val bottom = (decoded.height * (1f - crop.bottom.coerceIn(0f, 0.45f))).toInt()
        if (right <= left || bottom <= top) { decoded.recycle(); throw IOException("The crop area is too small.") }
        val cropped = if (left == 0 && top == 0 && right == decoded.width && bottom == decoded.height) decoded else Bitmap.createBitmap(decoded, left, top, right-left, bottom-top).also { decoded.recycle() }
        val outputBitmap = if (rotationDegrees % 360f != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(cropped, 0, 0, cropped.width, cropped.height, matrix, true).also { if (it !== cropped) cropped.recycle() }
        } else cropped

        try {
            val output = resolver.openOutputStream(destination)
                ?: throw IOException("Unable to open the selected save location.")
            output.use {
                val success = outputBitmap.compress(
                    if (format == ImageOutputFormat.JPG) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG,
                    format.quality,
                    it
                )
                if (!success) throw IOException("The image could not be encoded.")
                it.flush()
            }
        } finally {
            outputBitmap.recycle()
        }
    }

    private fun calculateSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var sample = 1
        while (width / sample > maxDimension || height / sample > maxDimension) {
            sample *= 2
        }
        return sample.coerceAtLeast(1)
    }
}
