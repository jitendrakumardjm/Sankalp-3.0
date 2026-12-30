package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.R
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
            val appCtx = context.applicationContext ?: context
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
     * Checks applicationId package, context package, and namespace package.
     */
    private fun readStringResource(context: Context, resName: String): String? {
        val appCtx = context.applicationContext ?: context
        val candidatePackages = listOf(
            appCtx.packageName,
            context.packageName,
            "com.example",
        ).distinct()

        for (pkg in candidatePackages) {
            try {
                val resId = appCtx.resources.getIdentifier(resName, "string", pkg)
                if (resId != 0) {
                    val value = appCtx.getString(resId)
                    if (value.isNotBlank()) return value
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Failed reading resource '$resName' in '$pkg': ${t.message}")
            }
        }
        return null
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
     * Falls back to the compiled R.string.firestore_database_id resource if getIdentifier misses.
     */
    fun getValidFirestoreDbId(context: Context): String? {
        val fromLookup = readStringResource(context, "firestore_database_id")?.trim()
        if (!fromLookup.isNullOrEmpty() && !isPlaceholderValue(fromLookup)) return fromLookup
        val direct = try {
            (context.applicationContext ?: context).getString(R.string.firestore_database_id).trim()
        } catch (_: Throwable) {
            ""
        }
        if (direct.isNotEmpty() && !isPlaceholderValue(direct)) return direct
        return null
    }

    /**
     * Returns a short diagnostic string describing what is missing, or null when ready.
     */
    fun diagnoseCloudAuthIssue(context: Context): String? {
        val issues = mutableListOf<String>()
        if (!isFirebaseInitialized(context)) {
            issues.add("FirebaseApp not initialized")
        }
        if (getValidWebClientId(context) == null) {
            issues.add("default_web_client_id missing")
        }
        if (getValidFirestoreDbId(context) == null) {
            issues.add("firestore_database_id missing")
        }
        return if (issues.isEmpty()) null else issues.joinToString(", ")
    }

    /**
     * True when FirebaseApp, named Firestore DB ID, and Google Sign-In web client ID are all valid.
     */
    fun isCloudAuthReady(context: Context): Boolean {
        val issue = diagnoseCloudAuthIssue(context)
        if (issue != null) {
            Log.w(TAG, "Cloud auth check failed: $issue")
            return false
        }
        return true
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
