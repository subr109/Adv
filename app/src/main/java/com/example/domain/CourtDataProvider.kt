package com.example.domain

import com.example.data.local.entity.CaseStatus
import com.example.data.local.entity.CourtDataSource
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CourtPartyPayload(
    val name: String,
    val role: String,
    val advocateName: String = "",
)

data class CourtHearingPayload(
    val hearingDate: String,
    val businessRecorded: String,
    val nextDateSet: String = "",
    val purpose: String = "",
)

data class CourtOrderPayload(
    val orderDate: String,
    val orderType: String,
    val summaryText: String,
)

data class CourtCasePayload(
    val cnr: String,
    val caseNumber: String = "",
    val caseTitle: String = "",
    val caseType: String = "",
    val courtName: String = "",
    val courtNumber: String = "",
    val judgeName: String = "",
    val filingDate: String = "",
    val firstHearingDate: String = "",
    val nextHearingDate: String = "",
    val status: CaseStatus = CaseStatus.PENDING,
    val stage: String = "",
    val acts: String = "",
    val petitionerAdvocate: String = "",
    val respondentAdvocate: String = "",
    val parties: List<CourtPartyPayload> = emptyList(),
    val hearingHistory: List<CourtHearingPayload> = emptyList(),
    val orders: List<CourtOrderPayload> = emptyList(),
    val source: CourtDataSource = CourtDataSource.MANUAL,
)

sealed class CourtFetchResult {
    data class Success(val payload: CourtCasePayload) : CourtFetchResult()
    data class Disabled(val message: String) : CourtFetchResult()
    data class RequiresInteractiveWebView(val url: String) : CourtFetchResult()
    data class Failure(val reason: String) : CourtFetchResult()
}

interface CourtDataProvider {
    val providerName: String
    val source: CourtDataSource
    suspend fun fetchByCnr(cnr: String): CourtFetchResult
}

/**
 * Provider 1: Official eCourts WebView where the USER solves the CAPTCHA.
 * Never bypasses CAPTCHA or scrapes automatically.
 */
class EcourtsWebViewCourtProvider : CourtDataProvider {
    override val providerName: String = "Official eCourts Portal (User CAPTCHA)"
    override val source: CourtDataSource = CourtDataSource.ECOURTS_WEBVIEW

    override suspend fun fetchByCnr(cnr: String): CourtFetchResult {
        val validation = CnrValidator.validate(cnr)
        if (validation is CnrValidationResult.Invalid) {
            return CourtFetchResult.Failure(validation.reason)
        }
        return CourtFetchResult.RequiresInteractiveWebView(
            url = "https://services.ecourts.gov.in/ecourts_home/index.php?p=casestatus/index"
        )
    }

    companion object {
        private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        private val mapAdapter = moshi.adapter<Map<String, Any?>>(
            Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
        )

        /**
         * Pre-fills only the CNR input field on the official eCourts page so the advocate
         * only has to solve the CAPTCHA and press Search (no CAPTCHA bypass or scraping).
         */
        fun buildPrefillCnrJs(cnr: String): String {
            val safe = CnrValidator.normalize(cnr)
            return """
                (function() {
                    var el = document.getElementById('cino') ||
                             document.querySelector('input[name="cino"]') ||
                             document.querySelector('input[placeholder*="CNR" i]');
                    if (el) {
                        el.value = '$safe';
                        el.dispatchEvent(new Event('input', { bubbles: true }));
                        el.dispatchEvent(new Event('change', { bubbles: true }));
                    }
                })();
            """.trimIndent()
        }

        /**
         * JavaScript executed ONLY after the user solves the CAPTCHA and taps "Import from Page".
         * Extracts visible eCourts case summary table text cleanly.
         */
        val EXTRACT_CASE_TEXT_JS = """
            (function() {
                var bodyText = document.body ? document.body.innerText : "";
                return JSON.stringify({
                    title: document.title || "",
                    text: bodyText.substring(0, 16000)
                });
            })();
        """.trimIndent()

        fun normalizeIndianDate(raw: String): String {
            val trimmed = raw.trim()
            if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) return trimmed
            val dmy = Regex("(\\d{1,2})[-/](\\d{1,2})[-/](\\d{4})").find(trimmed)
            if (dmy != null) {
                val (d, m, y) = dmy.destructured
                return "%s-%02d-%02d".format(y, m.toInt().coerceIn(1, 12), d.toInt().coerceIn(1, 31))
            }
            return trimmed
        }

        fun parseExtractedPageText(cnr: String, rawPageJson: String): CourtCasePayload? {
            val map = runCatching { mapAdapter.fromJson(rawPageJson) }.getOrNull() ?: return null
            val text = (map["text"] as? String)?.trim().orEmpty()
            if (text.length < 40) return null

            val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }

            fun findField(vararg labels: String): String {
                for (i in lines.indices) {
                    val line = lines[i]
                    for (label in labels) {
                        if (line.contains(label, ignoreCase = true)) {
                            val afterColon = line.substringAfter(":", "").trim()
                            if (afterColon.isNotEmpty() && !afterColon.equals(label, ignoreCase = true)) {
                                return afterColon
                            }
                            if (i + 1 < lines.size) {
                                return lines[i + 1]
                            }
                        }
                    }
                }
                return ""
            }

            val caseType = findField("Case Type")
            val filingDate = normalizeIndianDate(findField("Filing Date"))
            val firstHearing = normalizeIndianDate(findField("First Hearing Date"))
            val nextHearing = normalizeIndianDate(findField("Next Hearing Date"))
            val stage = findField("Case Stage", "Stage of Case")
            val courtAndJudge = findField("Court Number and Judge", "Court Name")
            val acts = findField("Under Act(s)", "Act")
            val statusStr = findField("Case Status")
            val status = if (statusStr.contains("Disposed", ignoreCase = true)) {
                CaseStatus.DISPOSED
            } else {
                CaseStatus.PENDING
            }

            val petitioner = findField("Petitioner and Advocate", "Petitioner")
            val respondent = findField("Respondent and Advocate", "Respondent")
            val petName = petitioner.substringBefore("Advocate").trim()
            val resName = respondent.substringBefore("Advocate").trim()
            val title = if (petName.isNotEmpty() && resName.isNotEmpty()) {
                "$petName vs. $resName"
            } else {
                "Case ${CnrValidator.normalize(cnr)}"
            }

            val parties = buildList {
                if (petName.isNotEmpty()) {
                    add(CourtPartyPayload(name = petName, role = "PETITIONER", advocateName = petitioner.substringAfter("Advocate", "").trim(':', ' ')))
                }
                if (resName.isNotEmpty()) {
                    add(CourtPartyPayload(name = resName, role = "RESPONDENT", advocateName = respondent.substringAfter("Advocate", "").trim(':', ' ')))
                }
            }

            val orders = buildList {
                lines.forEachIndexed { idx, line ->
                    if (line.contains("Order Date", ignoreCase = true) || line.contains("Interim Order", ignoreCase = true)) {
                        val dateMatch = Regex("(\\d{1,2}[-/]\\d{1,2}[-/]\\d{4}|\\d{4}-\\d{2}-\\d{2})").find(line)
                        val summary = lines.getOrNull(idx + 1).orEmpty()
                        if (dateMatch != null && summary.isNotBlank()) {
                            add(
                                CourtOrderPayload(
                                    orderDate = normalizeIndianDate(dateMatch.value),
                                    orderType = "eCourts Order",
                                    summaryText = summary,
                                )
                            )
                        }
                    }
                }
            }

            return CourtCasePayload(
                cnr = CnrValidator.normalize(cnr),
                caseNumber = findField("Registration Number", "Filing Number"),
                caseTitle = title,
                caseType = caseType.ifEmpty { "Civil / Criminal Matter" },
                courtName = courtAndJudge.ifEmpty { "District / High Court" },
                judgeName = courtAndJudge,
                filingDate = filingDate,
                firstHearingDate = firstHearing,
                nextHearingDate = nextHearing,
                status = status,
                stage = stage,
                acts = acts,
                petitionerAdvocate = petitioner,
                respondentAdvocate = respondent,
                parties = parties,
                orders = orders,
                source = CourtDataSource.ECOURTS_WEBVIEW,
            )
        }
    }
}

/**
 * Provider 2: Configurable 3rd-Party Paid API Adapter (disabled by default).
 */
class ThirdPartyCourtApiProvider(
    private val isEnabled: () -> Boolean,
    private val baseUrlProvider: () -> String,
    private val apiKeyProvider: () -> String,
) : CourtDataProvider {
    override val providerName: String = "3rd-Party Court API Adapter"
    override val source: CourtDataSource = CourtDataSource.THIRD_PARTY_API

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val mapAdapter = moshi.adapter<Map<String, Any?>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )

    override suspend fun fetchByCnr(cnr: String): CourtFetchResult = withContext(Dispatchers.IO) {
        if (!isEnabled()) {
            return@withContext CourtFetchResult.Disabled(
                "3rd-party court API adapter is disabled by default. Enable it in Settings > 3rd-Party Court API."
            )
        }
        val baseUrl = baseUrlProvider().trimEnd('/')
        if (baseUrl.isEmpty()) {
            return@withContext CourtFetchResult.Failure("API Base URL is not configured in Settings.")
        }
        val normalized = CnrValidator.normalize(cnr)
        return@withContext try {
            val reqBuilder = Request.Builder().url("$baseUrl/cases/$normalized").get()
            val key = apiKeyProvider()
            if (key.isNotEmpty()) {
                reqBuilder.header("Authorization", "Bearer $key")
            }
            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext CourtFetchResult.Failure("API returned HTTP ${resp.code}")
                }
                val body = resp.body?.string().orEmpty()
                val map = mapAdapter.fromJson(body) ?: emptyMap()
                fun str(keyName: String, fallback: String = ""): String =
                    (map[keyName] as? String)?.trim().orEmpty().ifEmpty { fallback }

                val status = if (str("status").equals("DISPOSED", true)) {
                    CaseStatus.DISPOSED
                } else {
                    CaseStatus.PENDING
                }
                CourtFetchResult.Success(
                    CourtCasePayload(
                        cnr = normalized,
                        caseNumber = str("caseNumber"),
                        caseTitle = str("caseTitle", "Case $normalized"),
                        caseType = str("caseType"),
                        courtName = str("courtName"),
                        courtNumber = str("courtNumber"),
                        judgeName = str("judgeName"),
                        filingDate = str("filingDate"),
                        firstHearingDate = str("firstHearingDate"),
                        nextHearingDate = str("nextHearingDate"),
                        status = status,
                        stage = str("stage"),
                        acts = str("acts"),
                        petitionerAdvocate = str("petitionerAdvocate"),
                        respondentAdvocate = str("respondentAdvocate"),
                        source = CourtDataSource.THIRD_PARTY_API,
                    )
                )
            }
        } catch (e: Exception) {
            CourtFetchResult.Failure("API fetch failed (${e.message ?: "network error"}). You can still save locally.")
        }
    }
}

/**
 * Provider 3: Offline Manual Entry Fallback (always succeeds locally).
 */
class ManualCourtDataProvider : CourtDataProvider {
    override val providerName: String = "Manual Offline Entry"
    override val source: CourtDataSource = CourtDataSource.MANUAL

    override suspend fun fetchByCnr(cnr: String): CourtFetchResult {
        val normalized = CnrValidator.normalize(cnr)
        return CourtFetchResult.Success(
            CourtCasePayload(
                cnr = normalized,
                source = CourtDataSource.MANUAL,
            )
        )
    }
}
