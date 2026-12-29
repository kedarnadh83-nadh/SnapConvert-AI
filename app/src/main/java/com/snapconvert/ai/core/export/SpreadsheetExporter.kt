package com.snapconvert.ai.core.export

import android.content.ContentResolver
import android.net.Uri
import com.snapconvert.ai.core.recognition.ReconstructedTable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object SpreadsheetExporter {
    suspend fun saveCsv(resolver: ContentResolver, destination: Uri, table: ReconstructedTable) =
        withContext(Dispatchers.IO) {
            val output = resolver.openOutputStream(destination)
                ?: error("Unable to open the selected save location.")
            output.bufferedWriter(Charsets.UTF_8).use { writer -> writer.write(table.toCsv()) }
        }

    suspend fun saveXlsx(resolver: ContentResolver, destination: Uri, table: ReconstructedTable) =
        withContext(Dispatchers.IO) {
            require(table.columnCount > 0 && table.rows.isNotEmpty()) { "There is no table data to export." }
            val output = resolver.openOutputStream(destination)
                ?: error("Unable to open the selected save location.")
            ZipOutputStream(output).use { zip ->
                addEntry(zip, "[Content_Types].xml", contentTypes)
                addEntry(zip, "_rels/.rels", rootRelationships)
                addEntry(zip, "xl/workbook.xml", workbook)
                addEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelationships)
                addEntry(zip, "xl/worksheets/sheet1.xml", sheetXml(table))
            }
        }

    private fun sheetXml(table: ReconstructedTable): String = buildString {
        append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
        table.rows.forEachIndexed { rowIndex, row ->
            val rowNumber = rowIndex + 1
            append("""<row r="$rowNumber">""")
            val values = MutableList(table.columnCount) { "" }
            row.cells.forEach { cell ->
                if (cell.columnIndex in values.indices) values[cell.columnIndex] = cell.text
            }
            values.forEachIndexed { columnIndex, value ->
                if (value.isNotEmpty()) {
                    val reference = columnName(columnIndex + 1) + rowNumber
                    append("""<c r="$reference" t="inlineStr"><is><t xml:space="preserve">""" + xml(value) + """</t></is></c>""")
                }
            }
            append("</row>")
        }
        append("</sheetData></worksheet>")
    }

    private fun columnName(number: Int): String {
        var value = number
        val result = StringBuilder()
        while (value > 0) {
            val remainder = (value - 1) % 26
            result.append(('A'.code + remainder).toChar())
            value = (value - 1) / 26
        }
        return result.reverse().toString()
    }

    private fun xml(value: String): String = value
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&apos;")

    private fun addEntry(zip: ZipOutputStream, name: String, content: String) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>"""
    private val rootRelationships = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>"""
    private val workbook = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets><sheet name="SnapConvert" sheetId="1" r:id="rId1"/></sheets></workbook>"""
    private val workbookRelationships = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>"""
}
