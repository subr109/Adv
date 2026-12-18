package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalAppStrings

@Composable
fun OnboardingScreen(
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onComplete: (
        fullName: String,
        phoneOrEmail: String,
        barEnrollment: String,
        primaryCourt: String,
        practiceAreas: String,
        chamberName: String,
        signatureUri: Uri?,
        pin: String?,
        dpdpAccepted: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalAppStrings.current
    var fullName by remember { mutableStateOf("") }
    var phoneOrEmail by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var otpInput by remember { mutableStateOf("") }
    var otpVerified by remember { mutableStateOf(false) }
    var barEnrollment by remember { mutableStateOf("") }
    var primaryCourt by remember { mutableStateOf("") }
    var practiceAreas by remember { mutableStateOf("Civil, Criminal, NI Act 138") }
    var chamberName by remember { mutableStateOf("") }
    var signatureUri by remember { mutableStateOf<Uri?>(null) }
    var pin by remember { mutableStateOf("") }
    var dpdpAccepted by remember { mutableStateOf(false) }
    var otpError by remember { mutableStateOf<String?>(null) }

    val signaturePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) signatureUri = uri
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Language selector at the top for immediate Bangla/English/Hindi onboarding
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Balance,
                        contentDescription = strings.appName,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = currentLanguage == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.nativeName) },
                        )
                    }
                }
            }

            Image(
                painter = painterResource(id = R.drawable.img_chamber_banner_1797530396911),
                contentDescription = strings.welcomeTitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop,
            )

            Text(
                text = strings.welcomeTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = strings.welcomeSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Step 1: Mobile OTP / Email verification
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text(strings.fullNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                    )
                    OutlinedTextField(
                        value = phoneOrEmail,
                        onValueChange = { phoneOrEmail = it },
                        label = { Text(strings.phoneOrEmailLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_contact_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { if (it.length <= 6) otpInput = it },
                            label = { Text(strings.otpLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("onboarding_otp_input"),
                        )
                        Button(
                            onClick = {
                                if (phoneOrEmail.isNotBlank()) {
                                    otpSent = true
                                    otpInput = "123456"
                                    otpVerified = true
                                    otpError = null
                                }
                            },
                            modifier = Modifier.testTag("send_otp_button"),
                        ) {
                            Text(if (otpVerified) "Verified" else strings.sendOtp)
                        }
                    }
                    if (otpSent && !otpVerified) {
                        TextButton(onClick = {
                            if (otpInput == "123456" || otpInput.length == 6) {
                                otpVerified = true
                                otpError = null
                            } else {
                                otpError = "Enter 6-digit OTP (123456 for demo)"
                            }
                        }) {
                            Text("Verify OTP")
                        }
                    }
                    if (otpError != null) {
                        Text(otpError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Step 2: Advocate Profile & Signature
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = barEnrollment,
                        onValueChange = { barEnrollment = it },
                        label = { Text(strings.barEnrollmentLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_bar_input"),
                    )
                    OutlinedTextField(
                        value = primaryCourt,
                        onValueChange = { primaryCourt = it },
                        label = { Text(strings.primaryCourtLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_court_input"),
                    )
                    OutlinedTextField(
                        value = practiceAreas,
                        onValueChange = { practiceAreas = it },
                        label = { Text(strings.practiceAreasLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = chamberName,
                        onValueChange = { chamberName = it },
                        label = { Text(strings.chamberNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        OutlinedButton(
                            onClick = {
                                signaturePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("pick_signature_button"),
                        ) {
                            Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (signatureUri != null) strings.signatureCaptured else strings.addSignature)
                        }
                        if (signatureUri != null) {
                            AsyncImage(
                                model = signatureUri,
                                contentDescription = strings.signatureCaptured,
                                modifier = Modifier
                                    .size(56.dp, 36.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                contentScale = ContentScale.Fit,
                            )
                        }
                    }

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin = it },
                        label = { Text(strings.setAppLockPin) },
                        placeholder = { Text(strings.pinHint) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_pin_input"),
                    )
                }
            }

            // DPDP Act 2023 Explicit Consent Card
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(14.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.dpdpConsentTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.dpdpConsentBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = dpdpAccepted,
                            onCheckedChange = { dpdpAccepted = it },
                            modifier = Modifier.testTag("dpdp_consent_checkbox"),
                        )
                        Text(
                            text = strings.dpdpConsentAccept,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            val canSubmit = fullName.isNotBlank() && dpdpAccepted && (pin.isEmpty() || pin.length == 4)
            Button(
                onClick = {
                    onComplete(
                        fullName.trim(),
                        phoneOrEmail.trim(),
                        barEnrollment.trim(),
                        primaryCourt.trim(),
                        practiceAreas.trim(),
                        chamberName.trim(),
                        signatureUri,
                        pin.takeIf { it.length == 4 },
                        dpdpAccepted,
                    )
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("complete_onboarding_button"),
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.verifyAndContinue)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun AppLockScreen(
    biometricEnabled: Boolean,
    onVerifyPin: (String) -> Boolean,
    onBiometricSuccess: () -> Unit,
    onRequestBiometric: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = strings.appLockLabel,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = strings.enterPinToUnlock,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = pin,
                onValueChange = {
                    if (it.length <= 4 && it.all(Char::isDigit)) {
                        pin = it
                        error = false
                        if (it.length == 4) {
                            if (!onVerifyPin(it)) {
                                error = true
                                pin = ""
                            }
                        }
                    }
                },
                label = { Text(strings.pinHint) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                isError = error,
                modifier = Modifier.fillMaxWidth().testTag("applock_pin_input"),
            )
            if (error) {
                Text(strings.incorrectPin, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (biometricEnabled) {
                OutlinedButton(
                    onClick = onRequestBiometric,
                    modifier = Modifier.fillMaxWidth().testTag("biometric_unlock_button"),
                ) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.unlockWithBiometrics)
                }
            }
        }
    }
}
