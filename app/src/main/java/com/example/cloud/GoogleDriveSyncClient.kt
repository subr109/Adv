package com.example.cloud

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class DriveUserInfo(
    val email: String,
    val name: String,
)

data class DriveFileMetadata(
    val id: String,
    val name: String,
    val modifiedTime: String,
)

class DriveUnauthorizedException(message: String = "Google Drive session expired") : Exception(message)

/**
 * HTTPS-only Google Drive REST API v3 client scoped strictly to appDataFolder.
 * Never logs bearer tokens or full sensitive JSON payloads.
 */
object GoogleDriveSyncClient {
    const val SCOPE_DRIVE_APPDATA = "https://www.googleapis.com/auth/drive.appdata"
    const val SYNC_FILE_NAME = "advocatedesk_cloud_sync.json"

    private const val USER_INFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo"
    private const val DRIVE_FILES_URL = "https://www.googleapis.com/drive/v3/files"
    private const val DRIVE_UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"

    private val jsonMediaType = "application/json; charset=UTF-8".toMediaType()
    private val octetMediaType = "application/octet-stream".toMediaType()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    fun fetchUserInfo(accessToken: String): DriveUserInfo? {
        val request = Request.Builder()
            .url(USER_INFO_URL)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()
        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) throw DriveUnauthorizedException()
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val obj = runCatching { JSONObject(body) }.getOrNull() ?: return null
            val email = obj.optString("email").trim()
            val name = obj.optString("name").trim()
            if (email.isBlank() && name.isBlank()) return null
            return DriveUserInfo(email = email, name = name)
        }
    }

    fun findAppDataFile(accessToken: String, fileName: String): DriveFileMetadata? {
        val safeName = sanitizeDriveFileName(fileName).replace("'", "")
        val query = "name='$safeName' and trashed=false"
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val url = "$DRIVE_FILES_URL?spaces=appDataFolder&q=$encodedQuery&fields=files(id,name,modifiedTime)&pageSize=5"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) throw DriveUnauthorizedException()
            if (response.code == 403) {
                throw IllegalStateException("Google Drive API access denied (HTTP 403). Enable Google Drive API in Google Cloud Console.")
            }
            if (!response.isSuccessful) {
                throw IllegalStateException("Google Drive check failed (HTTP ${response.code}).")
            }
            val body = response.body?.string() ?: return null
            val files = runCatching { JSONObject(body).optJSONArray("files") }.getOrNull() ?: return null
            if (files.length() == 0) return null
            val first = files.optJSONObject(0) ?: return null
            val id = first.optString("id")
            if (id.isBlank()) return null
            return DriveFileMetadata(
                id = id,
                name = first.optString("name", safeName),
                modifiedTime = first.optString("modifiedTime"),
            )
        }
    }

    fun listDocumentFiles(accessToken: String): Map<String, String> {
        val query = "name contains 'doc_' and trashed=false"
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val url = "$DRIVE_FILES_URL?spaces=appDataFolder&q=$encodedQuery&fields=files(id,name)&pageSize=200"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        val result = mutableMapOf<String, String>()
        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) throw DriveUnauthorizedException()
            if (!response.isSuccessful) return result
            val body = response.body?.string() ?: return result
            val files = runCatching { JSONObject(body).optJSONArray("files") }.getOrNull() ?: return result
            for (i in 0 until files.length()) {
                val obj = files.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val name = obj.optString("name")
                if (id.isNotBlank() && name.isNotBlank()) {
                    result[name] = id
                }
            }
        }
        return result
    }

    fun downloadJson(accessToken: String, fileId: String): String? {
        val safeId = sanitizeDriveId(fileId) ?: return null
        val url = "$DRIVE_FILES_URL/$safeId?alt=media"
        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) throw DriveUnauthorizedException()
            if (response.code == 403) {
                throw IllegalStateException("Google Drive API access denied (HTTP 403). Enable Google Drive API in Google Cloud Console.")
            }
            if (!response.isSuccessful) {
                throw IllegalStateException("Google Drive download failed (HTTP ${response.code}).")
            }
            return response.body?.string()
        }
    }

    fun uploadJson(
        accessToken: String,
        existingFileId: String?,
        fileName: String,
        jsonBody: String,
    ): String {
        val safeName = sanitizeDriveFileName(fileName)
        val safeExistingId = existingFileId?.let { sanitizeDriveId(it) }

        val request = if (!safeExistingId.isNullOrBlank()) {
            Request.Builder()
                .url("$DRIVE_UPLOAD_URL/$safeExistingId?uploadType=media")
                .header("Authorization", "Bearer $accessToken")
                .patch(jsonBody.toRequestBody(jsonMediaType))
                .build()
        } else {
            val metadata = JSONObject().apply {
                put("name", safeName)
                put("parents", org.json.JSONArray().put("appDataFolder"))
                put("mimeType", "application/json")
            }.toString()

            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addPart(metadata.toRequestBody(jsonMediaType))
                .addPart(jsonBody.toRequestBody(jsonMediaType))
                .build()

            Request.Builder()
                .url("$DRIVE_UPLOAD_URL?uploadType=multipart&fields=id")
                .header("Authorization", "Bearer $accessToken")
                .post(multipart)
                .build()
        }

        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) throw DriveUnauthorizedException()
            if (!response.isSuccessful) {
                throw IllegalStateException("Drive upload failed (HTTP ${response.code})")
            }
            if (!safeExistingId.isNullOrBlank()) {
                return safeExistingId
            }
            val body = response.body?.string() ?: throw IllegalStateException("Empty Drive response")
            val id = JSONObject(body).optString("id")
            if (id.isBlank()) throw IllegalStateException("Missing Drive file ID")
            return id
        }
    }

    fun driveDocFileName(docId: String): String {
        val safeId = docId.replace(Regex("[^a-zA-Z0-9_-]"), "")
        return "doc_${safeId}.bin"
    }

    fun uploadDocumentFile(
        accessToken: String,
        docId: String,
        file: File,
        mimeType: String,
        existingDriveFileId: String? = null,
    ): String? {
        if (!file.exists() || file.length() <= 0L) return null
        val safeName = driveDocFileName(docId)
        val safeMime = mimeType.ifBlank { "application/pdf" }.let {
            runCatching { it.toMediaType() }.getOrDefault(octetMediaType)
        }
        val safeExistingId = existingDriveFileId?.let { sanitizeDriveId(it) }

        val request = if (!safeExistingId.isNullOrBlank()) {
            Request.Builder()
                .url("$DRIVE_UPLOAD_URL/$safeExistingId?uploadType=media")
                .header("Authorization", "Bearer $accessToken")
                .patch(file.asRequestBody(safeMime))
                .build()
        } else {
            val metadata = JSONObject().apply {
                put("name", safeName)
                put("parents", org.json.JSONArray().put("appDataFolder"))
                put("mimeType", mimeType.ifBlank { "application/pdf" })
            }.toString()

            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addPart(metadata.toRequestBody(jsonMediaType))
                .addPart(file.asRequestBody(safeMime))
                .build()

            Request.Builder()
                .url("$DRIVE_UPLOAD_URL?uploadType=multipart&fields=id")
                .header("Authorization", "Bearer $accessToken")
                .post(multipart)
                .build()
        }

        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) throw DriveUnauthorizedException()
            if (!response.isSuccessful) return null
            if (!safeExistingId.isNullOrBlank()) return safeExistingId
            val body = response.body?.string() ?: return null
            return runCatching { JSONObject(body).optString("id").takeIf { it.isNotBlank() } }.getOrNull()
        }
    }

    /**
     * Downloads a document file from Drive into [targetFile], enforcing canonical path confinement
     * inside [allowedBaseDir] to prevent path traversal.
     */
    fun downloadDocumentFile(
        accessToken: String,
        driveFileId: String,
        allowedBaseDir: File,
        targetFile: File,
    ): Boolean {
        val safeId = sanitizeDriveId(driveFileId) ?: return false
        val baseCanonical = allowedBaseDir.canonicalPath + File.separator
        val targetCanonical = targetFile.canonicalPath
        if (!targetCanonical.startsWith(baseCanonical)) {
            return false
        }

        val request = Request.Builder()
            .url("$DRIVE_FILES_URL/$safeId?alt=media")
            .header("Authorization", "Bearer $accessToken")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (response.code == 401) throw DriveUnauthorizedException()
            if (!response.isSuccessful) return false
            val bodyStream = response.body?.byteStream() ?: return false
            targetFile.parentFile?.mkdirs()
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
            return runCatching {
                FileOutputStream(tempFile).use { out ->
                    bodyStream.copyTo(out)
                }
                if (tempFile.exists() && tempFile.length() > 0L) {
                    if (targetFile.exists()) targetFile.delete()
                    tempFile.renameTo(targetFile)
                } else {
                    tempFile.delete()
                    false
                }
            }.getOrElse {
                tempFile.delete()
                false
            }
        }
    }

    private fun sanitizeDriveId(raw: String): String? {
        val trimmed = raw.trim()
        return if (trimmed.isNotEmpty() && trimmed.matches(Regex("^[a-zA-Z0-9_-]+$"))) trimmed else null
    }

    private fun sanitizeDriveFileName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return cleaned.ifBlank { SYNC_FILE_NAME }
    }
}
