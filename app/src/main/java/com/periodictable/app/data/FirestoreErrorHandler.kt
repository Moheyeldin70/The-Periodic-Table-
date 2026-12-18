package com.periodictable.app.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE,
}

data class FirestoreErrorInfo(
    val error: String,
    val operationType: OperationType,
    val path: String?,
    val authUid: String?,
)

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?,
): Throwable {
    val errInfo = JSONObject().apply {
        put("error", error.message ?: "Unknown Firestore error")
        put("operationType", operationType.name.lowercase())
        put("path", path ?: "")
        put("authUid", Firebase.auth.currentUser?.uid ?: "unauthenticated")
    }
    Log.e("FirestoreError", errInfo.toString(), error)
    return RuntimeException("Firestore Error: ${error.message ?: "operation failed"}", error)
}
