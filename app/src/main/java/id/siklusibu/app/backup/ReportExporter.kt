package id.siklusibu.app.backup

import android.content.Context
import android.net.Uri
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.IOException

object ReportExporter {
    fun writeText(context: Context, uri: Uri, text: String) {
        val output = context.contentResolver.openOutputStream(uri, "w") ?: throw IOException("Berkas tidak dapat dibuka.")
        output.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    fun writePdf(context: Context, uri: Uri, text: String) {
        val output = context.contentResolver.openOutputStream(uri, "w") ?: throw IOException("Berkas tidak dapat dibuka.")
        val document = PdfDocument()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 12f }
        val lines = text.lines().flatMap { wrap(it, paint, 515f) }
        val linesPerPage = 52
        try {
            lines.chunked(linesPerPage).forEachIndexed { index, pageLines ->
                val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, index + 1).create())
                pageLines.forEachIndexed { lineIndex, line ->
                    page.canvas.drawText(line, 40f, 48f + lineIndex * 15f, paint)
                }
                document.finishPage(page)
            }
            output.use(document::writeTo)
        } finally {
            document.close()
        }
    }

    private fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return listOf("")
        val result = mutableListOf<String>()
        var line = ""
        text.split(Regex("\\s+")).forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                result += line
                line = word
            } else line = candidate
        }
        result += line
        return result
    }
}
