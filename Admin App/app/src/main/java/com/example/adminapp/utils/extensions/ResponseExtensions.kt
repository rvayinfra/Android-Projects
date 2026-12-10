package com.example.adminapp.utils.extensions

import retrofit2.Response

/** A user-facing message for a failed call: permission errors get a plain explanation. */
fun Response<*>.failureMessage(fallback: String): String = when (code()) {
    401, 403 -> "You don't have permission to do this."
    404 -> "Not found. It may already have been deleted."
    else -> errorBody()?.string()?.takeIf { it.isNotBlank() } ?: "$fallback (${code()})"
}
