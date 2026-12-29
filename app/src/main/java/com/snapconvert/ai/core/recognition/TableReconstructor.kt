package com.snapconvert.ai.core.recognition

import kotlin.math.abs

data class ReconstructedCell(
    val text: String,
    val columnIndex: Int,
    val sourceBlocks: List<OcrTextBlock>
)

data class ReconstructedRow(
    val pageIndex: Int,
    val cells: List<ReconstructedCell>
)

data class ReconstructedTable(
    val rows: List<ReconstructedRow>,
    val columnCount: Int,
    val warnings: List<String> = emptyList()
) {
    fun toCsv(): String = buildString {
        rows.forEachIndexed { rowIndex, row ->
            val values = MutableList(columnCount) { "" }
            row.cells.forEach { cell ->
                if (cell.columnIndex in values.indices) values[cell.columnIndex] = cell.text
            }
            append(values.joinToString(",") { value ->
                "\"" + value.replace("\"", "\"\"") + "\""
            })
            if (rowIndex != rows.lastIndex) append('\n')
        }
    }
}

/**
 * Best-effort reconstruction from line-level OCR blocks.
 * Geometry is heuristic, so the result must be reviewed before export.
 */
object TableReconstructor {
    fun reconstruct(blocks: List<OcrTextBlock>): ReconstructedTable {
        if (blocks.isEmpty()) {
            return ReconstructedTable(emptyList(), 0, listOf("No text was detected."))
        }

        val ordered = blocks.filter { it.text.isNotBlank() }
            .sortedWith(compareBy<OcrTextBlock> { it.pageIndex }.thenBy { it.top }.thenBy { it.left })

        val groupedRows = mutableListOf<MutableList<OcrTextBlock>>()
        ordered.forEach { block ->
            val center = (block.top + block.bottom) / 2f
            val height = (block.bottom - block.top).coerceAtLeast(0.004f)
            val candidate = groupedRows.lastOrNull()
            val reference = candidate?.map { (it.top + it.bottom) / 2f }?.average()?.toFloat()
            val referenceHeight = candidate?.map { (it.bottom - it.top).coerceAtLeast(0.004f) }
                ?.average()?.toFloat()
            val samePage = candidate?.firstOrNull()?.pageIndex == block.pageIndex
            val sameLine = reference != null && referenceHeight != null &&
                abs(center - reference) <= maxOf(height, referenceHeight) * 0.65f

            if (candidate != null && samePage && sameLine) candidate.add(block)
            else groupedRows.add(mutableListOf(block))
        }

        val anchors = mutableListOf<Float>()
        ordered.map { it.left }.sorted().forEach { left ->
            val nearest = anchors.indices.minByOrNull { abs(anchors[it] - left) }
            if (nearest == null || abs(anchors[nearest] - left) > 0.055f) {
                anchors.add(left)
            } else {
                anchors[nearest] = (anchors[nearest] + left) / 2f
            }
        }
        anchors.sort()
        val columnCount = anchors.size.coerceAtLeast(1)

        val rows = groupedRows.map { row ->
            val cells = row.sortedBy { it.left }.map { block ->
                val column = anchors.indices.minByOrNull { abs(anchors[it] - block.left) } ?: 0
                ReconstructedCell(block.text.trim(), column, listOf(block))
            }.groupBy { it.columnIndex }.map { entry ->
                ReconstructedCell(
                    entry.value.joinToString(" ") { it.text },
                    entry.key,
                    entry.value.flatMap { it.sourceBlocks }
                )
            }.sortedBy { it.columnIndex }
            ReconstructedRow(row.first().pageIndex, cells)
        }

        val warnings = buildList {
            if (columnCount == 1) add("Only one text alignment was detected. Check whether the photo contains a table.")
            if (rows.size < 2) add("Very few rows were detected. Review the reconstructed structure.")
            add("Automatic column detection may need correction before export.")
        }
        return ReconstructedTable(rows, columnCount, warnings)
    }
}
