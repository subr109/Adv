package com.example.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings
import com.example.data.local.entity.AuditLogEntity
import com.example.data.local.entity.NotificationChannelType
import com.example.core.util.AppUpdateInfo
import com.example.notifications.WhatsAppAppPreference
import com.example.notifications.WhatsAppHearingReminderHelper
import com.example.ui.ChamberDashboardData
import com.example.ui.DriveSyncUiState
import com.example.ui.components.WhatsNewDialog
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    state: ChamberDashboardData,
    driveSyncState: DriveSyncUiState = DriveSyncUiState(),
    onLanguageChange: (AppLanguage) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onSetPin: (String?) -> Unit,
    onBiometricToggle: (Boolean) -> Unit,
    onCopyScreenshotProtectionToggle: (Boolean) -> Unit = {},
    onEscalationChannelChange: (NotificationChannelType) -> Unit,
    onWaAutoReminderToggle: (Boolean) -> Unit = {},
    onWaAppPreferenceChange: (WhatsAppAppPreference) -> Unit = {},
    onWaDefaultTimeSave: (String) -> Unit = {},
    onWaTemplateSave: (String) -> Unit = {},
    onWaTemplateReset: () -> Unit = {},
    onUpdateProfile: (String, String, String, String, String, Uri?) -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: (Uri) -> Unit,
    onLoginGoogleDrive: () -> Unit = {},
    onSyncGoogleDriveNow: () -> Unit = {},
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val settings = state.settings

    var showPinDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showAuditDialog by remember { mutableStateOf(false) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showWhatsNewDialog by remember { mutableStateOf(false) }
    var notificationStatusNote by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationStatusNote = if (granted) "Notification permission granted" else "Notifications denied — reminders will still log in-app"
    }

    val restoreFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onRestoreBackup(uri)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("settings_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Profile Summary Card
        item {
            Card(
                onClick = { showProfileDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.profileLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(state.currentUser?.fullName ?: "Advocate", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${state.chamber?.name.orEmpty()} • ${settings.displayLoginContact.ifBlank { state.currentUser?.barEnrollmentNo.orEmpty() }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    state.currentUser?.signaturePath?.let { path ->
                        val f = File(path)
                        if (f.exists()) {
                            AsyncImage(
                                model = f,
                                contentDescription = strings.signatureCaptured,
                                modifier = Modifier.size(64.dp, 36.dp).clip(RoundedCornerShape(6.dp)),
                                contentScale = ContentScale.Fit,
                            )
                        }
                    }
                }
            }
        }

        // Language Card (Bangla, English, Hindi)
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { onLanguageChange(lang) },
                                label = { Text(lang.nativeName) },
                                modifier = Modifier.testTag("lang_${lang.code}"),
                            )
                        }
                    }
                }
            }
        }

        // Appearance & Security Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(strings.darkModeLabel, style = MaterialTheme.typography.bodyLarge)
                        Switch(
                            checked = settings.darkMode,
                            onCheckedChange = onDarkModeChange,
                            modifier = Modifier.testTag("dark_mode_switch"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(strings.appLockLabel, style = MaterialTheme.typography.bodyLarge)
                        }
                        TextButton(onClick = { showPinDialog = true }) {
                            Text(if (settings.isAppLockEnabled) "Change / Off" else "Set PIN")
                        }
                    }
                    if (settings.isAppLockEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(strings.unlockWithBiometrics, style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = settings.biometricEnabled, onCheckedChange = onBiometricToggle)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Screenshot & Copy Protection",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    text = "Blocks screenshots, screen recording, Recents preview, and clipboard copy",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = settings.copyScreenshotProtectionEnabled,
                            onCheckedChange = onCopyScreenshotProtectionToggle,
                            modifier = Modifier.testTag("settings_copy_screenshot_protection_switch"),
                        )
                    }
                }
            }
        }

        // Notifications & Escalation Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.notificationEscalationLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NotificationChannelType.entries.forEach { ch ->
                            FilterChip(
                                selected = settings.defaultEscalationChannel == ch,
                                onClick = { onEscalationChannelChange(ch) },
                                label = { Text(ch.name) },
                            )
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        OutlinedButton(onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                            Text("Grant Notification Permission")
                        }
                    }
                    notificationStatusNote?.let { note ->
                        Text(note, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // Auto 2-Day WhatsApp Hearing Notice Card
        item {
            var draftTime by remember(settings.waDefaultHearingTime) { mutableStateOf(settings.waDefaultHearingTime) }
            var draftTemplate by remember(settings.waReminderTemplate) { mutableStateOf(settings.waReminderTemplate) }
            var templateSavedHint by remember { mutableStateOf(false) }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().testTag("wa_auto_reminder_card"),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto 2-Day WhatsApp Alert",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Auto-fills your notice 2 days before hearing at 09:00 AM",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.waAutoReminderEnabled,
                            onCheckedChange = onWaAutoReminderToggle,
                            modifier = Modifier.testTag("wa_auto_enabled_switch"),
                        )
                    }

                    Text("Linked WhatsApp App", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WhatsAppAppPreference.entries.forEach { pref ->
                            val shortLabel = when (pref) {
                                WhatsAppAppPreference.AUTO -> "Auto"
                                WhatsAppAppPreference.WHATSAPP -> "WhatsApp"
                                WhatsAppAppPreference.WHATSAPP_BUSINESS -> "WA Business"
                            }
                            FilterChip(
                                selected = settings.waAppPreference == pref,
                                onClick = { onWaAppPreferenceChange(pref) },
                                label = { Text(shortLabel, maxLines = 1) },
                                modifier = Modifier.testTag("wa_pref_${pref.name.lowercase()}"),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draftTime,
                        onValueChange = { draftTime = it; templateSavedHint = false },
                        label = { Text("Default Hearing Time") },
                        placeholder = { Text("10.00AM") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("wa_default_time_input"),
                    )

                    OutlinedTextField(
                        value = draftTemplate,
                        onValueChange = { draftTemplate = it; templateSavedHint = false },
                        label = { Text("WhatsApp Message Template") },
                        supportingText = {
                            Text("Placeholders: [Client Name], [Next Date], [Case Number], [Court Name], [Next Hearing Purpose], [Time], [Your Name]")
                        },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier.fillMaxWidth().testTag("wa_template_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = {
                                onWaDefaultTimeSave(draftTime)
                                onWaTemplateSave(draftTemplate)
                                templateSavedHint = true
                            },
                            modifier = Modifier.weight(1f).testTag("wa_template_save_btn"),
                        ) {
                            Text("Save Template")
                        }
                        OutlinedButton(
                            onClick = {
                                draftTime = WhatsAppHearingReminderHelper.DEFAULT_TIME_TEXT
                                draftTemplate = WhatsAppHearingReminderHelper.DEFAULT_TEMPLATE
                                onWaTemplateReset()
                                templateSavedHint = true
                            },
                            modifier = Modifier.weight(1f).testTag("wa_template_reset_btn"),
                        ) {
                            Text("Reset")
                        }
                    }

                    if (templateSavedHint) {
                        Text(
                            text = "Template saved for upcoming 2-day reminders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Text(
                        text = "Note: For Android & WhatsApp security, reminders alert you 2 days before at 09:00 AM and open your linked WhatsApp chat pre-filled — tap Send once to deliver (no silent background sending without Meta Business Cloud API).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Google Drive Cloud Server Sync Card
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (settings.isGoogleDriveConnected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = if (settings.isGoogleDriveConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Google Drive Cloud Server",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (settings.isGoogleDriveConnected) {
                        Text(
                            text = "Connected: ${settings.googleAccountEmail}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                        )
                        val syncTimeText = remember(settings.lastDriveSyncMillis) {
                            if (settings.lastDriveSyncMillis > 0L) {
                                val fmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US)
                                "Last synced: ${fmt.format(Date(settings.lastDriveSyncMillis))}"
                            } else {
                                "Ready to sync automatically"
                            }
                        }
                        Text(
                            text = syncTimeText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (driveSyncState.statusMessage.isNotBlank()) {
                            Text(
                                text = driveSyncState.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        driveSyncState.lastError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onSyncGoogleDriveNow,
                                enabled = !driveSyncState.isSyncing,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("drive_sync_now_btn"),
                            ) {
                                if (driveSyncState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                } else {
                                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("Sync Now")
                            }
                            OutlinedButton(
                                onClick = onLogout,
                                enabled = !driveSyncState.isSyncing,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("logout_btn"),
                            ) {
                                Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Log Out")
                            }
                        }
                    } else {
                        Text(
                            text = "Optional: connect your Google account to back up cases, notes, hearings, tasks, and PDFs to Google Drive.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        driveSyncState.lastError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = onLoginGoogleDrive,
                                enabled = !driveSyncState.isSyncing,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("drive_connect_btn"),
                            ) {
                                if (driveSyncState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Connecting...")
                                } else {
                                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Google Drive")
                                }
                            }
                            OutlinedButton(
                                onClick = onLogout,
                                enabled = !driveSyncState.isSyncing,
                                modifier = Modifier.weight(1f).height(48.dp).testTag("logout_btn"),
                            ) {
                                Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Log Out")
                            }
                        }
                    }
                }
            }
        }

        // Local JSON Backup & Restore
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onExportBackup, modifier = Modifier.fillMaxWidth().testTag("export_backup_btn")) {
                        Icon(Icons.Filled.Backup, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.backupExportLabel)
                    }
                    OutlinedButton(
                        onClick = { restoreFileLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.restoreBackupLabel)
                    }
                }
            }
        }

        // Compliance, Audit Log, Privacy Policy & Terms
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(8.dp)) {
                    TextButton(onClick = { showAuditDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.History, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("${strings.auditLogLabel} (${state.auditLogs.size})")
                    }
                    TextButton(onClick = { showPolicyDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Shield, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.privacyPolicyLabel)
                    }
                    TextButton(onClick = { showWhatsNewDialog = true }, modifier = Modifier.fillMaxWidth().testTag("whats_new_btn")) {
                        Icon(Icons.Filled.NewReleases, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("What's New (v${AppUpdateInfo.currentVersionName})")
                    }
                    TextButton(onClick = { showTermsDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Policy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.termsLabel)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showPinDialog) {
        PinSetupDialog(
            hasPin = settings.isAppLockEnabled,
            onDismiss = { showPinDialog = false },
            onSavePin = { pin ->
                onSetPin(pin)
                showPinDialog = false
            },
        )
    }

    if (showProfileDialog) {
        EditProfileDialog(
            state = state,
            onDismiss = { showProfileDialog = false },
            onSave = { name, bar, court, areas, chamberName, sigUri ->
                onUpdateProfile(name, bar, court, areas, chamberName, sigUri)
                showProfileDialog = false
            },
        )
    }

    if (showAuditDialog) {
        AuditLogDialog(logs = state.auditLogs, onDismiss = { showAuditDialog = false })
    }

    if (showWhatsNewDialog) {
        WhatsNewDialog(onDismiss = { showWhatsNewDialog = false })
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            title = { Text(strings.privacyPolicyLabel) },
            text = {
                Text(
                    "AdvocateDesk Privacy & DPDP Act 2023 Policy:\n\n" +
                        "1. Advocate-Client Confidentiality: All case files, client records, notes, and scanned PDFs remain strictly private to your chamber. Data is NEVER shared, sold, or used for advertising or model training.\n" +
                        "2. Local Encryption & Isolation: Every table enforces strict chamber_id isolation with soft delete.\n" +
                        "3. Your Rights (DPDP Act 2023): You may export a full JSON backup or request complete deletion of chamber records at any time."
                )
            },
            confirmButton = { TextButton(onClick = { showPolicyDialog = false }) { Text("Close") } },
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text(strings.termsLabel) },
            text = {
                Text(
                    "Terms of Use & Bar Council of India Compliance:\n\n" +
                        "1. No Advertising or Solicitation: In strict compliance with Rule 36 of the Bar Council of India Rules, AdvocateDesk contains no public advocate directories, client ratings, or lead marketplaces.\n" +
                        "2. eCourts Compliance: Official eCourts CNR lookups open in an interactive WebView where the advocate personally solves the CAPTCHA. No automated scraping or CAPTCHA bypass is included.\n" +
                        "3. Courtroom Audio Caution: Do not record court proceedings or calls without explicit consent and adherence to court rules."
                )
            },
            confirmButton = { TextButton(onClick = { showTermsDialog = false }) { Text("Close") } },
        )
    }
}

@Composable
private fun PinSetupDialog(
    hasPin: Boolean,
    onDismiss: () -> Unit,
    onSavePin: (String?) -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("4-Digit Chamber PIN") },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                label = { Text("Enter 4-digit PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
            )
        },
        confirmButton = {
            Button(onClick = { onSavePin(pin) }, enabled = pin.length == 4) { Text("Save PIN") }
        },
        dismissButton = {
            Row {
                if (hasPin) {
                    TextButton(onClick = { onSavePin(null) }) { Text("Disable Lock") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    )
}

@Composable
private fun EditProfileDialog(
    state: ChamberDashboardData,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Uri?) -> Unit,
) {
    var name by remember { mutableStateOf(state.currentUser?.fullName.orEmpty()) }
    var bar by remember { mutableStateOf(state.currentUser?.barEnrollmentNo.orEmpty()) }
    var court by remember { mutableStateOf(state.currentUser?.primaryCourt.orEmpty()) }
    var areas by remember { mutableStateOf(state.currentUser?.practiceAreas.orEmpty()) }
    var chamber by remember { mutableStateOf(state.chamber?.name.orEmpty()) }
    var sigUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) sigUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Advocate Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true)
                OutlinedTextField(value = bar, onValueChange = { bar = it }, label = { Text("Bar Enrollment No.") }, singleLine = true)
                OutlinedTextField(value = court, onValueChange = { court = it }, label = { Text("Primary Court") }, singleLine = true)
                OutlinedTextField(value = areas, onValueChange = { areas = it }, label = { Text("Practice Areas") }, singleLine = true)
                OutlinedTextField(value = chamber, onValueChange = { chamber = it }, label = { Text("Chamber Name") }, singleLine = true)
                OutlinedButton(onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Filled.Draw, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (sigUri != null) "New signature selected" else "Update Signature Image")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, bar, court, areas, chamber, sigUri) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AuditLogDialog(logs: List<AuditLogEntity>, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chamber Audit Log") },
        text = {
            if (logs.isEmpty()) {
                Text("No audit events recorded yet.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(logs, key = { it.id }) { log ->
                        Column {
                            Text("${log.action} • ${log.entityType}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text("${log.actorName}: ${log.details}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
