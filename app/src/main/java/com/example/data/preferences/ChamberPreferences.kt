package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import com.example.data.local.entity.NotificationChannelType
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
) {
    val isAppLockEnabled: Boolean get() = pinHash.isNotEmpty()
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
        )
    }

    suspend fun completeOnboarding(chamberId: String, userId: String, dpdpAccepted: Boolean, pin: String?) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CHAMBER_ID] = chamberId
            prefs[Keys.ACTIVE_USER_ID] = userId
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.DPDP_CONSENT] = dpdpAccepted
            if (!pin.isNullOrBlank() && pin.length == 4) {
                prefs[Keys.PIN_HASH] = hashPin(pin)
            }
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
