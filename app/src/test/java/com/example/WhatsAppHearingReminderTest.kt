package com.example

import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.core.util.AppDate
import com.example.data.local.entity.CaseEntity
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.UserEntity
import com.example.data.preferences.AppSettingsState
import com.example.notifications.ReminderScheduler
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import com.example.ui.ChamberDashboardData
import com.example.ui.screens.CaseDetailScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WhatsAppHearingReminderTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `buildMessage fills all template placeholders and strips duplicate Adv prefix`() {
        val message = WhatsAppHearingReminderHelper.buildMessage(
            clientName = "Rohan Das",
            nextDateRaw = "2026-12-27",
            caseNumber = "CR-104/2026",
            courtName = "Alipore Judges Court",
            purpose = "Evidence",
            timeText = "10.00AM",
            advocateName = "Adv. Subrata Sen",
        )
        assertTrue(message.contains("Dear Rohan Das,"))
        assertTrue(message.contains("*27/12/2026*"))
        assertTrue(message.contains("*Case No.:* CR-104/2026"))
        assertTrue(message.contains("*Court:* Alipore Judges Court"))
        assertTrue(message.contains("*Purpose:* Evidence"))
        assertTrue(message.contains("*Time:* 10.00AM"))
        assertTrue(message.contains("Adv. Subrata Sen"))
        assertFalse(message.contains("Adv. Adv."))
        assertFalse(message.contains("["))
        assertFalse(message.contains("]"))
    }

    @Test
    fun `normalizeWhatsAppPhone and buildWhatsAppUri handle Indian formats`() {
        assertEquals("919876543210", WhatsAppHearingReminderHelper.normalizeWhatsAppPhone("9876543210"))
        assertEquals("919876543210", WhatsAppHearingReminderHelper.normalizeWhatsAppPhone("09876543210"))
        assertEquals("919876543210", WhatsAppHearingReminderHelper.normalizeWhatsAppPhone("+91 98765-43210"))

        val uri = WhatsAppHearingReminderHelper.buildWhatsAppUri("9876543210", "Dear Rohan,\nNext date *27/12/2026*")
        assertEquals("https", uri.scheme)
        assertEquals("wa.me", uri.host)
        assertEquals("/919876543210", uri.path)
        assertTrue(uri.getQueryParameter("text")!!.contains("Dear Rohan,"))
    }

    @Test
    fun `daysUntilHearing computes 0 1 2 accurately`() {
        val today = "2026-12-25"
        assertEquals(0, WhatsAppHearingReminderHelper.daysUntilHearing("2026-12-25", today))
        assertEquals(1, WhatsAppHearingReminderHelper.daysUntilHearing("2026-12-26", today))
        assertEquals(2, WhatsAppHearingReminderHelper.daysUntilHearing("2026-12-27", today))
        assertEquals(5, WhatsAppHearingReminderHelper.daysUntilHearing("2026-12-30", today))
    }

    @Test
    fun `showLocalNotification adds Send on WhatsApp action when message is supplied`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        ReminderScheduler.showLocalNotification(
            context = context,
            title = "Hearing in 2 days: CR-104/2026",
            body = "Tap to send pre-filled WhatsApp hearing notice to client.",
            notificationId = 4242,
            whatsappPhone = "9876543210",
            whatsappMessage = "Dear Rohan, hearing on 27/12/2026.",
            appPreference = WhatsAppAppPreference.AUTO,
        )

        val posted = shadowOf(nm).allNotifications
        assertTrue(posted.isNotEmpty())
        val notification = posted.last()
        assertTrue(notification.actions != null && notification.actions.any { it.title == "Send on WhatsApp" })
    }

    @Test
    fun `SettingsScreen renders auto 2-day WhatsApp reminder controls`() {
        val state = ChamberDashboardData(
            settings = AppSettingsState(waAutoReminderEnabled = true),
        )
        composeRule.setContent {
            AdvocateDeskTheme {
                SettingsScreen(
                    state = state,
                    onLanguageChange = {},
                    onDarkModeChange = {},
                    onSetPin = {},
                    onBiometricToggle = {},
                    onEscalationChannelChange = {},
                    onUpdateProfile = { _, _, _, _, _, _ -> },
                    onExportBackup = {},
                    onRestoreBackup = {},
                )
            }
        }
        composeRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("wa_auto_reminder_card"))
        composeRule.onNodeWithTag("wa_auto_reminder_card").assertExists()
        composeRule.onNodeWithTag("wa_auto_enabled_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("wa_template_save_btn").assertExists()
        composeRule.onNodeWithTag("wa_template_reset_btn").assertExists()
    }

    @Test
    fun `CaseDetailScreen opens editable WhatsApp preview dialog pre-filled with template`() {
        val now = System.currentTimeMillis()
        val caseEntity = CaseEntity(
            id = "case_wa_1",
            chamberId = "ch_1",
            clientId = "cli_1",
            caseNumber = "104",
            caseYear = "2026",
            caseTitle = "Rohan Das vs State",
            caseType = "CR",
            courtName = "Alipore Court",
            nextHearingDate = "2026-12-27",
            stage = "Evidence",
            primaryMobile = "9876543210",
            createdAt = now,
            updatedAt = now,
        )
        val client = ClientEntity(
            id = "cli_1",
            chamberId = "ch_1",
            fullName = "Rohan Das",
            phone = "9876543210",
            whatsappNumber = "9876543210",
            createdAt = now,
            updatedAt = now,
        )

        composeRule.setContent {
            AdvocateDeskTheme {
                CaseDetailScreen(
                    caseEntity = caseEntity,
                    client = client,
                    parties = emptyList(),
                    hearings = emptyList(),
                    orders = emptyList(),
                    notes = emptyList(),
                    documents = emptyList(),
                    defaultEscalationChannel = NotificationChannelType.WHATSAPP,
                    onBack = {},
                    onEditCase = {},
                    onDeleteCase = {},
                    onAddNextHearing = { _, _, _, _, _, _, _ -> },
                    onAddNote = { _, _, _ -> },
                    onDeleteNote = {},
                    onScanImagesToPdf = { _, _, _, _ -> },
                    onUploadDocumentUris = { _, _, _ -> },
                    onOpenDocument = {},
                    onDeleteDocument = {},
                    onScheduleReminders = { _, _, _ -> },
                    advocateName = "Subrata Sen",
                )
            }
        }

        composeRule.onNodeWithTag("case_info_whatsapp_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("wa_preview_message_input")
            .assertIsDisplayed()
            .assertTextContains("Dear Rohan Das,", substring = true)
            .assertTextContains("27/12/2026", substring = true)
            .assertTextContains("Alipore Court", substring = true)
            .assertTextContains("Adv. Subrata Sen", substring = true)
        composeRule.onNodeWithTag("wa_preview_send_btn").assertIsDisplayed()
    }

    @Test
    fun `HomeDashboardScreen shows due-soon WhatsApp alert card for hearing in 2 days`() {
        val now = System.currentTimeMillis()
        val today = "2026-12-25"
        val twoDaysLater = "2026-12-27"
        val caseEntity = CaseEntity(
            id = "case_due_2d",
            chamberId = "ch_1",
            clientId = "cli_1",
            caseNumber = "220",
            caseYear = "2026",
            caseTitle = "Ananya Roy vs Metro Corp",
            caseType = "TS",
            courtName = "City Civil Court",
            nextHearingDate = twoDaysLater,
            stage = "Hearing",
            status = "PENDING",
            primaryMobile = "9830011223",
            createdAt = now,
            updatedAt = now,
        )
        val user = UserEntity(
            id = "usr_1",
            chamberId = "ch_1",
            fullName = "Subrata Sen",
            createdAt = now,
            updatedAt = now,
        )
        val state = ChamberDashboardData(
            settings = AppSettingsState(waAutoReminderEnabled = true),
            currentUser = user,
            cases = listOf(caseEntity),
            todayIso = today,
        )

        composeRule.setContent {
            AdvocateDeskTheme {
                HomeDashboardScreen(
                    state = state,
                    onOpenCase = {},
                    onOpenAddCase = {},
                    onOpenQuickNote = {},
                    onOpenScanDoc = {},
                    onOpenAddAppointment = {},
                    onOpenDiary = {},
                    onToggleTask = {},
                )
            }
        }

        composeRule.onNodeWithTag("home_wa_alerts_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_wa_send_case_due_2d").assertIsDisplayed()
    }
}
