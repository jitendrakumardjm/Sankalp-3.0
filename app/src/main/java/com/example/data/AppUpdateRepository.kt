package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import com.example.BuildConfig
import com.example.firebase.FirebaseSafety
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "AppUpdateRepo"
private const val COLLECTION_APP_CONFIG = "app_config"
private const val DOC_UPDATE = "update"

data class AppUpdateInfo(
    val latestVersionCode: Long,
    val latestVersionName: String,
    val downloadUrl: String,
    val forceUpdate: Boolean,
    val updateMessage: String,
)

object AppUpdateRepository {
    /**
     * Checks Firestore document `app_config/update` without requiring login.
     * Returns [AppUpdateInfo] only when `latest_version_code > BuildConfig.VERSION_CODE`
     * and `download_url` is a valid non-empty HTTP/HTTPS URL.
     * Silently returns null on offline state, missing doc, or any error.
     */
    suspend fun checkForUpdate(context: Context): AppUpdateInfo? = withContext(Dispatchers.IO) {
        val db = FirebaseSafety.safeFirestore(context) ?: return@withContext null
        try {
            val snapshot = db
                .collection(COLLECTION_APP_CONFIG)
                .document(DOC_UPDATE)
                .get(Source.SERVER)
                .await()

            if (!snapshot.exists()) return@withContext null

            val rawVersionCode = snapshot.get("latest_version_code")
            val latestVersionCode = when (rawVersionCode) {
                is Number -> rawVersionCode.toLong()
                is String -> rawVersionCode.trim().toLongOrNull()
                else -> null
            } ?: return@withContext null
            val latestVersionName = snapshot.getString("latest_version_name")?.trim().orEmpty()
            val downloadUrl = snapshot.getString("download_url")?.trim().orEmpty()
            val forceUpdate = snapshot.getBoolean("force_update") ?: false
            val updateMessage = snapshot.getString("update_message")?.trim().orEmpty()

            val currentVersionCode = BuildConfig.VERSION_CODE.toLong()
            if (latestVersionCode <= currentVersionCode) return@withContext null
            if (!isSafeHttpUrl(downloadUrl)) return@withContext null

            AppUpdateInfo(
                latestVersionCode = latestVersionCode,
                latestVersionName = latestVersionName.ifBlank { latestVersionCode.toString() },
                downloadUrl = downloadUrl,
                forceUpdate = forceUpdate,
                updateMessage = updateMessage,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            // Silent failure when offline or unreachable — never disturb the user with error pop-ups.
            Log.d(TAG, "Silent update check skipped: ${t.message}")
            null
        }
    }

    fun isSafeHttpUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val uri = Uri.parse(trimmed)
            val scheme = uri.scheme?.lowercase()
            (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
        } catch (_: Throwable) {
            false
        }
    }

    fun openDownloadUrl(context: Context, rawUrl: String) {
        if (!isSafeHttpUrl(rawUrl)) return
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim())).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed opening update URL: ${t.message}")
        }
    }
}
