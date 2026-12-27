package com.example.adminapp.utils.extensions

import com.google.gson.JsonParser
import retrofit2.Response

/** A user-facing message for a failed call: permission errors get a plain explanation. */
fun Response<*>.failureMessage(fallback: String): String = when (code()) {
    401, 403 -> "You don't have permission to do this."
    404 -> "Not found. It may already have been deleted."
    else -> errorMessage(fallback)
}

/** Error bodies look like {"SomeResponse": {"code": "04", "message": "..."}}: returns only the message. */
fun Response<*>.errorMessage(fallback: String): String = try {
    val body = JsonParser.parseString(errorBody()?.string().orEmpty()).asJsonObject
    val holder = if (body.has("message")) body else body.entrySet().first().value.asJsonObject
    holder.get("message").asString.ifBlank { null }
} catch (_: Exception) {
    null
} ?: "$fallback (${code()})"
