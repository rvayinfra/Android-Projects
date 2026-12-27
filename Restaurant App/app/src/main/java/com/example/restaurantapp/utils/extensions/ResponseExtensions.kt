package com.example.restaurantapp.utils.extensions

import com.google.gson.JsonParser
import retrofit2.Response

/** Error bodies look like {"SomeResponse": {"code": "04", "message": "..."}}: returns only the message. */
fun Response<*>.errorMessage(fallback: String): String = try {
    val body = JsonParser.parseString(errorBody()?.string().orEmpty()).asJsonObject
    val holder = if (body.has("message")) body else body.entrySet().first().value.asJsonObject
    holder.get("message").asString.ifBlank { null }
} catch (_: Exception) {
    null
} ?: "$fallback (${code()})"
