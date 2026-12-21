package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.net.toUri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Returns a lambda that places an immediate phone call (`ACTION_CALL`) to the given number.
 * Requests `CALL_PHONE` runtime permission if not yet granted, and gracefully falls back
 * to `ACTION_DIAL` if permission is denied or telephony is unavailable.
 */
@Composable
fun rememberDirectCaller(): (String) -> Unit {
    val context = LocalContext.current
    var pendingNumber by remember { mutableStateOf<String?>(null) }

    val callPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val number = pendingNumber
        pendingNumber = null
        if (!number.isNullOrBlank()) {
            if (granted) {
                placeDirectCall(context, number)
            } else {
                openDialer(context, number)
            }
        }
    }

    return remember(context, callPermissionLauncher) {
        { rawNumber: String ->
            val sanitized = rawNumber.trim().filter { it.isDigit() || it == '+' }
            if (sanitized.isNotEmpty()) {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CALL_PHONE,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPermission) {
                    placeDirectCall(context, sanitized)
                } else {
                    pendingNumber = sanitized
                    callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                }
            }
        }
    }
}

private fun placeDirectCall(context: Context, phoneNumber: String) {
    val callIntent = Intent(Intent.ACTION_CALL, "tel:$phoneNumber".toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(callIntent)
    }.onFailure {
        openDialer(context, phoneNumber)
    }
}

private fun openDialer(context: Context, phoneNumber: String) {
    val dialIntent = Intent(Intent.ACTION_DIAL, "tel:$phoneNumber".toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(dialIntent) }
}
