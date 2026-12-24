package com.example.core.util

import com.example.BuildConfig

data class AppReleaseNote(
    val versionCode: Int,
    val versionName: String,
    val highlights: List<String>,
)

object AppUpdateInfo {
    val currentVersionCode: Int get() = BuildConfig.VERSION_CODE
    val currentVersionName: String get() = BuildConfig.VERSION_NAME

    val currentReleaseNotes: List<String> = listOf(
        "Simple 6-digit OTP login using your mobile number or email — no Google Play Services sign-in blocker.",
        "Optional Google Drive cloud backup remains available in Settings, along with local JSON export/restore.",
        "After every app update, AdvocateDesk asks you to log in again while keeping all uploaded case details and notes completely intact.",
        "Date-wise tasks automatically delete after their scheduled date passes.",
        "Scanning or uploading a PDF from Home lets you choose which case receives it.",
        "Each case always counts as 1 case no matter how many hearing dates you add.",
    )
}
