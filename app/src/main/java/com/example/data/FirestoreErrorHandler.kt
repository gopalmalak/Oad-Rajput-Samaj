package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun isPermissionDenied(exception: Throwable?): Boolean {
        if (exception == null) return false
        val fsException = exception as? com.google.firebase.firestore.FirebaseFirestoreException
        if (fsException?.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            return true
        }
        return exception.message?.contains("PERMISSION_DENIED", ignoreCase = true) == true
    }

    fun handleFirestoreError(
        exception: Throwable,
        operationType: OperationType,
        path: String?
    ): String {
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        val providerArray = JSONArray()
        currentUser?.providerData?.forEach { info ->
            providerArray.put(
                JSONObject().apply {
                    put("providerId", info.providerId)
                    put("displayName", info.displayName ?: JSONObject.NULL)
                    put("email", info.email ?: JSONObject.NULL)
                    put("photoUrl", info.photoUrl?.toString() ?: JSONObject.NULL)
                }
            )
        }

        val payload = JSONObject().apply {
            put("error", exception.message ?: exception.javaClass.simpleName)
            put("operationType", operationType.value)
            put("path", path ?: JSONObject.NULL)
            put("authInfo", JSONObject().apply {
                put("userId", currentUser?.uid ?: JSONObject.NULL)
                put("email", currentUser?.email ?: JSONObject.NULL)
                put("emailVerified", currentUser?.isEmailVerified ?: false)
                put("isAnonymous", currentUser?.isAnonymous ?: false)
                put("providerInfo", providerArray)
            })
        }

        val jsonText = payload.toString()
        val permissionDenied = isPermissionDenied(exception)
        if (permissionDenied) {
            Log.w(TAG, "Firestore permission skipped (${operationType.value} ${path.orEmpty()}): ${exception.message}")
            return jsonText
        }

        Log.e(TAG, "Firestore Error: $jsonText", exception)
        runCatching {
            com.example.utils.CrashLogger.logError(
                screenName = path?.takeIf { it.isNotBlank() } ?: "Firestore",
                featureName = null,
                message = "${operationType.value.uppercase()} ${path.orEmpty()}: ${exception.message ?: exception.javaClass.simpleName}".trim(),
                throwable = exception,
                errorType = "HANDLED"
            )
        }
        return jsonText
    }
}
