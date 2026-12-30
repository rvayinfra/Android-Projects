package com.example.adminapp.utils

import android.util.Base64
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.json.JSONObject

object Session {

    private val _expired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** Emits when the token could not be renewed and the admin has to log in again. */
    val expired: SharedFlow<Unit> = _expired.asSharedFlow()

    /** True when a token is saved and it is valid or can be renewed (see TokenInterceptor). */
    fun isLoggedIn(): Boolean {
        val token = SharedPrefManager.getStringPreference(Constants.ACCESS_TOKEN)
        return !token.isNullOrBlank() && (!isExpired(token) || CredentialStore.load() != null)
    }

    /** Forgets the token and the saved login. */
    fun expire() {
        SharedPrefManager.setStringPreference(Constants.ACCESS_TOKEN, null)
        CredentialStore.clear()
        _expired.tryEmit(Unit)
    }

    /**
     * Reads the "exp" claim if the token is a JWT. A token without a readable expiry
     * is treated as still valid.
     */
    private fun isExpired(token: String): Boolean {
        val payload = token.split(".").getOrNull(1) ?: return false
        val expirySeconds = runCatching {
            val json = String(Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP))
            JSONObject(json).optLong("exp", 0L)
        }.getOrDefault(0L)
        return expirySeconds > 0L && expirySeconds * 1000 <= System.currentTimeMillis()
    }
}
