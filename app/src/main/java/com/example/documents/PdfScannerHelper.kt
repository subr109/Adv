package com.example.documents

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

data class PendingPdfAttachment(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long,
    val folderName: String,
)

object PdfScannerHelper {
    val DEFAULT_FOLDERS = listOf(
        "Pleadings",
        "FIR / Charge Sheet",
        "Court Orders",
        "Evidence",
        "Vakalatnama",
        "Affidavits",
    )
    fun chamberDocsDir(context: Context, chamberId: String, caseId: String): File {
        val safeChamber = chamberId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "default" }
        val safeCase = caseId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "general" }
        val dir = File(context.filesDir, "chambers/$safeChamber/docs/$safeCase")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun createTempCameraUri(context: Context, fileName: String = "scan_${System.currentTimeMillis()}.jpg"): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera").apply { if (!exists()) mkdirs() }
        val file = File(dir, fileName)
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        return uri to file
    }

    fun createPdfFromImageUris(
        context: Context,
        chamberId: String,
        caseId: String,
        imageUris: List<Uri>,
        outputFileName: String,
    ): File? {
        if (imageUris.isEmpty()) return null
        val targetDir = chamberDocsDir(context, chamberId, caseId)
        val safeName = outputFileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .let { if (it.endsWith(".pdf", ignoreCase = true)) it else "$it.pdf" }
        val outFile = File(targetDir, safeName)

        val pdf = PdfDocument()
        val pageWidth = 595 // A4 width in PostScript points (72 dpi)
        val pageHeight = 842
        val bgPaint = Paint().apply { color = Color.WHITE }

        try {
            imageUris.forEachIndexed { index, uri ->
                val bitmap = decodeScaledBitmap(context, uri, 1240, 1754) ?: return@forEachIndexed
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = pdf.startPage(pageInfo)
                val canvas: Canvas = page.canvas
                canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

                val margin = 24
                val availW = pageWidth - margin * 2
                val availH = pageHeight - margin * 2
                val scale = minOf(availW.toFloat() / bitmap.width, availH.toFloat() / bitmap.height)
                val drawW = (bitmap.width * scale).toInt()
                val drawH = (bitmap.height * scale).toInt()
                val left = (pageWidth - drawW) / 2
                val top = (pageHeight - drawH) / 2
                canvas.drawBitmap(bitmap, null, Rect(left, top, left + drawW, top + drawH), null)
                pdf.finishPage(page)
                bitmap.recycle()
            }
            FileOutputStream(outFile).use { fos ->
                pdf.writeTo(fos)
            }
            return outFile
        } finally {
            pdf.close()
        }
    }

    fun importDocumentUri(
        context: Context,
        chamberId: String,
        caseId: String,
        sourceUri: Uri,
    ): Triple<File, String, String>? {
        val resolver = context.contentResolver
        val mime = resolver.getType(sourceUri) ?: "application/octet-stream"
        val (originalName, _) = readDisplayInfo(context, sourceUri)
        val targetDir = chamberDocsDir(context, chamberId, caseId)
        val uniqueSuffix = UUID.randomUUID().toString().take(6)
        val safeName = "${System.currentTimeMillis()}_${uniqueSuffix}_${originalName.replace(Regex("[^a-zA-Z0-9._-]"), "_")}"
        val outFile = File(targetDir, safeName)
        resolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null

        return Triple(outFile, originalName, mime)
    }

    fun readDisplayInfo(context: Context, uri: Uri): Pair<String, Long> {
        var displayName = "document_${UUID.randomUUID().toString().take(6)}.pdf"
        var sizeBytes = 0L
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) {
                        cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
        }
        return displayName to sizeBytes
    }

    fun formatFileSize(bytes: Long): String = when {
        bytes <= 0L -> "PDF"
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${(bytes / 1024L).coerceAtLeast(1)} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes.toDouble() / (1024.0 * 1024.0))
    }

    fun copySignatureImage(context: Context, chamberId: String, uri: Uri): String? {
        val dir = File(context.filesDir, "chambers/$chamberId/profile").apply { if (!exists()) mkdirs() }
        val outFile = File(dir, "signature_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        return outFile.absolutePath
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, reqW: Int, reqH: Int): Bitmap? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOpts)
        }
        var inSample = 1
        while (boundsOpts.outWidth / inSample > reqW * 2 || boundsOpts.outHeight / inSample > reqH * 2) {
            inSample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        }
    }
}
