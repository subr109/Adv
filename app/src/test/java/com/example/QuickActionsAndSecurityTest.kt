package com.example

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.data.preferences.AppSettingsState
import com.example.documents.DraftPdfExporter
import com.example.ui.ChamberDashboardData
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
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuickActionsAndSecurityTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `HomeDashboardScreen quick actions shows Case Search instead of Add Note and Scan PDF`() {
        var searchClicked = false
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    HomeDashboardScreen(
                        state = ChamberDashboardData(),
                        onOpenCase = {},
                        onOpenAddCase = {},
                        onOpenQuickNote = {},
                        onOpenScanDoc = {},
                        onOpenAddAppointment = {},
                        onOpenDiary = {},
                        onToggleTask = {},
                        onOpenCaseSearch = { searchClicked = true },
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("quick_add_note").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("quick_scan_doc").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("quick_add_case").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_case_search").assertIsDisplayed().performClick()
        assertTrue(searchClicked)
    }

    @Test
    fun `copyScreenshotProtectionEnabled defaults to true and blocks clipboard copy`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.clearPrimaryClip()

        assertTrue(AppSettingsState().copyScreenshotProtectionEnabled)

        val previous = DraftPdfExporter.copyProtectionEnabled
        try {
            DraftPdfExporter.copyProtectionEnabled = true
            val blocked = DraftPdfExporter.copyToClipboard(context, "Draft", "Confidential Legal Text")
            assertFalse(blocked)
            assertFalse(cb.hasPrimaryClip())

            DraftPdfExporter.copyProtectionEnabled = false
            val allowed = DraftPdfExporter.copyToClipboard(context, "Draft", "Allowed Text")
            assertTrue(allowed)
            assertEquals("Allowed Text", cb.primaryClip?.getItemAt(0)?.text?.toString())
        } finally {
            DraftPdfExporter.copyProtectionEnabled = previous
        }
    }

    @Test
    fun `SettingsScreen displays Screenshot and Copy Protection toggle defaulting on`() {
        var toggledTo: Boolean? = null
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    SettingsScreen(
                        state = ChamberDashboardData(settings = AppSettingsState()),
                        onLanguageChange = {},
                        onDarkModeChange = {},
                        onSetPin = {},
                        onBiometricToggle = {},
                        onCopyScreenshotProtectionToggle = { toggledTo = it },
                        onEscalationChannelChange = {},
                        onUpdateProfile = { _, _, _, _, _, _ -> },
                        onExportBackup = {},
                        onRestoreBackup = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("settings_copy_screenshot_protection_switch"))
        composeRule.onNodeWithTag("settings_copy_screenshot_protection_switch")
            .assertIsDisplayed()
            .assertIsOn()
            .performClick()
        assertEquals(false, toggledTo)
    }
}
