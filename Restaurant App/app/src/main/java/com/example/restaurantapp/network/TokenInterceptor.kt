package com.example.restaurantapp.network

import com.example.restaurantapp.model.request.LogInRequest
import com.example.restaurantapp.utils.Constants.ACCESS_TOKEN
import com.example.restaurantapp.utils.CredentialStore
import com.example.restaurantapp.utils.Session
import com.example.restaurantapp.utils.SharedPrefManager
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

/**
 * Adds the token to every call. When the server refuses it as expired, logs in again in the
 * background and repeats the call once, so the screen never sees the token error.
 */
class TokenInterceptor(private val authApi: AuthApiService) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = savedToken()
        val response = chain.proceed(chain.request().withToken(token))
        if (!response.isTokenRefused()) return response

        response.close()
        return chain.proceed(chain.request().withToken(refresh(refusedToken = token)))
    }

    /** One call at a time: the others then find the new token and use it. */
    @Synchronized
    private fun refresh(refusedToken: String?): String {
        val current = savedToken()
        if (current != null && current != refusedToken) return current

        val login = CredentialStore.load() ?: sessionExpired()
        val response = authApi.loginBlocking(LogInRequest(login)).execute()
        val newToken = response.body()?.loginResponse?.token
        return when {
            !newToken.isNullOrEmpty() -> {
                SharedPrefManager.setStringPreference(ACCESS_TOKEN, newToken)
                newToken
            }
            // The login itself was refused, e.g. the password was changed.
            response.isSuccessful || response.code() in 400..403 -> sessionExpired()
            else -> throw IOException("The server is not responding. Please try again.")
        }
    }

    private fun sessionExpired(): Nothing {
        Session.expire()
        throw IOException("Your session has expired. Please log in again.")
    }

    private fun savedToken(): String? =
        SharedPrefManager.getStringPreference(ACCESS_TOKEN)?.takeIf { it.isNotEmpty() }

    private fun Request.withToken(token: String?): Request =
        if (token == null) this
        else newBuilder().header("Authorization", "Bearer $token").build()

    /** The server answers 400 "Invalid JWT Token supplied". 403 is a missing permission, not this. */
    private fun Response.isTokenRefused(): Boolean = when {
        code == 401 -> true
        code in 400..599 -> peekBody(MAX_ERROR_BYTES).string().contains("JWT", ignoreCase = true)
        else -> false
    }

    private companion object {
        const val MAX_ERROR_BYTES = 64L * 1024
    }
}
