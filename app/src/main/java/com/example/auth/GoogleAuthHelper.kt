package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.firebase.FirebaseSafety
import com.example.i18n.LanguagePreferences
import com.example.i18n.stringsFor
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun safeCreateCredentialManager(context: Context): CredentialManager? {
    return try {
        CredentialManager.create(context)
    } catch (t: Throwable) {
        Log.w(TAG, "CredentialManager unavailable on this device: ${t.message}")
        null
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    val auth = FirebaseSafety.safeAuth(context) ?: run {
        onUnauthenticated()
        return
    }
    try {
        if (auth.currentUser != null) {
            onAuthSuccess()
            return
        }
    } catch (t: Throwable) {
        Log.w(TAG, "Failed checking currentUser during auto sign-in", t)
        onUnauthenticated()
        return
    }
    val cm = credentialManager ?: run {
        onUnauthenticated()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = FirebaseSafety.getValidWebClientId(context) ?: run {
        Log.w(TAG, "default_web_client_id missing or placeholder; skipping auto sign-in.")
        onUnauthenticated()
        return
    }

    val request = try {
        // Single credential option per request keeps bottom sheet responsive on API 36.
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    } catch (t: Throwable) {
        Log.w(TAG, "Failed building auto sign-in request", t)
        onUnauthenticated()
        return
    }

    scope.launch {
        try {
            val credential = cm.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w(TAG, "Auto sign-in skipped: ${t.message}")
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit = {},
) {
    val s = stringsFor(LanguagePreferences.load(context))
    val auth = FirebaseSafety.safeAuth(context) ?: run {
        val detail = FirebaseSafety.diagnoseCloudAuthIssue(context) ?: "FirebaseAuth unavailable"
        onAuthError("${s.authErrMissingConfig} ($detail)")
        return
    }
    val cm = credentialManager ?: run {
        onAuthError("${s.authErrMissingConfig} (CredentialManager unavailable)")
        return
    }
    val activity = context.findActivity() ?: run {
        onAuthError(s.authErrNoActivity)
        return
    }
    val clientId = FirebaseSafety.getValidWebClientId(context) ?: run {
        onAuthError("${s.authErrMissingConfig} (default_web_client_id missing)")
        return
    }

    val request = try {
        // Single credential option per request (GetSignInWithGoogleOption for interactive sign-in).
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
    } catch (t: Throwable) {
        Log.e(TAG, "Failed building Google Sign-In request", t)
        onAuthError("${s.authErrMissingConfig} (${t.localizedMessage ?: "request error"})")
        return
    }

    scope.launch {
        try {
            val credential = cm.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError(s.authErrInvalidCred)
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.e(TAG, "Google Sign-In failed", t)
            onAuthError(t.localizedMessage ?: s.authErrFailed)
        }
    }
}

fun signOutUser(
    context: Context,
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onBeforeSignOut: () -> Unit = {},
    onSignOutComplete: () -> Unit = {},
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                onBeforeSignOut()
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to clear credential state: ${t.message}")
            } finally {
                try {
                    FirebaseSafety.safeAuth(context)?.signOut()
                } catch (t: Throwable) {
                    Log.w(TAG, "Firebase signOut skipped: ${t.message}")
                }
                onSignOutComplete()
            }
        }
    }
}
