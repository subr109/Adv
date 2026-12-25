package com.example.documents

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.core.util.AppDate
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.CasePartyEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.HearingEntity
import com.example.data.local.entity.NoteEntity
import com.example.data.local.entity.OrderEntity
import com.example.domain.IndiaCourtDirectory
import java.io.File
import java.io.FileOutputStream

/**
 * Generates formatted, multi-page A4 PDF reports for either a single case or all chamber
 * cases consolidated into one PDF. Writes into `cacheDir/exports` (registered in file_paths.xml)
 * so both FileProvider sharing and Storage Access Framework downloads (`ACTION_CREATE_DOCUMENT`)
 * work cleanly without storage permissions.
 */
object CasePdfExporter {

    private const val PAGE_WIDTH = 595 // A4 pt
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_H = 38f
    private const val CONTENT_W = (PAGE_WIDTH - MARGIN_H * 2).toInt()
    private const val MARGIN_BOTTOM = 44f

    private val navyColor = Color.rgb(19, 39, 63)
    private val brassColor = Color.rgb(180, 140, 62)
    private val lightBoxBg = Color.rgb(244, 246, 250)
    private val borderColor = Color.rgb(210, 218, 228)
    private val mutedTextColor = Color.rgb(83, 88, 98)

    fun buildSingleCasePdf(
        context: Context,
        caseEntity: CaseEntity,
        client: ClientEntity?,
        parties: List<CasePartyEntity>,
        hearings: List<HearingEntity>,
        orders: List<OrderEntity>,
        notes: List<NoteEntity>,
        advocateName: String,
        chamberName: String,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val ref = IndiaCourtDirectory.formatCaseReference(
            caseType = caseEntity.caseType,
            caseNumber = caseEntity.caseNumber,
            caseYear = caseEntity.caseYear,
        ).ifBlank { caseEntity.caseTitle }
        val safeName = ref.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36).ifBlank { "case" }
        val outFile = File(dir, "Case_${safeName}_${System.currentTimeMillis()}.pdf")

        val pdf = PdfDocument()
        val writer = PdfPageWriter(
            pdf = pdf,
            headerTitle = chamberName.ifBlank { "AdvocateDesk" },
            headerSubtitle = "Case Dossier • Exported ${AppDate.today().toDisplayString()}",
        )
        try {
            writer.drawBanner(
                title = caseEntity.caseTitle,
                subtitle = "$ref  •  Status: ${caseEntity.status}" +
                    (if (advocateName.isNotBlank()) "  •  Adv. ${advocateName.removePrefix("Adv.").trim()}" else ""),
            )

            writer.drawSectionHeader("Case Details")
            writer.drawKeyValueRows(
                listOf(
                    "Case Reference" to ref.ifBlank { "-" },
                    "CNR Number" to caseEntity.cnr.ifBlank { "-" },
                    "Case Type" to caseEntity.caseType.ifBlank { "-" },
                    "Case Number / Year" to listOf(caseEntity.caseNumber, caseEntity.caseYear).filter { it.isNotBlank() }.joinToString(" / ").ifBlank { "-" },
                    "Police Case / FIR No." to caseEntity.policeCaseNumber.ifBlank { "-" },
                    "State / District" to listOf(caseEntity.state, caseEntity.district).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "-" },
                    "Court & Bench" to listOf(caseEntity.courtName, caseEntity.courtNumber).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "-" },
                    "Presiding Judge" to caseEntity.judgeName.ifBlank { "-" },
                    "Next Hearing Date" to caseEntity.nextHearingDate.takeIf { it.isNotBlank() }?.let { AppDate.formatIsoToDisplay(it) }.orEmpty().ifBlank { "Not Scheduled" },
                    "Stage / Purpose" to caseEntity.stage.ifBlank { "-" },
                    "Acts & Sections" to caseEntity.acts.ifBlank { "-" },
                    "Tags" to caseEntity.tags.ifBlank { "-" },
                    "Permanent Mobile" to caseEntity.primaryMobile.ifBlank { "-" },
                    "Secondary Mobile" to caseEntity.secondaryMobile.ifBlank { "-" },
                )
            )

            writer.drawSectionHeader("Linked Client")
            if (client != null) {
                writer.drawKeyValueRows(
                    listOf(
                        "Client Name" to client.fullName,
                        "Phone" to client.phone.ifBlank { "-" },
                        "WhatsApp" to client.whatsappNumber.ifBlank { "-" },
                        "Email" to client.email.ifBlank { "-" },
                        "Address" to client.address.ifBlank { "-" },
                    )
                )
            } else {
                writer.drawParagraph("No separate client record linked.")
            }

            writer.drawSectionHeader("Parties & Counsel")
            if (parties.isNotEmpty()) {
                parties.forEach { p ->
                    val line = buildString {
                        append("[${p.role}] ${p.name}")
                        if (p.advocateName.isNotBlank()) append(" — Counsel: ${p.advocateName}")
                    }
                    writer.drawBulletItem(line)
                }
            } else {
                writer.drawKeyValueRows(
                    listOf(
                        "Petitioner Advocate" to caseEntity.petitionerAdvocate.ifBlank { "-" },
                        "Respondent Advocate" to caseEntity.respondentAdvocate.ifBlank { "-" },
                    )
                )
            }

            writer.drawSectionHeader("Hearing History (${hearings.size})")
            if (hearings.isEmpty()) {
                writer.drawParagraph("No hearing entries recorded yet.")
            } else {
                hearings.sortedByDescending { it.hearingDate }.forEach { h ->
                    val dateLabel = AppDate.formatIsoToDisplay(h.hearingDate)
                    val meta = listOf(h.courtName, h.courtNumber, h.purpose).filter { it.isNotBlank() }.joinToString(" • ")
                    val details = buildString {
                        append("$dateLabel — $meta")
                        if (h.businessRecorded.isNotBlank()) append("\nBusiness: ${h.businessRecorded}")
                        if (h.nextDateSet.isNotBlank()) append("\nNext date given: ${AppDate.formatIsoToDisplay(h.nextDateSet)}")
                    }
                    writer.drawBulletItem(details)
                }
            }

            if (orders.isNotEmpty()) {
                writer.drawSectionHeader("Court Orders (${orders.size})")
                orders.sortedByDescending { it.orderDate }.forEach { ord ->
                    val dateLabel = AppDate.formatIsoToDisplay(ord.orderDate)
                    writer.drawBulletItem("$dateLabel (${ord.orderType}): ${ord.summaryText}")
                }
            }

            if (notes.isNotEmpty()) {
                writer.drawSectionHeader("Case Notes (${notes.size})")
                notes.forEach { n ->
                    val prefix = if (n.isPinned) "[Pinned] " else ""
                    writer.drawBulletItem("$prefix${n.title}\n${n.content}")
                }
            }

            writer.finish()
            FileOutputStream(outFile).use { fos -> pdf.writeTo(fos) }
        } finally {
            pdf.close()
        }
        return outFile
    }

    fun buildAllCasesPdf(
        context: Context,
        cases: List<CaseEntity>,
        clients: List<ClientEntity>,
        hearings: List<HearingEntity>,
        advocateName: String,
        chamberName: String,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val outFile = File(dir, "All_Cases_Report_${System.currentTimeMillis()}.pdf")
        val clientMap = clients.associateBy { it.id }
        val hearingsByCase = hearings.filter { !it.isPersonalAppointment && it.caseId != null }.groupBy { it.caseId!! }

        val pendingCount = cases.count { it.status.equals("PENDING", ignoreCase = true) }
        val disposedCount = cases.count { it.status.equals("DISPOSED", ignoreCase = true) }
        val archivedCount = cases.count { it.status.equals("ARCHIVED", ignoreCase = true) }

        val pdf = PdfDocument()
        val writer = PdfPageWriter(
            pdf = pdf,
            headerTitle = chamberName.ifBlank { "AdvocateDesk" },
            headerSubtitle = "All Cases Export • ${cases.size} Case(s) • ${AppDate.today().toDisplayString()}",
        )
        try {
            writer.drawBanner(
                title = "Complete Case Register",
                subtitle = (if (advocateName.isNotBlank()) "Adv. ${advocateName.removePrefix("Adv.").trim()}  •  " else "") +
                    "Total: ${cases.size}  |  Pending: $pendingCount  |  Disposed: $disposedCount  |  Archived: $archivedCount",
            )

            if (cases.isEmpty()) {
                writer.drawParagraph("No cases found in this chamber.")
            } else {
                writer.drawSectionHeader("Summary Index")
                cases.forEachIndexed { idx, cs ->
                    val ref = IndiaCourtDirectory.formatCaseReference(cs.caseType, cs.caseNumber, cs.caseYear)
                        .ifBlank { cs.cnr.ifBlank { "CASE" } }
                    val nextDate = cs.nextHearingDate.takeIf { it.isNotBlank() }?.let { AppDate.formatIsoToDisplay(it) } ?: "Not set"
                    writer.drawCompactIndexLine("${idx + 1}. $ref  —  ${cs.caseTitle}  |  Next: $nextDate  |  ${cs.status}")
                }

                cases.forEachIndexed { idx, cs ->
                    val ref = IndiaCourtDirectory.formatCaseReference(cs.caseType, cs.caseNumber, cs.caseYear)
                        .ifBlank { cs.cnr.ifBlank { "CASE" } }
                    val client = cs.clientId?.let { clientMap[it] }
                    val caseHearings = hearingsByCase[cs.id].orEmpty().sortedByDescending { it.hearingDate }

                    writer.drawSectionHeader("Case ${idx + 1} of ${cases.size}: $ref — ${cs.caseTitle}")
                    writer.drawKeyValueRows(
                        listOf(
                            "Status / Stage" to listOf(cs.status, cs.stage).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "-" },
                            "Next Hearing" to (cs.nextHearingDate.takeIf { it.isNotBlank() }?.let { AppDate.formatIsoToDisplay(it) } ?: "Not Scheduled"),
                            "Court & Bench" to listOf(cs.courtName, cs.courtNumber).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "-" },
                            "Judge" to cs.judgeName.ifBlank { "-" },
                            "District / State" to listOf(cs.district, cs.state).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "-" },
                            "CNR / FIR No." to listOf(cs.cnr, cs.policeCaseNumber).filter { it.isNotBlank() }.joinToString(" | ").ifBlank { "-" },
                            "Client" to (client?.let { "${it.fullName} (${it.phone})" } ?: cs.primaryMobile.ifBlank { "-" }),
                            "Secondary Mobile" to cs.secondaryMobile.ifBlank { "-" },
                            "Acts & Sections" to cs.acts.ifBlank { "-" },
                        )
                    )
                    if (caseHearings.isNotEmpty()) {
                        val recentLine = caseHearings.take(3).joinToString("\n") { h ->
                            val d = AppDate.formatIsoToDisplay(h.hearingDate)
                            val b = if (h.businessRecorded.isNotBlank()) " — ${h.businessRecorded}" else ""
                            "• $d (${h.purpose.ifBlank { "Hearing" }})$b"
                        }
                        writer.drawParagraph("Recent Hearings:\n$recentLine")
                    }
                    writer.addSpacer(8f)
                }
            }

            writer.finish()
            FileOutputStream(outFile).use { fos -> pdf.writeTo(fos) }
        } finally {
            pdf.close()
        }
        return outFile
    }

    fun copyPdfToUri(context: Context, pdfFile: File, targetUri: Uri): Boolean = runCatching {
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            pdfFile.inputStream().use { input -> input.copyTo(out) }
        } ?: return@runCatching false
        true
    }.getOrDefault(false)

    fun sharePdfFile(context: Context, pdfFile: File, subject: String): Boolean = runCatching {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile,
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share / Open PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    }.getOrDefault(false)

    private class PdfPageWriter(
        private val pdf: PdfDocument,
        private val headerTitle: String,
        private val headerSubtitle: String,
    ) {
        private val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyColor
            textSize = 11f
            isFakeBoldText = true
        }
        private val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedTextColor
            textSize = 8.5f
        }
        private val bannerTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 14f
            isFakeBoldText = true
        }
        private val bannerSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(229, 194, 123)
            textSize = 9.5f
        }
        private val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyColor
            textSize = 11f
            isFakeBoldText = true
        }
        private val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedTextColor
            textSize = 8.8f
            isFakeBoldText = true
        }
        private val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 9.2f
        }
        private val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedTextColor
            textSize = 8f
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
            color = borderColor
        }
        private val rulePaint = Paint().apply {
            color = brassColor
            strokeWidth = 1.4f
        }

        private var pageNum = 0
        private var currentPage: PdfDocument.Page? = null
        private var y = 0f

        init {
            startNewPage()
        }

        private fun startNewPage() {
            currentPage?.let { finishCurrentPage(it) }
            pageNum++
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
            val page = pdf.startPage(info)
            currentPage = page
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)
            canvas.drawText(headerTitle.take(48), MARGIN_H, 28f, headerPaint)
            val subW = subtitlePaint.measureText(headerSubtitle)
            canvas.drawText(headerSubtitle, (PAGE_WIDTH - MARGIN_H - subW).coerceAtLeast(MARGIN_H + 160f), 28f, subtitlePaint)
            canvas.drawLine(MARGIN_H, 34f, PAGE_WIDTH - MARGIN_H, 34f, rulePaint)
            y = 48f
        }

        private fun finishCurrentPage(page: PdfDocument.Page) {
            val canvas = page.canvas
            canvas.drawLine(MARGIN_H, PAGE_HEIGHT - 32f, PAGE_WIDTH - MARGIN_H, PAGE_HEIGHT - 32f, strokePaint)
            canvas.drawText(
                "AdvocateDesk Case PDF Export • Page $pageNum",
                MARGIN_H,
                PAGE_HEIGHT - 19f,
                footerPaint,
            )
            pdf.finishPage(page)
        }

        private fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_HEIGHT - MARGIN_BOTTOM) {
                startNewPage()
            }
        }

        fun addSpacer(height: Float) {
            y += height
        }

        fun drawBanner(title: String, subtitle: String) {
            val titleLayout = makeLayout(title, bannerTitlePaint, CONTENT_W - 28)
            val subLayout = makeLayout(subtitle, bannerSubPaint, CONTENT_W - 28)
            val boxH = (titleLayout.height + subLayout.height + 28).toFloat()
            ensureSpace(boxH + 12f)
            val canvas = currentPage!!.canvas
            fillPaint.color = navyColor
            val rect = RectF(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + boxH)
            canvas.drawRoundRect(rect, 8f, 8f, fillPaint)
            canvas.save()
            canvas.translate(MARGIN_H + 14f, y + 11f)
            titleLayout.draw(canvas)
            canvas.translate(0f, titleLayout.height + 6f)
            subLayout.draw(canvas)
            canvas.restore()
            y += boxH + 14f
        }

        fun drawSectionHeader(title: String) {
            val layout = makeLayout(title, sectionPaint, CONTENT_W)
            ensureSpace(layout.height + 26f)
            val canvas = currentPage!!.canvas
            canvas.save()
            canvas.translate(MARGIN_H, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 4f
            canvas.drawLine(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y, rulePaint)
            y += 9f
        }

        fun drawKeyValueRows(rows: List<Pair<String, String>>) {
            val labelW = 148
            val valueW = CONTENT_W - labelW - 18
            rows.forEachIndexed { idx, (label, value) ->
                val vLayout = makeLayout(value.ifBlank { "-" }, valuePaint, valueW)
                val rowH = maxOf(18f, vLayout.height + 9f)
                ensureSpace(rowH + 2f)
                val canvas = currentPage!!.canvas
                if (idx % 2 == 0) {
                    fillPaint.color = lightBoxBg
                    canvas.drawRect(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + rowH, fillPaint)
                }
                canvas.drawRect(MARGIN_H, y, PAGE_WIDTH - MARGIN_H, y + rowH, strokePaint)
                canvas.drawText(label.take(26), MARGIN_H + 8f, y + 12.5f, labelPaint)
                canvas.save()
                canvas.translate(MARGIN_H + labelW + 8f, y + 4.5f)
                vLayout.draw(canvas)
                canvas.restore()
                y += rowH
            }
            y += 10f
        }

        fun drawBulletItem(text: String) {
            val layout = makeLayout(text, valuePaint, CONTENT_W - 16)
            val needed = layout.height + 8f
            ensureSpace(needed)
            val canvas = currentPage!!.canvas
            canvas.drawText("•", MARGIN_H + 4f, y + 10f, sectionPaint)
            canvas.save()
            canvas.translate(MARGIN_H + 14f, y)
            layout.draw(canvas)
            canvas.restore()
            y += needed
        }

        fun drawCompactIndexLine(text: String) {
            val layout = makeLayout(text, valuePaint, CONTENT_W - 10)
            ensureSpace(layout.height + 6f)
            val canvas = currentPage!!.canvas
            canvas.save()
            canvas.translate(MARGIN_H + 4f, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 5f
        }

        fun drawParagraph(text: String) {
            val layout = makeLayout(text, valuePaint, CONTENT_W - 4)
            ensureSpace(layout.height + 8f)
            val canvas = currentPage!!.canvas
            canvas.save()
            canvas.translate(MARGIN_H + 2f, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 8f
        }

        fun finish() {
            currentPage?.let { finishCurrentPage(it) }
            currentPage = null
        }

        private fun makeLayout(text: String, paint: TextPaint, width: Int): StaticLayout =
            StaticLayout.Builder
                .obtain(text, 0, text.length, paint, width.coerceAtLeast(40))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(1.5f, 1.15f)
                .setIncludePad(false)
                .build()
    }
}
