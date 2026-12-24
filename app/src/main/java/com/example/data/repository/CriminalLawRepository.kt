package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.core.util.AppDate
import com.example.domain.library.CriminalLawDataset
import com.example.domain.library.LegalActRecord
import com.example.domain.library.LegalAmendmentRecord
import com.example.domain.library.LegalAuditLogRecord
import com.example.domain.library.LegalBengaliExplanationRecord
import com.example.domain.library.LegalChapterRecord
import com.example.domain.library.LegalExplanationRecord
import com.example.domain.library.LegalImportJobRecord
import com.example.domain.library.LegalJudgmentRecord
import com.example.domain.library.LegalMappingRecord
import com.example.domain.library.LegalOfficialSourceRecord
import com.example.domain.library.LegalSectionRecord
import com.example.domain.library.LegalSubsectionRecord
import com.example.domain.library.LegalVerificationRecord
import com.example.domain.library.LocalPdfAttachment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

enum class LegalOperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

/**
 * Offline-first + Cloud Firestore repository for the Indian Criminal Law Library inside
 * Advocate Library. Preserves all existing app collections and always accesses the
 * provisioned named Firestore database (`R.string.firestore_database_id`).
 */
object CriminalLawRepository {
    private const val SEED_ASSET = "criminal_law_seed.json"
    private const val OVERLAY_FILE = "criminal_law_overlay.json"
    const val ADMIN_EMAIL = "sroy22000@gmail.com"

    const val COL_ACTS = "legal_acts"
    const val COL_CHAPTERS = "legal_chapters"
    const val COL_SECTIONS = "legal_sections"
    const val COL_SUBSECTIONS = "legal_subsections"
    const val COL_EXPLANATIONS = "legal_explanations"
    const val COL_BENGALI = "legal_bengali_explanations"
    const val COL_MAPPINGS = "legal_mappings"
    const val COL_JUDGMENTS = "legal_judgments"
    const val COL_AMENDMENTS = "legal_amendments"
    const val COL_SOURCES = "legal_official_sources"
    const val COL_VERIFICATIONS = "legal_verification_records"
    const val COL_AUDIT_LOGS = "legal_audit_logs"
    const val COL_IMPORT_JOBS = "legal_import_jobs"

    fun firestoreInstance(context: Context): FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    fun currentAdminEmail(): String? {
        val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull() ?: return null
        return user.email
    }

    fun isSignedInAdmin(): Boolean {
        val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull() ?: return false
        return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    fun handleFirestoreError(
        exception: Throwable,
        operationType: LegalOperationType,
        path: String?,
    ): String {
        val causes = generateSequence(exception) { it.cause }
        val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
            ?: causes.firstOrNull { it !is CancellationException }
            ?: exception

        val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        val providerInfo = currentUser?.providerData?.map { p ->
            JSONObject().apply {
                put("providerId", p.providerId)
                put("email", p.email)
            }
        }.orEmpty()

        val json = JSONObject().apply {
            put("error", rootError.message ?: rootError.toString())
            put("operationType", operationType.value)
            put("path", path)
            put("authInfo", JSONObject().apply {
                put("userId", currentUser?.uid)
                put("email", currentUser?.email)
                put("emailVerified", currentUser?.isEmailVerified)
                put("tenantId", currentUser?.tenantId)
                put("providerInfo", JSONArray(providerInfo))
            })
        }.toString()
        Log.e("FirestoreError", "Firestore Error: $json")
        return json
    }

    fun loadDataset(context: Context): CriminalLawDataset {
        val seedRaw = runCatching {
            context.assets.open(SEED_ASSET).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull().orEmpty()
        val base = if (seedRaw.isNotBlank()) parseDatasetJson(seedRaw).getOrElse { CriminalLawDataset() } else CriminalLawDataset()

        val overlayFile = File(context.filesDir, OVERLAY_FILE)
        if (!overlayFile.exists()) return base
        val overlayRaw = runCatching { overlayFile.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
        if (overlayRaw.isBlank()) return base
        val overlay = parseDatasetJson(overlayRaw).getOrElse { return base }
        return mergeDatasets(base, overlay)
    }

    fun saveOverlay(context: Context, overlay: CriminalLawDataset) {
        val file = File(context.filesDir, OVERLAY_FILE)
        file.writeText(serializeDataset(overlay).toString(2), Charsets.UTF_8)
    }

    private fun loadOverlayOnly(context: Context): CriminalLawDataset {
        val overlayFile = File(context.filesDir, OVERLAY_FILE)
        if (!overlayFile.exists()) return CriminalLawDataset()
        val raw = runCatching { overlayFile.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
        return if (raw.isBlank()) CriminalLawDataset() else parseDatasetJson(raw).getOrElse { CriminalLawDataset() }
    }

    private fun mergeDatasets(base: CriminalLawDataset, over: CriminalLawDataset): CriminalLawDataset {
        fun <T> mergeById(a: List<T>, b: List<T>, key: (T) -> String): List<T> {
            val map = linkedMapOf<String, T>()
            a.forEach { map[key(it)] = it }
            b.forEach { map[key(it)] = it }
            return map.values.toList()
        }
        return CriminalLawDataset(
            acts = mergeById(base.acts, over.acts) { it.id },
            chapters = mergeById(base.chapters, over.chapters) { it.id },
            sections = mergeById(base.sections, over.sections) { it.id },
            subsections = mergeById(base.subsections, over.subsections) { it.id },
            explanations = mergeById(base.explanations, over.explanations) { it.id },
            bengaliExplanations = mergeById(base.bengaliExplanations, over.bengaliExplanations) { it.id },
            mappings = mergeById(base.mappings, over.mappings) { it.id },
            judgments = mergeById(base.judgments, over.judgments) { it.id },
            amendments = mergeById(base.amendments, over.amendments) { it.id },
            officialSources = mergeById(base.officialSources, over.officialSources) { it.id },
            verificationRecords = mergeById(base.verificationRecords, over.verificationRecords) { it.id },
            auditLogs = mergeById(base.auditLogs, over.auditLogs) { it.id },
            importJobs = mergeById(base.importJobs, over.importJobs) { it.id },
            localPdfs = mergeById(base.localPdfs, over.localPdfs) { it.id },
        )
    }

    // --- LOCAL ADMIN MUTATIONS (OFFLINE-FIRST + AUDIT LOG) ---
    fun upsertSectionAndExplanations(
        context: Context,
        section: LegalSectionRecord,
        simplifiedEnglish: String? = null,
        bengaliExplanation: String? = null,
        actorEmail: String = "Local Admin",
    ): CriminalLawDataset {
        val current = loadOverlayOnly(context)
        val now = AppDate.today().toDisplayString()
        val expList = current.explanations.toMutableList()
        if (!simplifiedEnglish.isNullOrBlank()) {
            expList.removeAll { it.sectionId == section.id }
            expList.add(
                LegalExplanationRecord(
                    id = "exp_${section.id}",
                    sectionId = section.id,
                    actId = section.actId,
                    simplifiedEnglish = simplifiedEnglish.trim(),
                    editorialNote = "Updated by $actorEmail on $now",
                    verificationStatus = section.verificationStatus,
                    status = section.status,
                )
            )
        }
        val bnList = current.bengaliExplanations.toMutableList()
        if (!bengaliExplanation.isNullOrBlank()) {
            bnList.removeAll { it.sectionId == section.id }
            bnList.add(
                LegalBengaliExplanationRecord(
                    id = "bn_${section.id}",
                    sectionId = section.id,
                    actId = section.actId,
                    bengaliExplanation = bengaliExplanation.trim(),
                    translatorNote = "আপডেট: $now",
                    verificationStatus = section.verificationStatus,
                    status = section.status,
                )
            )
        }
        val audit = LegalAuditLogRecord(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            actorUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty().ifBlank { "local_admin" },
            actorEmail = actorEmail,
            action = "UPSERT_SECTION",
            targetCollection = COL_SECTIONS,
            targetId = section.id,
            summary = "Saved ${section.actCode} Sec. ${section.sectionNumber} (${section.status}, ${section.verificationStatus})",
            version = section.version,
            timestampLabel = now,
        )
        val verif = LegalVerificationRecord(
            id = "ver_${UUID.randomUUID().toString().take(8)}",
            targetCollection = COL_SECTIONS,
            targetId = section.id,
            verificationStatus = section.verificationStatus,
            verifiedByEmail = actorEmail,
            verifiedDate = now,
            sourceUrl = section.sourceUrl,
            note = "Updated via Advocate Library Admin panel.",
        )
        val updatedOverlay = current.copy(
            sections = (current.sections.filterNot { it.id == section.id }) + section,
            explanations = expList,
            bengaliExplanations = bnList,
            auditLogs = (current.auditLogs + audit).takeLast(200),
            verificationRecords = (current.verificationRecords + verif).takeLast(200),
        )
        saveOverlay(context, updatedOverlay)
        return loadDataset(context)
    }

    fun upsertJudgment(context: Context, judgment: LegalJudgmentRecord, actorEmail: String = "Local Admin"): CriminalLawDataset {
        val current = loadOverlayOnly(context)
        val now = AppDate.today().toDisplayString()
        val log = LegalAuditLogRecord(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            actorUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty().ifBlank { "local_admin" },
            actorEmail = actorEmail,
            action = "UPSERT_JUDGMENT",
            targetCollection = COL_JUDGMENTS,
            targetId = judgment.id,
            summary = "Saved judgment ${judgment.caseName} (${judgment.citation})",
            timestampLabel = now,
        )
        saveOverlay(
            context,
            current.copy(
                judgments = current.judgments.filterNot { it.id == judgment.id } + judgment,
                auditLogs = (current.auditLogs + log).takeLast(200),
            )
        )
        return loadDataset(context)
    }

    fun upsertMapping(context: Context, mapping: LegalMappingRecord, actorEmail: String = "Local Admin"): CriminalLawDataset {
        val current = loadOverlayOnly(context)
        val now = AppDate.today().toDisplayString()
        val log = LegalAuditLogRecord(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            actorUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty().ifBlank { "local_admin" },
            actorEmail = actorEmail,
            action = "UPSERT_MAPPING",
            targetCollection = COL_MAPPINGS,
            targetId = mapping.id,
            summary = "Linked ${mapping.oldActId} ${mapping.oldSectionNumber} ↔ ${mapping.newActId} ${mapping.newSectionNumber}",
            timestampLabel = now,
        )
        saveOverlay(
            context,
            current.copy(
                mappings = current.mappings.filterNot { it.id == mapping.id } + mapping,
                auditLogs = (current.auditLogs + log).takeLast(200),
            )
        )
        return loadDataset(context)
    }

    fun addAmendmentAndSource(
        context: Context,
        amendment: LegalAmendmentRecord?,
        source: LegalOfficialSourceRecord?,
        actorEmail: String = "Local Admin",
    ): CriminalLawDataset {
        val current = loadOverlayOnly(context)
        val now = AppDate.today().toDisplayString()
        val log = LegalAuditLogRecord(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            actorUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty().ifBlank { "local_admin" },
            actorEmail = actorEmail,
            action = "UPDATE_AMENDMENT_SOURCE",
            targetCollection = if (amendment != null) COL_AMENDMENTS else COL_SOURCES,
            targetId = amendment?.id ?: source?.id.orEmpty(),
            summary = "Added ${amendment?.amendmentTitle ?: source?.sourceName.orEmpty()}",
            timestampLabel = now,
        )
        saveOverlay(
            context,
            current.copy(
                amendments = if (amendment != null) current.amendments.filterNot { it.id == amendment.id } + amendment else current.amendments,
                officialSources = if (source != null) current.officialSources.filterNot { it.id == source.id } + source else current.officialSources,
                auditLogs = (current.auditLogs + log).takeLast(200),
            )
        )
        return loadDataset(context)
    }

    fun attachLocalPdf(context: Context, actId: String, title: String, uriString: String): CriminalLawDataset {
        val current = loadOverlayOnly(context)
        val pdf = LocalPdfAttachment(
            id = "pdf_${UUID.randomUUID().toString().take(8)}",
            actId = actId,
            title = title,
            uriString = uriString,
            addedDate = AppDate.today().toDisplayString(),
        )
        saveOverlay(context, current.copy(localPdfs = current.localPdfs + pdf))
        return loadDataset(context)
    }

    // --- STAGED BULK IMPORT (JSON & CSV) WITH PROGRESS ---
    suspend fun importJsonStaged(
        context: Context,
        jsonText: String,
        sourceLabel: String,
        onProgress: (processed: Int, total: Int) -> Unit,
    ): Result<LegalImportJobRecord> = withContext(Dispatchers.IO) {
        runCatching {
            val incoming = parseDatasetJson(jsonText).getOrThrow()
            val total = incoming.sections.size + incoming.chapters.size + incoming.mappings.size +
                incoming.judgments.size + incoming.subsections.size + incoming.explanations.size +
                incoming.bengaliExplanations.size + incoming.amendments.size + incoming.officialSources.size
            if (total == 0) {
                throw IllegalArgumentException("No importable records found in JSON.")
            }
            val merged = mergeDatasets(loadOverlayOnly(context), incoming)
            var done = 0
            listOf(
                incoming.chapters.size,
                incoming.sections.size,
                incoming.subsections.size,
                incoming.explanations.size,
                incoming.bengaliExplanations.size,
                incoming.mappings.size,
                incoming.judgments.size,
                incoming.amendments.size,
                incoming.officialSources.size,
            ).forEach { count ->
                done += count
                onProgress(done, total)
            }
            val job = LegalImportJobRecord(
                id = "job_${UUID.randomUUID().toString().take(8)}",
                actorUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty().ifBlank { "local_admin" },
                sourceLabel = sourceLabel,
                actId = incoming.sections.firstOrNull()?.actId.orEmpty(),
                totalRecords = total,
                processedRecords = done,
                failedRecords = 0,
                jobStatus = "completed",
                createdDateLabel = AppDate.today().toDisplayString(),
            )
            saveOverlay(context, merged.copy(importJobs = (merged.importJobs + job).takeLast(50)))
            job
        }
    }

    suspend fun importCsvStaged(
        context: Context,
        csvText: String,
        sourceLabel: String,
        onProgress: (processed: Int, total: Int) -> Unit,
    ): Result<LegalImportJobRecord> = withContext(Dispatchers.IO) {
        runCatching {
            val rows = CriminalLawCsvParser.parseCsvRows(csvText).getOrThrow()
            val total = rows.size
            val secs = mutableListOf<LegalSectionRecord>()
            val exps = mutableListOf<LegalExplanationRecord>()
            val bns = mutableListOf<LegalBengaliExplanationRecord>()
            rows.forEachIndexed { idx, row ->
                secs.add(row.section)
                row.explanation?.let { exps.add(it) }
                row.bengaliExplanation?.let { bns.add(it) }
                if (idx % 10 == 0 || idx == total - 1) onProgress(idx + 1, total)
            }
            val incoming = CriminalLawDataset(
                sections = secs,
                explanations = exps,
                bengaliExplanations = bns,
            )
            val merged = mergeDatasets(loadOverlayOnly(context), incoming)
            val job = LegalImportJobRecord(
                id = "job_${UUID.randomUUID().toString().take(8)}",
                actorUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull().orEmpty().ifBlank { "local_admin" },
                sourceLabel = sourceLabel,
                actId = secs.firstOrNull()?.actId.orEmpty(),
                totalRecords = total,
                processedRecords = total,
                failedRecords = 0,
                jobStatus = "completed",
                createdDateLabel = AppDate.today().toDisplayString(),
            )
            saveOverlay(context, merged.copy(importJobs = (merged.importJobs + job).takeLast(50)))
            job
        }
    }

    // --- CLOUD FIRESTORE SYNC (NAMED DATABASE ONLY) ---
    suspend fun syncPublishedFromFirestore(context: Context): Result<Int> = withContext(Dispatchers.IO) {
        val db = firestoreInstance(context)
        val user = FirebaseAuth.getInstance().currentUser
            ?: return@withContext Result.failure(IllegalStateException("Sign in with Google in Admin & Cloud Sync to sync with Firestore."))
        val isAdmin = user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)

        try {
            fun queryFor(col: String) = if (isAdmin) {
                db.collection(col)
            } else {
                db.collection(col).whereEqualTo("status", "published")
            }

            val secSnap = queryFor(COL_SECTIONS).get().await()
            val sections = secSnap.documents.mapNotNull { d ->
                val data = d.data ?: return@mapNotNull null
                LegalSectionRecord(
                    id = d.id,
                    actId = data["actId"] as? String ?: return@mapNotNull null,
                    actCode = data["actCode"] as? String ?: "",
                    chapterId = data["chapterId"] as? String ?: "",
                    sectionNumber = data["sectionNumber"] as? String ?: "",
                    sectionOrder = (data["sectionOrder"] as? Number)?.toInt() ?: 0,
                    titleEn = data["titleEn"] as? String ?: "",
                    titleBn = data["titleBn"] as? String ?: "",
                    bareActText = data["bareActText"] as? String ?: "",
                    punishmentSummary = data["punishmentSummary"] as? String ?: "",
                    cognizableStatus = data["cognizableStatus"] as? String ?: "",
                    bailableStatus = data["bailableStatus"] as? String ?: "",
                    compoundableStatus = data["compoundableStatus"] as? String ?: "",
                    triableBy = data["triableBy"] as? String ?: "",
                    sourceUrl = data["sourceUrl"] as? String ?: "",
                    lastVerifiedDate = data["lastVerifiedDate"] as? String ?: "",
                    verificationStatus = data["verificationStatus"] as? String ?: "unverified",
                    status = data["status"] as? String ?: "published",
                    version = (data["version"] as? Number)?.toInt() ?: 1,
                )
            }

            if (sections.isNotEmpty()) {
                val merged = mergeDatasets(loadOverlayOnly(context), CriminalLawDataset(sections = sections))
                saveOverlay(context, merged)
            }
            Result.success(sections.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, LegalOperationType.LIST, COL_SECTIONS)
            Result.failure(e)
        }
    }

    suspend fun pushDatasetToFirestore(
        context: Context,
        dataset: CriminalLawDataset,
        onProgress: (processed: Int, total: Int) -> Unit,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val user = FirebaseAuth.getInstance().currentUser
            ?: return@withContext Result.failure(IllegalStateException("Admin Google Sign-In required to push to Firestore."))
        if (!(user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true))) {
            return@withContext Result.failure(SecurityException("Only verified admin ($ADMIN_EMAIL) can publish to Firestore."))
        }

        val db = firestoreInstance(context)
        val total = dataset.acts.size + dataset.chapters.size + dataset.sections.size +
            dataset.subsections.size + dataset.explanations.size + dataset.bengaliExplanations.size +
            dataset.mappings.size + dataset.judgments.size + dataset.amendments.size + dataset.officialSources.size
        var done = 0

        try {
            suspend fun writeMap(col: String, id: String, raw: Map<String, Any?>) {
                val clean = raw.filterValues { it != null }.toMutableMap()
                clean["createdAt"] = FieldValue.serverTimestamp()
                clean["updatedAt"] = FieldValue.serverTimestamp()
                db.collection(col).document(id).set(clean).await()
                done++
                onProgress(done, total)
            }

            dataset.acts.forEach { a ->
                writeMap(COL_ACTS, a.id, mapOf(
                    "code" to a.code, "title" to a.title, "titleBn" to a.titleBn,
                    "actNumber" to a.actNumber, "year" to a.year, "era" to a.era,
                    "totalSections" to a.totalSections, "sectionRange" to a.sectionRange,
                    "enactmentDate" to a.enactmentDate, "commencementDate" to a.commencementDate,
                    "repealNote" to a.repealNote, "indiaCodeUrl" to a.indiaCodeUrl,
                    "gazetteUrl" to a.gazetteUrl, "status" to a.status,
                    "verificationStatus" to a.verificationStatus,
                ))
            }
            dataset.chapters.forEach { c ->
                writeMap(COL_CHAPTERS, c.id, mapOf(
                    "actId" to c.actId, "chapterNumber" to c.chapterNumber,
                    "orderIndex" to c.orderIndex, "titleEn" to c.titleEn,
                    "titleBn" to c.titleBn, "sectionRange" to c.sectionRange,
                    "status" to c.status,
                ))
            }
            dataset.sections.forEach { s ->
                writeMap(COL_SECTIONS, s.id, mapOf(
                    "actId" to s.actId, "actCode" to s.actCode, "chapterId" to s.chapterId,
                    "sectionNumber" to s.sectionNumber, "sectionOrder" to s.sectionOrder,
                    "titleEn" to s.titleEn, "titleBn" to s.titleBn, "bareActText" to s.bareActText,
                    "provisos" to s.provisos, "explanationsText" to s.explanationsText,
                    "illustrations" to s.illustrations, "ingredients" to s.ingredients,
                    "applicability" to s.applicability, "exceptionsDefences" to s.exceptionsDefences,
                    "punishmentSummary" to s.punishmentSummary, "punishmentTags" to s.punishmentTags,
                    "cognizableStatus" to s.cognizableStatus, "bailableStatus" to s.bailableStatus,
                    "compoundableStatus" to s.compoundableStatus, "triableBy" to s.triableBy,
                    "relatedSectionIds" to s.relatedSectionIds, "keywords" to s.keywords,
                    "sourceUrl" to s.sourceUrl, "lastVerifiedDate" to s.lastVerifiedDate,
                    "verificationStatus" to s.verificationStatus, "status" to s.status,
                    "version" to s.version,
                ))
            }
            dataset.subsections.forEach { ss ->
                writeMap(COL_SUBSECTIONS, ss.id, mapOf(
                    "sectionId" to ss.sectionId, "actId" to ss.actId, "label" to ss.label,
                    "orderIndex" to ss.orderIndex, "textEn" to ss.textEn, "textBn" to ss.textBn,
                    "clauses" to ss.clauses, "status" to ss.status,
                ))
            }
            dataset.explanations.forEach { e ->
                writeMap(COL_EXPLANATIONS, e.id, mapOf(
                    "sectionId" to e.sectionId, "actId" to e.actId,
                    "simplifiedEnglish" to e.simplifiedEnglish, "editorialNote" to e.editorialNote,
                    "verificationStatus" to e.verificationStatus, "status" to e.status,
                ))
            }
            dataset.bengaliExplanations.forEach { b ->
                writeMap(COL_BENGALI, b.id, mapOf(
                    "sectionId" to b.sectionId, "actId" to b.actId,
                    "bengaliExplanation" to b.bengaliExplanation, "translatorNote" to b.translatorNote,
                    "verificationStatus" to b.verificationStatus, "status" to b.status,
                ))
            }
            dataset.mappings.forEach { m ->
                writeMap(COL_MAPPINGS, m.id, mapOf(
                    "pairType" to m.pairType, "oldActId" to m.oldActId,
                    "oldSectionNumber" to m.oldSectionNumber, "oldSectionId" to m.oldSectionId,
                    "oldProvisionSummary" to m.oldProvisionSummary, "newActId" to m.newActId,
                    "newSectionNumber" to m.newSectionNumber, "newSectionId" to m.newSectionId,
                    "newProvisionSummary" to m.newProvisionSummary, "changeType" to m.changeType,
                    "relationCardinality" to m.relationCardinality,
                    "changeExplanationEn" to m.changeExplanationEn,
                    "changeExplanationBn" to m.changeExplanationBn,
                    "punishmentProcedureChanges" to m.punishmentProcedureChanges,
                    "verificationStatus" to m.verificationStatus, "status" to m.status,
                ))
            }
            dataset.judgments.forEach { j ->
                writeMap(COL_JUDGMENTS, j.id, mapOf(
                    "caseName" to j.caseName, "citation" to j.citation, "courtName" to j.courtName,
                    "judgmentDate" to j.judgmentDate, "caseNumber" to j.caseNumber,
                    "lawEra" to j.lawEra, "relatedActCodes" to j.relatedActCodes,
                    "relatedSectionIds" to j.relatedSectionIds, "facts" to j.facts,
                    "legalIssues" to j.legalIssues, "decision" to j.decision,
                    "ratioPrinciple" to j.ratioPrinciple, "ratioPrincipleBn" to j.ratioPrincipleBn,
                    "relevantParagraphs" to j.relevantParagraphs, "officialSourceUrl" to j.officialSourceUrl,
                    "verificationStatus" to j.verificationStatus, "status" to j.status,
                ))
            }
            dataset.amendments.forEach { am ->
                writeMap(COL_AMENDMENTS, am.id, mapOf(
                    "actId" to am.actId, "sectionId" to am.sectionId,
                    "amendmentTitle" to am.amendmentTitle, "amendmentDate" to am.amendmentDate,
                    "gazetteRef" to am.gazetteRef, "summary" to am.summary,
                    "sourceUrl" to am.sourceUrl, "status" to am.status,
                ))
            }
            dataset.officialSources.forEach { src ->
                writeMap(COL_SOURCES, src.id, mapOf(
                    "actId" to src.actId, "sectionId" to src.sectionId,
                    "sourceName" to src.sourceName, "sourceType" to src.sourceType,
                    "url" to src.url, "referenceNote" to src.referenceNote,
                    "lastVerifiedDate" to src.lastVerifiedDate, "status" to src.status,
                ))
            }

            // Record append-only audit log
            db.collection(COL_AUDIT_LOGS).document("sync_${UUID.randomUUID().toString().take(8)}").set(
                mapOf(
                    "actorUid" to user.uid,
                    "actorEmail" to (user.email ?: ADMIN_EMAIL),
                    "action" to "SYNC_DATASET",
                    "targetCollection" to COL_SECTIONS,
                    "targetId" to "all_criminal_laws",
                    "summary" to "Published $done criminal law records to Firestore.",
                    "version" to 1,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(done)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, LegalOperationType.WRITE, COL_SECTIONS)
            Result.failure(e)
        }
    }

    // --- PURE JSON PARSER / SERIALIZER (TESTABLE IN ROBOLECTRIC) ---
    fun parseDatasetJson(raw: String): Result<CriminalLawDataset> = runCatching {
        val trimmed = raw.trim()
        val root = if (trimmed.startsWith("[")) {
            JSONObject().put("sections", JSONArray(trimmed))
        } else {
            JSONObject(trimmed)
        }
        CriminalLawDataset(
            acts = root.optObjList("acts") { o ->
                LegalActRecord(
                    id = o.optString("id"), code = o.optString("code"), title = o.optString("title"),
                    titleBn = o.optString("titleBn"), actNumber = o.optString("actNumber"),
                    year = o.optInt("year", 2023), era = o.optString("era", "current"),
                    totalSections = o.optInt("totalSections", 0), sectionRange = o.optString("sectionRange"),
                    enactmentDate = o.optString("enactmentDate"), commencementDate = o.optString("commencementDate"),
                    repealNote = o.optString("repealNote"), indiaCodeUrl = o.optString("indiaCodeUrl"),
                    gazetteUrl = o.optString("gazetteUrl"), status = o.optString("status", "published"),
                    verificationStatus = o.optString("verificationStatus", "verified"),
                )
            },
            chapters = root.optObjList("chapters") { o ->
                LegalChapterRecord(
                    id = o.optString("id"), actId = o.optString("actId"),
                    chapterNumber = o.optString("chapterNumber"), orderIndex = o.optInt("orderIndex", 0),
                    titleEn = o.optString("titleEn"), titleBn = o.optString("titleBn"),
                    sectionRange = o.optString("sectionRange"), status = o.optString("status", "published"),
                )
            },
            sections = root.optObjList("sections") { o ->
                LegalSectionRecord(
                    id = o.optString("id"), actId = o.optString("actId"), actCode = o.optString("actCode"),
                    chapterId = o.optString("chapterId"), sectionNumber = o.optString("sectionNumber"),
                    sectionOrder = o.optInt("sectionOrder", 0), titleEn = o.optString("titleEn"),
                    titleBn = o.optString("titleBn"), bareActText = o.optString("bareActText"),
                    provisos = o.optStrList("provisos"), explanationsText = o.optStrList("explanationsText"),
                    illustrations = o.optStrList("illustrations"), ingredients = o.optStrList("ingredients"),
                    applicability = o.optString("applicability"), exceptionsDefences = o.optString("exceptionsDefences"),
                    punishmentSummary = o.optString("punishmentSummary"), punishmentTags = o.optStrList("punishmentTags"),
                    cognizableStatus = o.optString("cognizableStatus"), bailableStatus = o.optString("bailableStatus"),
                    compoundableStatus = o.optString("compoundableStatus"), triableBy = o.optString("triableBy"),
                    relatedSectionIds = o.optStrList("relatedSectionIds"), keywords = o.optStrList("keywords"),
                    sourceUrl = o.optString("sourceUrl"), lastVerifiedDate = o.optString("lastVerifiedDate"),
                    verificationStatus = o.optString("verificationStatus", "unverified"),
                    status = o.optString("status", "published"), version = o.optInt("version", 1),
                )
            },
            subsections = root.optObjList("subsections") { o ->
                LegalSubsectionRecord(
                    id = o.optString("id"), sectionId = o.optString("sectionId"), actId = o.optString("actId"),
                    label = o.optString("label"), orderIndex = o.optInt("orderIndex", 0),
                    textEn = o.optString("textEn"), textBn = o.optString("textBn"),
                    clauses = o.optStrList("clauses"), status = o.optString("status", "published"),
                )
            },
            explanations = root.optObjList("explanations") { o ->
                LegalExplanationRecord(
                    id = o.optString("id"), sectionId = o.optString("sectionId"), actId = o.optString("actId"),
                    simplifiedEnglish = o.optString("simplifiedEnglish"), editorialNote = o.optString("editorialNote"),
                    verificationStatus = o.optString("verificationStatus", "unverified"),
                    status = o.optString("status", "published"),
                )
            },
            bengaliExplanations = root.optObjList("bengaliExplanations") { o ->
                LegalBengaliExplanationRecord(
                    id = o.optString("id"), sectionId = o.optString("sectionId"), actId = o.optString("actId"),
                    bengaliExplanation = o.optString("bengaliExplanation"), translatorNote = o.optString("translatorNote"),
                    verificationStatus = o.optString("verificationStatus", "unverified"),
                    status = o.optString("status", "published"),
                )
            },
            mappings = root.optObjList("mappings") { o ->
                LegalMappingRecord(
                    id = o.optString("id"), pairType = o.optString("pairType", "IPC_BNS"),
                    oldActId = o.optString("oldActId"), oldSectionNumber = o.optString("oldSectionNumber"),
                    oldSectionId = o.optString("oldSectionId"), oldProvisionSummary = o.optString("oldProvisionSummary"),
                    newActId = o.optString("newActId"), newSectionNumber = o.optString("newSectionNumber"),
                    newSectionId = o.optString("newSectionId"), newProvisionSummary = o.optString("newProvisionSummary"),
                    changeType = o.optString("changeType", "modified"),
                    relationCardinality = o.optString("relationCardinality", "one_to_one"),
                    changeExplanationEn = o.optString("changeExplanationEn"),
                    changeExplanationBn = o.optString("changeExplanationBn"),
                    punishmentProcedureChanges = o.optString("punishmentProcedureChanges"),
                    verificationStatus = o.optString("verificationStatus", "unverified"),
                    status = o.optString("status", "published"),
                )
            },
            judgments = root.optObjList("judgments") { o ->
                LegalJudgmentRecord(
                    id = o.optString("id"), caseName = o.optString("caseName"), citation = o.optString("citation"),
                    courtName = o.optString("courtName"), judgmentDate = o.optString("judgmentDate"),
                    caseNumber = o.optString("caseNumber"), lawEra = o.optString("lawEra", "old_law"),
                    relatedActCodes = o.optStrList("relatedActCodes"), relatedSectionIds = o.optStrList("relatedSectionIds"),
                    facts = o.optString("facts"), legalIssues = o.optString("legalIssues"),
                    decision = o.optString("decision"), ratioPrinciple = o.optString("ratioPrinciple"),
                    ratioPrincipleBn = o.optString("ratioPrincipleBn"), relevantParagraphs = o.optString("relevantParagraphs"),
                    officialSourceUrl = o.optString("officialSourceUrl"),
                    verificationStatus = o.optString("verificationStatus", "unverified"),
                    status = o.optString("status", "published"),
                )
            },
            amendments = root.optObjList("amendments") { o ->
                LegalAmendmentRecord(
                    id = o.optString("id"), actId = o.optString("actId"), sectionId = o.optString("sectionId"),
                    amendmentTitle = o.optString("amendmentTitle"), amendmentDate = o.optString("amendmentDate"),
                    gazetteRef = o.optString("gazetteRef"), summary = o.optString("summary"),
                    sourceUrl = o.optString("sourceUrl"), status = o.optString("status", "published"),
                )
            },
            officialSources = root.optObjList("officialSources") { o ->
                LegalOfficialSourceRecord(
                    id = o.optString("id"), actId = o.optString("actId"), sectionId = o.optString("sectionId"),
                    sourceName = o.optString("sourceName"), sourceType = o.optString("sourceType", "india_code"),
                    url = o.optString("url"), referenceNote = o.optString("referenceNote"),
                    lastVerifiedDate = o.optString("lastVerifiedDate"), status = o.optString("status", "published"),
                )
            },
            verificationRecords = root.optObjList("verificationRecords") { o ->
                LegalVerificationRecord(
                    id = o.optString("id"), targetCollection = o.optString("targetCollection"),
                    targetId = o.optString("targetId"), verificationStatus = o.optString("verificationStatus"),
                    verifiedByEmail = o.optString("verifiedByEmail"), verifiedDate = o.optString("verifiedDate"),
                    sourceUrl = o.optString("sourceUrl"), note = o.optString("note"),
                )
            },
            auditLogs = root.optObjList("auditLogs") { o ->
                LegalAuditLogRecord(
                    id = o.optString("id"), actorUid = o.optString("actorUid"), actorEmail = o.optString("actorEmail"),
                    action = o.optString("action"), targetCollection = o.optString("targetCollection"),
                    targetId = o.optString("targetId"), summary = o.optString("summary"),
                    version = o.optInt("version", 1), timestampLabel = o.optString("timestampLabel"),
                )
            },
            importJobs = root.optObjList("importJobs") { o ->
                LegalImportJobRecord(
                    id = o.optString("id"), actorUid = o.optString("actorUid"), sourceLabel = o.optString("sourceLabel"),
                    actId = o.optString("actId"), totalRecords = o.optInt("totalRecords", 0),
                    processedRecords = o.optInt("processedRecords", 0), failedRecords = o.optInt("failedRecords", 0),
                    jobStatus = o.optString("jobStatus", "completed"), errorNote = o.optString("errorNote"),
                    createdDateLabel = o.optString("createdDateLabel"),
                )
            },
            localPdfs = root.optObjList("localPdfs") { o ->
                LocalPdfAttachment(
                    id = o.optString("id"), actId = o.optString("actId"), title = o.optString("title"),
                    uriString = o.optString("uriString"), addedDate = o.optString("addedDate"),
                )
            },
        )
    }

    private fun serializeDataset(d: CriminalLawDataset): JSONObject = JSONObject().apply {
        put("schemaVersion", "1.0")
        put("sections", JSONArray().apply {
            d.sections.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("actId", s.actId); put("actCode", s.actCode)
                    put("chapterId", s.chapterId); put("sectionNumber", s.sectionNumber)
                    put("sectionOrder", s.sectionOrder); put("titleEn", s.titleEn); put("titleBn", s.titleBn)
                    put("bareActText", s.bareActText); put("provisos", JSONArray(s.provisos))
                    put("explanationsText", JSONArray(s.explanationsText)); put("illustrations", JSONArray(s.illustrations))
                    put("ingredients", JSONArray(s.ingredients)); put("applicability", s.applicability)
                    put("exceptionsDefences", s.exceptionsDefences); put("punishmentSummary", s.punishmentSummary)
                    put("punishmentTags", JSONArray(s.punishmentTags)); put("cognizableStatus", s.cognizableStatus)
                    put("bailableStatus", s.bailableStatus); put("compoundableStatus", s.compoundableStatus)
                    put("triableBy", s.triableBy); put("relatedSectionIds", JSONArray(s.relatedSectionIds))
                    put("keywords", JSONArray(s.keywords)); put("sourceUrl", s.sourceUrl)
                    put("lastVerifiedDate", s.lastVerifiedDate); put("verificationStatus", s.verificationStatus)
                    put("status", s.status); put("version", s.version)
                })
            }
        })
        put("explanations", JSONArray().apply {
            d.explanations.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id); put("sectionId", e.sectionId); put("actId", e.actId)
                    put("simplifiedEnglish", e.simplifiedEnglish); put("editorialNote", e.editorialNote)
                    put("verificationStatus", e.verificationStatus); put("status", e.status)
                })
            }
        })
        put("bengaliExplanations", JSONArray().apply {
            d.bengaliExplanations.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id); put("sectionId", b.sectionId); put("actId", b.actId)
                    put("bengaliExplanation", b.bengaliExplanation); put("translatorNote", b.translatorNote)
                    put("verificationStatus", b.verificationStatus); put("status", b.status)
                })
            }
        })
        put("mappings", JSONArray().apply {
            d.mappings.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id); put("pairType", m.pairType); put("oldActId", m.oldActId)
                    put("oldSectionNumber", m.oldSectionNumber); put("oldSectionId", m.oldSectionId)
                    put("oldProvisionSummary", m.oldProvisionSummary); put("newActId", m.newActId)
                    put("newSectionNumber", m.newSectionNumber); put("newSectionId", m.newSectionId)
                    put("newProvisionSummary", m.newProvisionSummary); put("changeType", m.changeType)
                    put("relationCardinality", m.relationCardinality); put("changeExplanationEn", m.changeExplanationEn)
                    put("changeExplanationBn", m.changeExplanationBn)
                    put("punishmentProcedureChanges", m.punishmentProcedureChanges)
                    put("verificationStatus", m.verificationStatus); put("status", m.status)
                })
            }
        })
        put("judgments", JSONArray().apply {
            d.judgments.forEach { j ->
                put(JSONObject().apply {
                    put("id", j.id); put("caseName", j.caseName); put("citation", j.citation)
                    put("courtName", j.courtName); put("judgmentDate", j.judgmentDate)
                    put("caseNumber", j.caseNumber); put("lawEra", j.lawEra)
                    put("relatedActCodes", JSONArray(j.relatedActCodes)); put("relatedSectionIds", JSONArray(j.relatedSectionIds))
                    put("facts", j.facts); put("legalIssues", j.legalIssues); put("decision", j.decision)
                    put("ratioPrinciple", j.ratioPrinciple); put("ratioPrincipleBn", j.ratioPrincipleBn)
                    put("relevantParagraphs", j.relevantParagraphs); put("officialSourceUrl", j.officialSourceUrl)
                    put("verificationStatus", j.verificationStatus); put("status", j.status)
                })
            }
        })
        put("amendments", JSONArray().apply {
            d.amendments.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id); put("actId", a.actId); put("sectionId", a.sectionId)
                    put("amendmentTitle", a.amendmentTitle); put("amendmentDate", a.amendmentDate)
                    put("gazetteRef", a.gazetteRef); put("summary", a.summary)
                    put("sourceUrl", a.sourceUrl); put("status", a.status)
                })
            }
        })
        put("officialSources", JSONArray().apply {
            d.officialSources.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id); put("actId", s.actId); put("sectionId", s.sectionId)
                    put("sourceName", s.sourceName); put("sourceType", s.sourceType)
                    put("url", s.url); put("referenceNote", s.referenceNote)
                    put("lastVerifiedDate", s.lastVerifiedDate); put("status", s.status)
                })
            }
        })
        put("verificationRecords", JSONArray().apply {
            d.verificationRecords.forEach { v ->
                put(JSONObject().apply {
                    put("id", v.id); put("targetCollection", v.targetCollection); put("targetId", v.targetId)
                    put("verificationStatus", v.verificationStatus); put("verifiedByEmail", v.verifiedByEmail)
                    put("verifiedDate", v.verifiedDate); put("sourceUrl", v.sourceUrl); put("note", v.note)
                })
            }
        })
        put("auditLogs", JSONArray().apply {
            d.auditLogs.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("actorUid", l.actorUid); put("actorEmail", l.actorEmail)
                    put("action", l.action); put("targetCollection", l.targetCollection); put("targetId", l.targetId)
                    put("summary", l.summary); put("version", l.version); put("timestampLabel", l.timestampLabel)
                })
            }
        })
        put("importJobs", JSONArray().apply {
            d.importJobs.forEach { j ->
                put(JSONObject().apply {
                    put("id", j.id); put("actorUid", j.actorUid); put("sourceLabel", j.sourceLabel)
                    put("actId", j.actId); put("totalRecords", j.totalRecords)
                    put("processedRecords", j.processedRecords); put("failedRecords", j.failedRecords)
                    put("jobStatus", j.jobStatus); put("errorNote", j.errorNote)
                    put("createdDateLabel", j.createdDateLabel)
                })
            }
        })
        put("localPdfs", JSONArray().apply {
            d.localPdfs.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id); put("actId", p.actId); put("title", p.title)
                    put("uriString", p.uriString); put("addedDate", p.addedDate)
                })
            }
        })
    }

    private fun <T> JSONObject.optObjList(key: String, mapper: (JSONObject) -> T): List<T> {
        val arr = optJSONArray(key) ?: return emptyList()
        val list = mutableListOf<T>()
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { list.add(mapper(it)) }
        }
        return list
    }

    private fun JSONObject.optStrList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) list.add(arr.optString(i))
        return list.filter { it.isNotBlank() }
    }
}
