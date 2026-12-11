package com.example.lexiapy.auth

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.lexiapy.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleAuthHelper"

sealed interface GoogleSignInOutcome {
    data class Success(val user: FirebaseUser) : GoogleSignInOutcome
    data object Cancelled : GoogleSignInOutcome
    data object NoCredential : GoogleSignInOutcome
    data class Error(val message: String) : GoogleSignInOutcome
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

object GoogleAuthHelper {

    suspend fun attemptAutoSignIn(context: Context): GoogleSignInOutcome {
        val clientId = resolveWebClientId(context)
            ?: return GoogleSignInOutcome.NoCredential

        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return executeCredentialRequest(credentialManager, context, request, isSilent = true)
    }

    suspend fun signInInteractive(context: Context): GoogleSignInOutcome {
        val clientId = resolveWebClientId(context)
            ?: return GoogleSignInOutcome.Error(
                "Falta configurar el cliente OAuth de Google (default_web_client_id) en el proyecto."
            )

        val credentialManager = CredentialManager.create(context)
        val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInWithGoogleOption)
            .build()

        return executeCredentialRequest(credentialManager, context, request, isSilent = false)
    }

    private suspend fun executeCredentialRequest(
        credentialManager: CredentialManager,
        context: Context,
        request: GetCredentialRequest,
        isSilent: Boolean
    ): GoogleSignInOutcome {
        return try {
            val result = credentialManager.getCredential(context = context, request = request)
            handleCredentialResponse(result)
        } catch (e: CancellationException) {
            throw e
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInOutcome.Cancelled
        } catch (e: NoCredentialException) {
            Log.d(TAG, "No Google credential found (silent=$isSilent)", e)
            if (isSilent) {
                GoogleSignInOutcome.NoCredential
            } else {
                GoogleSignInOutcome.Error(
                    "No se encontró una cuenta de Google disponible en este dispositivo."
                )
            }
        } catch (e: GetCredentialException) {
            Log.e(TAG, "CredentialManager error (silent=$isSilent)", e)
            if (isSilent) {
                GoogleSignInOutcome.NoCredential
            } else {
                GoogleSignInOutcome.Error(
                    "No se pudo completar el acceso con Google: ${e.errorMessage ?: e.localizedMessage ?: "intenta de nuevo"}"
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected Google sign-in failure", e)
            if (isSilent) {
                GoogleSignInOutcome.NoCredential
            } else {
                GoogleSignInOutcome.Error(e.localizedMessage ?: "Error inesperado al iniciar sesión.")
            }
        }
    }

    private suspend fun handleCredentialResponse(result: GetCredentialResponse): GoogleSignInOutcome {
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return try {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                if (user != null) {
                    GoogleSignInOutcome.Success(user)
                } else {
                    GoogleSignInOutcome.Error("Firebase no devolvió un usuario autenticado.")
                }
            } catch (e: GoogleIdTokenParsingException) {
                Log.e(TAG, "Invalid Google ID token", e)
                GoogleSignInOutcome.Error("Token de identidad de Google inválido.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase signInWithCredential failed", e)
                GoogleSignInOutcome.Error(
                    "Error al autenticar con Firebase: ${e.localizedMessage ?: "verifica tu conexión"}"
                )
            }
        }
        return GoogleSignInOutcome.Error("Tipo de credencial no compatible para acceso con Google.")
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state during sign out", e)
            } finally {
                FirebaseAuth.getInstance().signOut()
            }
        }
    }

    private fun resolveWebClientId(context: Context): String? {
        return try {
            context.getString(R.string.default_web_client_id).takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
