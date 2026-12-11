package com.example.lexiapy.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

object FirestoreErrorUtils {
    private const val TAG = "FirestoreError"

    fun logFirestoreError(
        error: Exception,
        operationType: OperationType,
        path: String?,
        auth: FirebaseAuth
    ) {
        val currentUser = auth.currentUser
        val payload = JSONObject().apply {
            put("error", error.message ?: error.toString())
            put("operationType", operationType.name.lowercase())
            put("path", path ?: JSONObject.NULL)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid ?: JSONObject.NULL)
                    put("email", currentUser?.email ?: JSONObject.NULL)
                    put("emailVerified", currentUser?.isEmailVerified ?: false)
                    put(
                        "providerInfo",
                        JSONArray().apply {
                            currentUser?.providerData?.forEach { profile ->
                                put(
                                    JSONObject().apply {
                                        put("providerId", profile.providerId)
                                        put("displayName", profile.displayName ?: JSONObject.NULL)
                                        put("email", profile.email ?: JSONObject.NULL)
                                    }
                                )
                            }
                        }
                    )
                }
            )
        }
        Log.e(TAG, "Firestore Error: $payload", error)
    }

    fun handleFirestoreError(
        error: Exception,
        operationType: OperationType,
        path: String?,
        auth: FirebaseAuth
    ): Nothing {
        logFirestoreError(error, operationType, path, auth)
        throw error
    }
}
