package com.vytriq.fitness.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/** The Google account the user signed in with. [email] is the Gmail address. */
data class GoogleAccount(val name: String, val email: String)

/**
 * Google sign-in through Android Credential Manager.
 * [webClientId] is the OAuth 2.0 *Web* client ID from Google Cloud Console (not the Android one).
 */
object GoogleSignIn {

    suspend fun signIn(context: Context, webClientId: String): Result<GoogleAccount> = runCatching {
        require(webClientId.isNotBlank()) { "Google sign-in is not configured yet." }
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        val result = CredentialManager.create(context).getCredential(context, request)
        val credential = result.credential
        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val google = GoogleIdTokenCredential.createFrom(credential.data)
            GoogleAccount(name = google.displayName ?: "", email = google.id)
        } else {
            error("Unexpected sign-in result.")
        }
    }

    /** A short, user-facing explanation of a sign-in failure. */
    fun describe(e: Throwable): String = when (e) {
        is GetCredentialCancellationException -> "Sign-in cancelled."
        is NoCredentialException -> "Add a Google account to this device, then try again."
        else -> e.message?.takeIf { it.isNotBlank() } ?: "Google sign-in failed. Please try again."
    }
}
