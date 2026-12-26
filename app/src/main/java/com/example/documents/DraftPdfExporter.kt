package com.example.documents

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Exports Vakalatnama / Notary drafts to shareable A4 PDFs (multi-page, Unicode-friendly
 * via StaticLayout so English, Bengali, and Hindi render cleanly), and provides copy/share helpers.
 */
object DraftPdfExporter {

    @Volatile
    var copyProtectionEnabled: Boolean = true

    fun copyToClipboard(context: Context, label: String, text: String): Boolean {
        if (copyProtectionEnabled) {
            Toast.makeText(
                context,
                "Copy protection is enabled in Settings",
                Toast.LENGTH_SHORT,
            ).show()
            return false
        }
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
        cb.setPrimaryClip(ClipData.newPlainText(label, text))
        return true
    }

    fun sharePlainText(context: Context, title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, "Share $title"))
    }

    fun exportAndSharePdf(
        context: Context,
        title: String,
        body: String,
    ): Result<File> = runCatching {
        val dir = File(context.cacheDir, "drafts").apply { if (!exists()) mkdirs() }
        val safeTitle = title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifBlank { "legal_draft" }
        val pdfFile = File(dir, "${safeTitle}_${System.currentTimeMillis()}.pdf")

        val pageWidth = 595 // A4 width pt
        val pageHeight = 842 // A4 height pt
        val marginH = 48
        val marginTop = 54
        val marginBottom = 50
        val contentW = pageWidth - marginH * 2
        val maxContentH = pageHeight - marginTop - marginBottom

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(19, 39, 63)
            textSize = 14f
            isFakeBoldText = true
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 11f
        }
        val linePaint = Paint().apply {
            color = Color.rgb(180, 150, 90)
            strokeWidth = 1f
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 9f
        }

        val fullLayout = StaticLayout.Builder
            .obtain(body, 0, body.length, bodyPaint, contentW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.25f)
            .setIncludePad(false)
            .build()

        val pdf = PdfDocument()
        try {
            var lineStart = 0
            var pageNum = 1
            while (lineStart < fullLayout.lineCount || pageNum == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                var yOffset = marginTop.toFloat()
                if (pageNum == 1) {
                    canvas.drawText(title.take(64), marginH.toFloat(), yOffset, titlePaint)
                    yOffset += 10f
                    canvas.drawLine(marginH.toFloat(), yOffset, (pageWidth - marginH).toFloat(), yOffset, linePaint)
                    yOffset += 18f
                }

                val availableH = (pageHeight - marginBottom - yOffset).toInt().coerceAtLeast(100)
                val startTop = if (lineStart < fullLayout.lineCount) fullLayout.getLineTop(lineStart) else 0
                var lineEnd = lineStart
                while (lineEnd < fullLayout.lineCount &&
                    (fullLayout.getLineBottom(lineEnd) - startTop) <= availableH
                ) {
                    lineEnd++
                }
                if (lineEnd == lineStart && lineStart < fullLayout.lineCount) lineEnd++

                canvas.save()
                canvas.translate(marginH.toFloat(), yOffset - startTop)
                canvas.clipRect(0, startTop, contentW, startTop + availableH)
                fullLayout.draw(canvas)
                canvas.restore()

                canvas.drawText(
                    "AdvocateDesk • Page $pageNum",
                    marginH.toFloat(),
                    (pageHeight - 24).toFloat(),
                    footerPaint,
                )

                pdf.finishPage(page)
                lineStart = lineEnd
                pageNum++
                if (lineStart >= fullLayout.lineCount) break
                if (maxContentH <= 0) break
            }
            FileOutputStream(pdfFile).use { fos -> pdf.writeTo(fos) }
        } finally {
            pdf.close()
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile,
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share / Print PDF"))
        pdfFile
    }
}
