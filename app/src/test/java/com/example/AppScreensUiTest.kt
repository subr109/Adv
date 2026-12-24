package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.core.i18n.stringsFor
import com.example.data.preferences.AppSettingsState
import com.example.ui.ChamberDashboardData
import com.example.ui.components.WhatsNewDialog
import com.example.ui.screens.AddCaseScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AdvocateDeskTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppScreensUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `update re-login screen shows updated banner and OTP login fields`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    OnboardingScreen(
                        currentLanguage = AppLanguage.ENGLISH,
                        onLanguageChange = {},
                        isUpdateReLogin = true,
                        savedContact = "sroy22000@gmail.com",
                        savedAccountName = "Subrata Roy",
                    )
                }
            }
        }
        composeRule.onNodeWithTag("update_relogin_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Welcome Back").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("otp_contact_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("send_otp_btn").performScrollTo().assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("onboarding_google_drive_restore_btn").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun `login screen displays OTP banner and error banner clearly`() {
        val msg = "Incorrect OTP (4 attempts left)."
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    OnboardingScreen(
                        currentLanguage = AppLanguage.ENGLISH,
                        onLanguageChange = {},
                        otpState = com.example.ui.OtpChallengeState(
                            step = com.example.ui.OtpStep.ENTER_OTP,
                            identifier = "9876543210",
                            issuedOtpHint = "482910",
                            errorMessage = msg,
                        ),
                    )
                }
            }
        }
        composeRule.onNodeWithTag("otp_code_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_otp_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("verify_otp_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("login_status_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(msg).assertIsDisplayed()
    }

    @Test
    fun `settings screen shows Sync Now, Log Out, Whats New and no Restore or Clear All`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    SettingsScreen(
                        state = ChamberDashboardData(
                            settings = AppSettingsState(
                                onboardingCompleted = true,
                                driveSyncEnabled = true,
                                googleAccountEmail = "sroy22000@gmail.com",
                            )
                        ),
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
        }
        assertTrue(composeRule.onAllNodesWithTag("reset_all_data_btn").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("drive_restore_btn").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("drive_sync_now_btn"))
        composeRule.onNodeWithTag("drive_sync_now_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("logout_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("whats_new_btn"))
        composeRule.onNodeWithTag("whats_new_btn").assertIsDisplayed()
    }

    @Test
    fun `whats new dialog displays highlights and closes cleanly`() {
        var dismissed = false
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                WhatsNewDialog(onDismiss = { dismissed = true })
            }
        }
        composeRule.onNodeWithTag("whats_new_close_btn").assertIsDisplayed().performClick()
        assertTrue(dismissed)
    }

    @Test
    fun `add case screen removes CNR and supports petitioner and state modes`() {
        composeRule.setContent {
            AdvocateDeskTheme(darkTheme = false, language = AppLanguage.ENGLISH) {
                CompositionLocalProvider(LocalAppStrings provides stringsFor(AppLanguage.ENGLISH)) {
                    AddCaseScreen(
                        clients = emptyList(),
                        onBack = {},
                        onSaveCase = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                    )
                }
            }
        }
        assertTrue(composeRule.onAllNodesWithTag("cnr_input_field").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("petitioner_input_0").performScrollTo().performTextInput("Petitioner One")
        composeRule.onNodeWithTag("add_petitioner_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("petitioner_input_1").performScrollTo().performTextInput("Petitioner Two")

        composeRule.onNodeWithTag("case_mode_state").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("state_party_input").performScrollTo().assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("add_petitioner_btn").fetchSemanticsNodes().isEmpty())

        composeRule.onNodeWithTag("case_mode_petitioner").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("add_petitioner_btn").performScrollTo().assertIsDisplayed()
    }
}
