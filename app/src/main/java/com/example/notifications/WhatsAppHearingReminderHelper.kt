package com.example.notifications

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import com.example.core.util.AppDate
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.HearingEntity
import com.example.domain.IndiaCourtDirectory
import java.util.Locale

enum class WhatsAppAppPreference(val label: String, val packageName: String?) {
    AUTO("Auto (Default)", null),
    WHATSAPP("WhatsApp", "com.whatsapp"),
    WHATSAPP_BUSINESS("WhatsApp Business", "com.whatsapp.w4b"),
}

/**
 * Formats the advocate's customizable hearing notice template (defaulting to the exact
 * court-hearing notice requested by the user) and builds direct `wa.me` intents targeting
 * the advocate's linked WhatsApp / WhatsApp Business app.
 *
 * Note: Standard WhatsApp on Android does not allow silent background message sending by
 * third-party apps without an approved Meta WhatsApp Business Cloud API backend. Scheduling
 * fires a high-priority notification 2 days before the hearing whose tap / action button
 * opens WhatsApp directly with the filled message ready to send in one tap.
 */
object WhatsAppHearingReminderHelper {

    const val DEFAULT_TIME_TEXT = "10.00AM"

    val DEFAULT_TEMPLATE = """
Dear [Client Name],

This is to inform you that the next date of hearing in your case is *[Next Date]* before the Hon’ble Court.

*Case No.:* [Case Number]
*Court:* [Court Name]
*Purpose:* [Next Hearing Purpose]
*Time:* [Time]

Please take note of the date and remain available for any necessary instructions.

Regards,
Adv. [Your Name]
    """.trimIndent()

    fun buildMessage(
        clientName: String,
        nextDateRaw: String,
        caseNumber: String,
        courtName: String,
        purpose: String,
        timeText: String,
        advocateName: String,
        template: String = DEFAULT_TEMPLATE,
    ): String {
        val cleanClient = clientName.trim().ifBlank { "Client" }
        val formattedDate = AppDate.formatIsoToDisplay(nextDateRaw).ifBlank { nextDateRaw.trim().ifBlank { "-" } }
        val cleanCaseNo = caseNumber.trim().ifBlank { "-" }
        val cleanCourt = courtName.trim().ifBlank { "Hon’ble Court" }
        val cleanPurpose = purpose.trim().ifBlank { "Hearing" }
        val cleanTime = timeText.trim().ifBlank { DEFAULT_TIME_TEXT }
        val cleanAdvocate = advocateName.trim()
            .removePrefix("Adv.")
            .removePrefix("Adv ")
            .removePrefix("Advocate ")
            .trim()
            .ifBlank { "Counsel" }

        val activeTemplate = template.ifBlank { DEFAULT_TEMPLATE }

        return activeTemplate
            .replace("[Client Name]", cleanClient, ignoreCase = true)
            .replace("[Next Date]", formattedDate, ignoreCase = true)
            .replace("[Case Number]", cleanCaseNo, ignoreCase = true)
            .replace("[Court Name]", cleanCourt, ignoreCase = true)
            .replace("[Next Hearing Purpose]", cleanPurpose, ignoreCase = true)
            .replace("[Purpose]", cleanPurpose, ignoreCase = true)
            .replace("[Time]", cleanTime, ignoreCase = true)
            .replace("[10.00AM]", cleanTime, ignoreCase = true)
            .replace("[Your Name]", cleanAdvocate, ignoreCase = true)
    }

    fun buildMessageForCase(
        caseEntity: CaseEntity,
        client: ClientEntity?,
        hearing: HearingEntity?,
        advocateName: String,
        defaultTimeText: String = DEFAULT_TIME_TEXT,
        template: String = DEFAULT_TEMPLATE,
    ): String {
        val clientName = client?.fullName
            ?.takeIf { it.isNotBlank() }
            ?: caseEntity.caseTitle.substringBefore(" vs ", caseEntity.caseTitle)
                .substringBefore(" Vs ", caseEntity.caseTitle)
                .substringBefore(" v. ", caseEntity.caseTitle)
                .trim()
                .ifBlank { "Client" }

        val dateRaw = hearing?.hearingDate?.takeIf { it.isNotBlank() } ?: caseEntity.nextHearingDate
        val caseNo = IndiaCourtDirectory.formatCaseReference(
            caseType = caseEntity.caseType,
            caseNumber = caseEntity.caseNumber,
            caseYear = caseEntity.caseYear,
        ).ifBlank { caseEntity.cnr.ifBlank { caseEntity.caseTitle } }

        val court = listOf(
            hearing?.courtName?.ifBlank { caseEntity.courtName } ?: caseEntity.courtName,
            hearing?.courtNumber?.ifBlank { caseEntity.courtNumber } ?: caseEntity.courtNumber,
        ).filter { it.isNotBlank() }.joinToString(", ")

        val purpose = hearing?.purpose?.ifBlank { caseEntity.stage } ?: caseEntity.stage
        val timeLabel = if (hearing != null && hearing.startTimeMinutes > 0 && hearing.startTimeMinutes != 630) {
            formatTimeCompact(hearing.startTimeMinutes)
        } else {
            defaultTimeText.ifBlank { DEFAULT_TIME_TEXT }
        }

        return buildMessage(
            clientName = clientName,
            nextDateRaw = dateRaw,
            caseNumber = caseNo,
            courtName = court,
            purpose = purpose,
            timeText = timeLabel,
            advocateName = advocateName,
            template = template,
        )
    }

    fun resolveClientWhatsAppPhone(caseEntity: CaseEntity, client: ClientEntity?): String {
        val candidate = listOf(
            client?.whatsappNumber.orEmpty(),
            client?.phone.orEmpty(),
            caseEntity.primaryMobile,
            caseEntity.secondaryMobile,
        ).firstOrNull { it.filter { ch -> ch.isDigit() }.length >= 10 }
            ?: client?.whatsappNumber?.ifBlank { client.phone }.orEmpty().ifBlank { caseEntity.primaryMobile }
        return candidate
    }

    /**
     * Normalizes Indian & international phone numbers for `wa.me/<digits>`.
     * 10-digit numbers automatically receive India's `91` country code.
     */
    fun normalizeWhatsAppPhone(raw: String): String {
        var digits = raw.filter { it.isDigit() }
        if (digits.startsWith("00")) digits = digits.drop(2)
        if (digits.length == 11 && digits.startsWith("0")) digits = digits.drop(1)
        if (digits.length == 10) digits = "91$digits"
        return digits
    }

    fun buildWhatsAppUri(phone: String, message: String): Uri {
        val digits = normalizeWhatsAppPhone(phone)
        val encoded = Uri.encode(message)
        val url = if (digits.isNotEmpty()) {
            "https://wa.me/$digits?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
        return url.toUri()
    }

    fun buildWhatsAppIntent(
        context: Context,
        phone: String,
        message: String,
        appPreference: WhatsAppAppPreference = WhatsAppAppPreference.AUTO,
    ): Intent {
        val uri = buildWhatsAppUri(phone, message)
        val baseIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val preferredPkg = appPreference.packageName
        if (preferredPkg != null && isPackageInstalled(context, preferredPkg)) {
            baseIntent.setPackage(preferredPkg)
            return baseIntent
        }
        // In AUTO mode, prefer installed WhatsApp or WhatsApp Business directly so browser isn't popped unnecessarily.
        if (preferredPkg == null) {
            when {
                isPackageInstalled(context, "com.whatsapp") -> baseIntent.setPackage("com.whatsapp")
                isPackageInstalled(context, "com.whatsapp.w4b") -> baseIntent.setPackage("com.whatsapp.w4b")
            }
        }
        return baseIntent
    }

    fun openWhatsApp(
        context: Context,
        phone: String,
        message: String,
        appPreference: WhatsAppAppPreference = WhatsAppAppPreference.AUTO,
    ): Boolean {
        val preferredIntent = buildWhatsAppIntent(context, phone, message, appPreference)
        val launchedPreferred = runCatching { context.startActivity(preferredIntent); true }.getOrDefault(false)
        if (launchedPreferred) return true

        val fallback = Intent(Intent.ACTION_VIEW, buildWhatsAppUri(phone, message)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(fallback); true }.getOrDefault(false)
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean =
        runCatching {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        }.getOrDefault(false)

    fun formatTimeCompact(totalMinutes: Int): String {
        val clamped = totalMinutes.coerceIn(0, 23 * 60 + 59)
        val hour24 = clamped / 60
        val min = clamped % 60
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d.%02d%s", hour12, min, amPm)
    }

    /**
     * Returns days until [hearingDateIso] from [todayIso]: 0 = today, 1 = tomorrow, 2 = day after tomorrow.
     * Returns null if unparseable.
     */
    fun daysUntilHearing(hearingDateIso: String, todayIso: String = AppDate.today().toIsoString()): Int? {
        val hDate = AppDate.parseFlexible(hearingDateIso) ?: return null
        val tDate = AppDate.parseFlexible(todayIso) ?: return null
        val diffMillis = hDate.toCalendar().timeInMillis - tDate.toCalendar().timeInMillis
        return kotlin.math.round(diffMillis / 86_400_000.0).toInt()
    }
}
