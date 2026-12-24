package com.example.data.repository

import com.example.core.util.AppDate
import com.example.domain.library.LegalBengaliExplanationRecord
import com.example.domain.library.LegalExplanationRecord
import com.example.domain.library.LegalSectionRecord

/**
 * Pure RFC-4180 style CSV parser for staged bulk import of verified Bare Act sections.
 * Supports quoted multi-line fields and optional explanation/Bengali columns.
 */
object CriminalLawCsvParser {

    data class ParsedCsvRow(
        val section: LegalSectionRecord,
        val explanation: LegalExplanationRecord? = null,
        val bengaliExplanation: LegalBengaliExplanationRecord? = null,
    )

    fun parseCsvRows(csvText: String): Result<List<ParsedCsvRow>> = runCatching {
        val rows = tokenizeCsv(csvText)
        if (rows.size < 2) {
            throw IllegalArgumentException("CSV must contain a header row and at least one data row.")
        }
        val headers = rows.first().map { it.trim().lowercase() }
        fun col(row: List<String>, name: String): String {
            val idx = headers.indexOf(name.lowercase())
            return if (idx in row.indices) row[idx].trim() else ""
        }

        val today = AppDate.today().toDisplayString()
        val parsed = mutableListOf<ParsedCsvRow>()
        for (i in 1 until rows.size) {
            val r = rows[i]
            if (r.all { it.isBlank() }) continue
            val actId = col(r, "actid").ifBlank { continue }
            val sectionNumber = col(r, "sectionnumber").ifBlank { continue }
            val actCode = col(r, "actcode").ifBlank { actId.substringBefore("_").uppercase() }
            val id = col(r, "id").ifBlank {
                "${actCode.lowercase()}_${sectionNumber.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"
            }
            val orderNum = col(r, "sectionorder").toIntOrNull()
                ?: sectionNumber.filter { it.isDigit() }.toIntOrNull()
                ?: i
            val bareText = col(r, "bareacttext").ifBlank { "Pending Bare Act text import from India Code." }
            val verification = col(r, "verificationstatus").lowercase()
                .takeIf { it == "verified" || it == "unverified" } ?: "unverified"
            val status = col(r, "status").lowercase()
                .takeIf { it == "published" || it == "draft" } ?: "draft"

            val sec = LegalSectionRecord(
                id = id,
                actId = actId,
                actCode = actCode,
                chapterId = col(r, "chapterid").ifBlank { "${actCode.lowercase()}_ch_1" },
                sectionNumber = sectionNumber,
                sectionOrder = orderNum,
                titleEn = col(r, "titleen").ifBlank { "Section $sectionNumber" },
                titleBn = col(r, "titlebn").ifBlank { "ধারা $sectionNumber" },
                bareActText = bareText,
                punishmentSummary = col(r, "punishmentsummary"),
                punishmentTags = col(r, "punishmenttags").split(";").map { it.trim() }.filter { it.isNotBlank() },
                cognizableStatus = col(r, "cognizablestatus"),
                bailableStatus = col(r, "bailablestatus"),
                compoundableStatus = col(r, "compoundablestatus"),
                triableBy = col(r, "triableby"),
                keywords = col(r, "keywords").split(";").map { it.trim() }.filter { it.isNotBlank() },
                sourceUrl = col(r, "sourceurl").ifBlank { "https://www.indiacode.nic.in/" },
                lastVerifiedDate = col(r, "lastverifieddate").ifBlank { today },
                verificationStatus = verification,
                status = status,
                version = 1,
            )

            val engExp = col(r, "simplifiedenglish").takeIf { it.isNotBlank() }?.let {
                LegalExplanationRecord(
                    id = "exp_$id",
                    sectionId = id,
                    actId = actId,
                    simplifiedEnglish = it,
                    editorialNote = "Imported via CSV — separate from official Bare Act.",
                    verificationStatus = verification,
                    status = status,
                )
            }
            val bnExp = col(r, "bengaliexplanation").takeIf { it.isNotBlank() }?.let {
                LegalBengaliExplanationRecord(
                    id = "bn_$id",
                    sectionId = id,
                    actId = actId,
                    bengaliExplanation = it,
                    translatorNote = "CSV থেকে ইমপোর্ট করা সহজ বাংলা ব্যাখ্যা",
                    verificationStatus = verification,
                    status = status,
                )
            }
            parsed.add(ParsedCsvRow(sec, engExp, bnExp))
        }
        if (parsed.isEmpty()) {
            throw IllegalArgumentException("No valid section rows found (requires actId & sectionNumber columns).")
        }
        parsed
    }

    const val CSV_TEMPLATE_HEADER =
        "id,actId,actCode,chapterId,sectionNumber,titleEn,titleBn,bareActText,simplifiedEnglish,bengaliExplanation,punishmentSummary,punishmentTags,cognizableStatus,bailableStatus,compoundableStatus,triableBy,keywords,sourceUrl,verificationStatus,status"

    private fun tokenizeCsv(input: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                inQuotes -> {
                    if (c == '"') {
                        if (i + 1 < input.length && input[i + 1] == '"') {
                            field.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        field.append(c)
                    }
                }
                c == '"' -> inQuotes = true
                c == ',' -> {
                    currentRow.add(field.toString())
                    field.setLength(0)
                }
                c == '\n' -> {
                    currentRow.add(field.toString())
                    field.setLength(0)
                    rows.add(currentRow.toList())
                    currentRow.clear()
                }
                c == '\r' -> Unit
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            rows.add(currentRow.toList())
        }
        return rows
    }
}
