package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import com.example.data.local.entity.NotificationChannelType
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "advocate_desk_prefs")

data class AppSettingsState(
    val activeChamberId: String = "",
    val activeUserId: String = "",
    val onboardingCompleted: Boolean = false,
    val dpdpConsentAccepted: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val darkMode: Boolean = false,
    val pinHash: String = "",
    val biometricEnabled: Boolean = false,
    val defaultEscalationChannel: NotificationChannelType = NotificationChannelType.PUSH,
    val thirdPartyApiEnabled: Boolean = false,
    val thirdPartyApiBaseUrl: String = "",
    val thirdPartyApiKey: String = "",
    val googleAccountEmail: String = "",
    val googleAccountName: String = "",
    val driveSyncEnabled: Boolean = false,
    val driveSyncFileId: String = "",
    val lastDriveSyncMillis: Long = 0L,
    val lastLoggedInVersionCode: Int = 0,
    val pendingWhatsNewVersionCode: Int = 0,
    val isLoggedOut: Boolean = false,
    val loginIdentifier: String = "",
    val loginDisplayName: String = "",
    val waAutoReminderEnabled: Boolean = true,
    val waAppPreference: WhatsAppAppPreference = WhatsAppAppPreference.AUTO,
    val waDefaultHearingTime: String = WhatsAppHearingReminderHelper.DEFAULT_TIME_TEXT,
    val waReminderTemplate: String = WhatsAppHearingReminderHelper.DEFAULT_TEMPLATE,
    val bookmarkedNewsIds: Set<String> = emptySet(),
    val copyScreenshotProtectionEnabled: Boolean = true,
) {
    val isAppLockEnabled: Boolean get() = pinHash.isNotEmpty()
    val isGoogleDriveConnected: Boolean get() = driveSyncEnabled && googleAccountEmail.isNotBlank()
    val displayLoginContact: String get() = loginIdentifier.ifBlank { googleAccountEmail }

    fun requiresLogin(currentVersionCode: Int): Boolean =
        !onboardingCompleted || isLoggedOut || lastLoggedInVersionCode != currentVersionCode

    fun isUpdateReLogin(currentVersionCode: Int): Boolean =
        onboardingCompleted && !isLoggedOut && lastLoggedInVersionCode != currentVersionCode
}

class ChamberPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_CHAMBER_ID = stringPreferencesKey("active_chamber_id")
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DPDP_CONSENT = booleanPreferencesKey("dpdp_consent")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val ESCALATION_CHANNEL = stringPreferencesKey("escalation_channel")
        val THIRD_PARTY_API_ENABLED = booleanPreferencesKey("third_party_api_enabled")
        val THIRD_PARTY_API_BASE_URL = stringPreferencesKey("third_party_api_base_url")
        val THIRD_PARTY_API_KEY = stringPreferencesKey("third_party_api_key")
        val GOOGLE_ACCOUNT_EMAIL = stringPreferencesKey("google_account_email")
        val GOOGLE_ACCOUNT_NAME = stringPreferencesKey("google_account_name")
        val DRIVE_SYNC_ENABLED = booleanPreferencesKey("drive_sync_enabled")
        val DRIVE_SYNC_FILE_ID = stringPreferencesKey("drive_sync_file_id")
        val LAST_DRIVE_SYNC_MILLIS = longPreferencesKey("last_drive_sync_millis")
        val LAST_LOGGED_IN_VERSION_CODE = intPreferencesKey("last_logged_in_version_code")
        val PENDING_WHATS_NEW_VERSION_CODE = intPreferencesKey("pending_whats_new_version_code")
        val IS_LOGGED_OUT = booleanPreferencesKey("is_logged_out")
        val LOGIN_IDENTIFIER = stringPreferencesKey("login_identifier")
        val LOGIN_DISPLAY_NAME = stringPreferencesKey("login_display_name")
        val WA_AUTO_REMINDER_ENABLED = booleanPreferencesKey("wa_auto_reminder_enabled")
        val WA_APP_PREFERENCE = stringPreferencesKey("wa_app_preference")
        val WA_DEFAULT_HEARING_TIME = stringPreferencesKey("wa_default_hearing_time")
        val WA_REMINDER_TEMPLATE = stringPreferencesKey("wa_reminder_template")
        val NEWS_BOOKMARKS = stringSetPreferencesKey("news_bookmarks")
        val COPY_SCREENSHOT_PROTECTION = booleanPreferencesKey("copy_screenshot_protection")
    }

    val settingsFlow: Flow<AppSettingsState> = context.dataStore.data.map { prefs ->
        AppSettingsState(
            activeChamberId = prefs[Keys.ACTIVE_CHAMBER_ID] ?: "",
            activeUserId = prefs[Keys.ACTIVE_USER_ID] ?: "",
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            dpdpConsentAccepted = prefs[Keys.DPDP_CONSENT] ?: false,
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            defaultEscalationChannel = prefs[Keys.ESCALATION_CHANNEL]?.let {
                runCatching { NotificationChannelType.valueOf(it) }.getOrNull()
            } ?: NotificationChannelType.PUSH,
            thirdPartyApiEnabled = prefs[Keys.THIRD_PARTY_API_ENABLED] ?: false,
            thirdPartyApiBaseUrl = prefs[Keys.THIRD_PARTY_API_BASE_URL] ?: "",
            thirdPartyApiKey = prefs[Keys.THIRD_PARTY_API_KEY] ?: "",
            googleAccountEmail = prefs[Keys.GOOGLE_ACCOUNT_EMAIL] ?: "",
            googleAccountName = prefs[Keys.GOOGLE_ACCOUNT_NAME] ?: "",
            driveSyncEnabled = prefs[Keys.DRIVE_SYNC_ENABLED] ?: false,
            driveSyncFileId = prefs[Keys.DRIVE_SYNC_FILE_ID] ?: "",
            lastDriveSyncMillis = prefs[Keys.LAST_DRIVE_SYNC_MILLIS] ?: 0L,
            lastLoggedInVersionCode = prefs[Keys.LAST_LOGGED_IN_VERSION_CODE] ?: 0,
            pendingWhatsNewVersionCode = prefs[Keys.PENDING_WHATS_NEW_VERSION_CODE] ?: 0,
            isLoggedOut = prefs[Keys.IS_LOGGED_OUT] ?: false,
            loginIdentifier = prefs[Keys.LOGIN_IDENTIFIER] ?: "",
            loginDisplayName = prefs[Keys.LOGIN_DISPLAY_NAME] ?: "",
            waAutoReminderEnabled = prefs[Keys.WA_AUTO_REMINDER_ENABLED] ?: true,
            waAppPreference = prefs[Keys.WA_APP_PREFERENCE]?.let {
                runCatching { WhatsAppAppPreference.valueOf(it) }.getOrNull()
            } ?: WhatsAppAppPreference.AUTO,
            waDefaultHearingTime = prefs[Keys.WA_DEFAULT_HEARING_TIME]?.ifBlank {
                WhatsAppHearingReminderHelper.DEFAULT_TIME_TEXT
            } ?: WhatsAppHearingReminderHelper.DEFAULT_TIME_TEXT,
            waReminderTemplate = prefs[Keys.WA_REMINDER_TEMPLATE]?.ifBlank {
                WhatsAppHearingReminderHelper.DEFAULT_TEMPLATE
            } ?: WhatsAppHearingReminderHelper.DEFAULT_TEMPLATE,
            bookmarkedNewsIds = prefs[Keys.NEWS_BOOKMARKS] ?: emptySet(),
            copyScreenshotProtectionEnabled = prefs[Keys.COPY_SCREENSHOT_PROTECTION] ?: true,
        )
    }

    suspend fun completeOnboarding(
        chamberId: String,
        userId: String,
        dpdpAccepted: Boolean,
        pin: String?,
        currentVersionCode: Int = 0,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CHAMBER_ID] = chamberId
            prefs[Keys.ACTIVE_USER_ID] = userId
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.DPDP_CONSENT] = dpdpAccepted
            prefs[Keys.IS_LOGGED_OUT] = false
            if (currentVersionCode > 0) {
                prefs[Keys.LAST_LOGGED_IN_VERSION_CODE] = currentVersionCode
            }
            if (!pin.isNullOrBlank() && pin.length == 4) {
                prefs[Keys.PIN_HASH] = hashPin(pin)
            }
        }
    }

    suspend fun restoreCloudSession(
        chamberId: String,
        userId: String,
        accountEmail: String,
        accountName: String,
        driveFileId: String,
        syncedAtMillis: Long,
        currentVersionCode: Int,
        showWhatsNew: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CHAMBER_ID] = chamberId
            prefs[Keys.ACTIVE_USER_ID] = userId
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.DPDP_CONSENT] = true
            prefs[Keys.GOOGLE_ACCOUNT_EMAIL] = accountEmail.trim()
            prefs[Keys.GOOGLE_ACCOUNT_NAME] = accountName.trim()
            prefs[Keys.DRIVE_SYNC_ENABLED] = true
            if (driveFileId.isNotBlank()) prefs[Keys.DRIVE_SYNC_FILE_ID] = driveFileId.trim()
            prefs[Keys.LAST_DRIVE_SYNC_MILLIS] = syncedAtMillis
            prefs[Keys.LAST_LOGGED_IN_VERSION_CODE] = currentVersionCode
            prefs[Keys.IS_LOGGED_OUT] = false
            prefs[Keys.PENDING_WHATS_NEW_VERSION_CODE] = if (showWhatsNew) currentVersionCode else 0
        }
    }

    suspend fun completeOtpSession(
        chamberId: String,
        userId: String,
        identifier: String,
        displayName: String,
        currentVersionCode: Int,
        showWhatsNew: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CHAMBER_ID] = chamberId
            prefs[Keys.ACTIVE_USER_ID] = userId
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.DPDP_CONSENT] = true
            prefs[Keys.LOGIN_IDENTIFIER] = identifier.trim()
            prefs[Keys.LOGIN_DISPLAY_NAME] = displayName.trim()
            prefs[Keys.LAST_LOGGED_IN_VERSION_CODE] = currentVersionCode
            prefs[Keys.IS_LOGGED_OUT] = false
            prefs[Keys.PENDING_WHATS_NEW_VERSION_CODE] = if (showWhatsNew) currentVersionCode else 0
        }
    }

    suspend fun dismissWhatsNew() {
        context.dataStore.edit { prefs ->
            prefs[Keys.PENDING_WHATS_NEW_VERSION_CODE] = 0
        }
    }

    suspend fun logoutKeepingData() {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_OUT] = true
        }
    }

    suspend fun setGoogleDriveSession(
        accountEmail: String,
        accountName: String,
        driveFileId: String,
        syncedAtMillis: Long,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GOOGLE_ACCOUNT_EMAIL] = accountEmail.trim()
            prefs[Keys.GOOGLE_ACCOUNT_NAME] = accountName.trim()
            prefs[Keys.DRIVE_SYNC_ENABLED] = true
            if (driveFileId.isNotBlank()) prefs[Keys.DRIVE_SYNC_FILE_ID] = driveFileId.trim()
            if (syncedAtMillis > 0L) prefs[Keys.LAST_DRIVE_SYNC_MILLIS] = syncedAtMillis
        }
    }

    suspend fun updateDriveSyncStatus(driveFileId: String, syncedAtMillis: Long) {
        context.dataStore.edit { prefs ->
            if (driveFileId.isNotBlank()) prefs[Keys.DRIVE_SYNC_FILE_ID] = driveFileId.trim()
            prefs[Keys.LAST_DRIVE_SYNC_MILLIS] = syncedAtMillis
        }
    }

    suspend fun clearGoogleDriveSession() {
        context.dataStore.edit { prefs ->
            prefs[Keys.DRIVE_SYNC_ENABLED] = false
            prefs[Keys.GOOGLE_ACCOUNT_EMAIL] = ""
            prefs[Keys.GOOGLE_ACCOUNT_NAME] = ""
            prefs[Keys.DRIVE_SYNC_FILE_ID] = ""
            prefs[Keys.LAST_DRIVE_SYNC_MILLIS] = 0L
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAppLockPin(pin: String?) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PIN_HASH] = if (pin.isNullOrBlank()) "" else hashPin(pin)
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }

    suspend fun setEscalationChannel(channel: NotificationChannelType) {
        context.dataStore.edit { it[Keys.ESCALATION_CHANNEL] = channel.name }
    }

    suspend fun setWaAutoReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WA_AUTO_REMINDER_ENABLED] = enabled }
    }

    suspend fun setWaAppPreference(preference: WhatsAppAppPreference) {
        context.dataStore.edit { it[Keys.WA_APP_PREFERENCE] = preference.name }
    }

    suspend fun setWaDefaultHearingTime(timeText: String) {
        context.dataStore.edit {
            it[Keys.WA_DEFAULT_HEARING_TIME] = timeText.trim().ifBlank { WhatsAppHearingReminderHelper.DEFAULT_TIME_TEXT }
        }
    }

    suspend fun setWaReminderTemplate(template: String) {
        context.dataStore.edit {
            it[Keys.WA_REMINDER_TEMPLATE] = template.trim().ifBlank { WhatsAppHearingReminderHelper.DEFAULT_TEMPLATE }
        }
    }

    suspend fun toggleNewsBookmark(articleId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.NEWS_BOOKMARKS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(articleId)) {
                current.remove(articleId)
            }
            prefs[Keys.NEWS_BOOKMARKS] = current
        }
    }

    suspend fun setCopyScreenshotProtectionEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COPY_SCREENSHOT_PROTECTION] = enabled
        }
    }

    suspend fun setThirdPartyApiConfig(enabled: Boolean, baseUrl: String, apiKey: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THIRD_PARTY_API_ENABLED] = enabled
            prefs[Keys.THIRD_PARTY_API_BASE_URL] = baseUrl.trim()
            prefs[Keys.THIRD_PARTY_API_KEY] = apiKey.trim()
        }
    }

    suspend fun clearDemoSessionIfPresent() {
        context.dataStore.edit { prefs ->
            if (prefs[Keys.ACTIVE_CHAMBER_ID] == "chamber_demo_kolkata") {
                prefs.clear()
            }
        }
    }

    suspend fun clearAllPreferences() {
        context.dataStore.edit { it.clear() }
    }

    fun verifyPin(enteredPin: String, storedHash: String): Boolean {
        if (storedHash.isEmpty()) return true
        return hashPin(enteredPin) == storedHash
    }

    companion object {
        fun hashPin(pin: String): String {
            val salted = "AdvocateDesk::$pin::v1"
            val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray())
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
