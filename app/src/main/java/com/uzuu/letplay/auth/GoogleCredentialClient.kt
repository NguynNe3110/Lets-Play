package com.uzuu.letplay.auth

import android.content.Context
import android.content.MutableContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.uzuu.letplay.shared.error.AppException

class GoogleCredentialClient(context: Context) {
    private val manager = CredentialManager.create(context.applicationContext)

    suspend fun request(context: Context, serverClientId: String): String? {
        val activityContext = MutableContextWrapper(context)
        return try {
            val option = GetSignInWithGoogleOption.Builder(serverClientId).build()
            val result = manager.getCredential(
                context = activityContext,
                request = GetCredentialRequest.Builder().addCredentialOption(option).build()
            ).credential
            if (result !is CustomCredential || result.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                throw AppException.ParseError()
            }
            GoogleIdTokenCredential.createFrom(result.data).idToken
        } catch (_: GetCredentialCancellationException) {
            null
        } catch (_: GetCredentialException) {
            throw AppException.UnknownError()
        } catch (_: GoogleIdTokenParsingException) {
            throw AppException.ParseError()
        } finally {
            activityContext.baseContext = context.applicationContext
        }
    }

    suspend fun clear() {
        try {
            manager.clearCredentialState(ClearCredentialStateRequest())
        } catch (_: ClearCredentialException) {
            // Local/backend logout still completes when the credential provider is unavailable.
        }
    }
}
