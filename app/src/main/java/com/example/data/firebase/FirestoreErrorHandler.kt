package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val wireName: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun handleFirestoreError(
        exception: Throwable,
        operationType: OperationType,
        path: String
    ): FirebaseFirestoreException? {
        val firestoreEx = generateSequence(exception) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

        val user = try {
            Firebase.auth.currentUser
        } catch (_: Throwable) {
            null
        }

        val providerArray = JSONArray().apply {
            user?.providerData?.forEach { info ->
                put(
                    JSONObject().apply {
                        put("providerId", info.providerId)
                        put("displayName", info.displayName ?: JSONObject.NULL)
                        put("email", info.email ?: JSONObject.NULL)
                    }
                )
            }
        }

        val payload = JSONObject().apply {
            put("error", firestoreEx?.message ?: exception.message ?: exception.toString())
            put("code", firestoreEx?.code?.name ?: "UNKNOWN")
            put("operationType", operationType.wireName)
            put("path", path)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", user?.uid ?: JSONObject.NULL)
                    put("email", user?.email ?: JSONObject.NULL)
                    put("emailVerified", user?.isEmailVerified ?: false)
                    put("providerInfo", providerArray)
                }
            )
        }

        Log.e(TAG, payload.toString(), exception)
        return firestoreEx
    }
}
