package com.example.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val TAG = "FirebaseSafety"

object FirebaseSafety {
    private val placeholderTokens = listOf(
        "placeholder",
        "your_",
        "your-",
        "replace",
        "todo",
        "pending",
        "remixed",
        "change_me",
        "insert_",
        "dummy",
    )

    fun isPlaceholderValue(value: String?): Boolean {
        val trimmed = value?.trim().orEmpty()
        if (trimmed.isEmpty()) return true
        val lower = trimmed.lowercase()
        return placeholderTokens.any { token -> lower.contains(token) }
    }

    /**
     * Checks whether FirebaseApp is initialized (attempting safe lazy initialization if needed).
     * Never throws even when google-services.json is missing or invalid.
     */
    fun isFirebaseInitialized(context: Context): Boolean {
        return try {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(appCtx) != null || FirebaseApp.getApps(appCtx).isNotEmpty()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "FirebaseApp unavailable (missing or invalid google-services.json): ${t.message}")
            false
        }
    }

    /**
     * Safely reads a string resource by name without throwing NotFoundException.
     */
    private fun readStringResource(context: Context, resName: String): String? {
        return try {
            val appCtx = context.applicationContext
            val resId = appCtx.resources.getIdentifier(resName, "string", appCtx.packageName)
            if (resId == 0) null else appCtx.getString(resId)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed reading resource '$resName': ${t.message}")
            null
        }
    }

    /**
     * Returns a non-placeholder default_web_client_id if present, otherwise null.
     */
    fun getValidWebClientId(context: Context): String? {
        val raw = readStringResource(context, "default_web_client_id")?.trim() ?: return null
        if (isPlaceholderValue(raw)) return null
        if (!raw.contains('.')) return null
        return raw
    }

    /**
     * Returns a non-placeholder firestore_database_id if present, otherwise null.
     */
    fun getValidFirestoreDbId(context: Context): String? {
        val raw = readStringResource(context, "firestore_database_id")?.trim() ?: return null
        if (isPlaceholderValue(raw)) return null
        return raw
    }

    /**
     * True when FirebaseApp, named Firestore DB ID, and Google Sign-In web client ID are all valid.
     */
    fun isCloudAuthReady(context: Context): Boolean {
        return isFirebaseInitialized(context) &&
            getValidWebClientId(context) != null &&
            getValidFirestoreDbId(context) != null
    }

    /**
     * Safely returns FirebaseAuth when FirebaseApp is initialized, otherwise null.
     */
    fun safeAuth(context: Context): FirebaseAuth? {
        if (!isFirebaseInitialized(context)) return null
        return try {
            Firebase.auth
        } catch (t: Throwable) {
            Log.w(TAG, "FirebaseAuth unavailable: ${t.message}")
            null
        }
    }

    /**
     * Safely returns FirebaseFirestore for the configured named database ID, otherwise null.
     * Never falls back to parameterless getInstance().
     */
    fun safeFirestore(context: Context): FirebaseFirestore? {
        if (!isFirebaseInitialized(context)) return null
        val dbId = getValidFirestoreDbId(context) ?: return null
        return try {
            FirebaseFirestore.getInstance(dbId)
        } catch (t: Throwable) {
            Log.w(TAG, "FirebaseFirestore unavailable: ${t.message}")
            null
        }
    }
}
