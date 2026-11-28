package com.example.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder

private const val TAG = "UniSyncAuth"

// Preserved Microsoft Graph / Entra ID Client ID
const val MICROSOFT_ENTRA_CLIENT_ID = "8326f723-eb8a-4288-b346-9614eb8608c3"

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

fun buildMicrosoftEntraAuthUri(packageName: String): Uri {
    val redirectUri = URLEncoder.encode("msauth://$packageName/callback", "UTF-8")
    val scopes = URLEncoder.encode("openid profile email Mail.Read Calendars.Read", "UTF-8")
    val url = "https://login.microsoftonline.com/common/oauth2/v2.0/authorize" +
        "?client_id=$MICROSOFT_ENTRA_CLIENT_ID" +
        "&response_type=code" +
        "&redirect_uri=$redirectUri" +
        "&response_mode=query" +
        "&scope=$scopes"
    return Uri.parse(url)
}

fun launchMicrosoftEntraSignIn(context: Context): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW, buildMicrosoftEntraAuthUri(context.packageName))
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        Log.w(TAG, "Unable to launch Microsoft Entra browser flow: ${e.message}")
        false
    }
}
