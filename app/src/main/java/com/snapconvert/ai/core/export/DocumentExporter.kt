package com.snapconvert.ai.core.export

import android.content.ContentResolver
import android.net.Uri
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DocumentExporter {
    suspend fun saveText(
        resolver: ContentResolver,
        destination: Uri,
        content: String
    ) = withContext(Dispatchers.IO) {
        val output = resolver.openOutputStream(destination)
            ?: error("Unable to open the selected save location.")
        output.bufferedWriter(Charsets.UTF_8).use { writer ->
            writer.write(content)
            writer.flush()
        }
    }

    suspend fun savePdf(
        resolver: ContentResolver,
        destination: Uri,
        content: String
    ) = withContext(Dispatchers.IO) {
        val output = resolver.openOutputStream(destination)
            ?: error("Unable to open the selected save location.")
        val document = PdfDocument()
        try {
            val pageWidth = 595
            val pageHeight = 842
            val margin = 48f
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(32, 40, 55)
                textSize = 12f
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(91, 78, 190)
                textSize = 19f
                typeface = android.graphics.Typeface.create(
                    android.graphics.Typeface.DEFAULT,
                    android.graphics.Typeface.BOLD
                )
            }
            val maxWidth = pageWidth - margin * 2
            val lineHeight = 19f
            val lines = mutableListOf<String>()
            content.replace("\r\n", "\n").split("\n").forEach { paragraph ->
                if (paragraph.isBlank()) {
                    lines.add("")
                } else {
                    var current = ""
                    paragraph.split(Regex("\\s+")).forEach { word ->
                        val candidate = if (current.isEmpty()) word else "$current $word"
                        if (paint.measureText(candidate) <= maxWidth) {
                            current = candidate
                        } else {
                            if (current.isNotEmpty()) lines.add(current)
                            current = word
                        }
                    }
                    if (current.isNotEmpty()) lines.add(current)
                }
            }

            val usableHeight = pageHeight - margin - 62f
            val linesPerPage = (usableHeight / lineHeight).toInt().coerceAtLeast(1)
            val chunks = if (lines.isEmpty()) listOf(emptyList()) else lines.chunked(linesPerPage)
            chunks.forEachIndexed { index, chunk ->
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = document.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawText("SnapConvert AI", margin, margin, titlePaint)
                paint.color = android.graphics.Color.rgb(125, 133, 148)
                paint.textSize = 9f
                canvas.drawText("Reviewed document", margin, margin + 19f, paint)
                paint.color = android.graphics.Color.rgb(32, 40, 55)
                paint.textSize = 12f
                var y = margin + 52f
                chunk.forEach { line ->
                    if (line.isNotEmpty()) canvas.drawText(line, margin, y, paint)
                    y += lineHeight
                }
                paint.color = android.graphics.Color.rgb(125, 133, 148)
                paint.textSize = 9f
                canvas.drawText("Page ${index + 1}", pageWidth - margin - 35f, pageHeight - 25f, paint)
                document.finishPage(page)
            }
            output.use { document.writeTo(it) }
        } finally {
            document.close()
        }
    }
}
