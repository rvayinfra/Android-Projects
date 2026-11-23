import android.app.DownloadManager.Request
import com.example.mapapplication.model.responses.Route
import com.example.mapapplication.retrofit.RetrofitBuilder
import com.example.mapapplication.utility.Constants.Companion.ACCESS_TOKEN
import com.example.mapapplication.utility.Constants.Companion.DEVICE_ID
import com.example.mapapplication.utility.Constants.Companion.USER_ID
import com.example.mapapplication.utility.SharedPrefManager
import okhttp3.Authenticator
import okhttp3.Response

/*
package com.example.mapapplication.retrofit

import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(private val apiInterface: ApiInterface) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        synchronized(this) {
            if (responseCount(response) >= 3) return null // prevent infinite loop

            val refreshToken = TokenManager.getRefreshToken() ?: return null

            val refreshResponse = apiInterface.getAccessToken(
                RefreshRequest(refreshToken)
            ).execute()

            return if (refreshResponse.isSuccessful) {
                val newAccessToken = refreshResponse.body()?.accessToken
                val newRefreshToken = refreshResponse.body()?.refreshToken
                if (newAccessToken != null && newRefreshToken != null) {
                    TokenManager.saveTokens(newAccessToken, newRefreshToken)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .build()
                } else null
            } else {
                null // couldn't refresh, user needs to re-login
            }
        }
    }
}*/

class TokenAuthenticator : Authenticator {
    override fun authenticate(route: okhttp3.Route?, response: Response): okhttp3.Request? {
        val userId = SharedPrefManager.getStringPreference(USER_ID)
        val deviceId = SharedPrefManager.getStringPreference(DEVICE_ID)

        val tokenResponse =
            RetrofitBuilder.unauthenticatedApiInterface
                .fetchToken(userId, deviceId)
                .execute()

        if (!tokenResponse.isSuccessful) {
            return null
        }

        val newToken = tokenResponse.body()?.loginResponse?.token ?: return null

        SharedPrefManager.setStringPreference(
            ACCESS_TOKEN,
            newToken
        )

        return response.request.newBuilder()
            .header("Authorization", "Bearer $newToken")
            .build()
    }
}
