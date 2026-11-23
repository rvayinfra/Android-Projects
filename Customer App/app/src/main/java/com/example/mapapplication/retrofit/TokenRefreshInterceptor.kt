package com.example.mapapplication.retrofit

import com.example.mapapplication.utility.Constants.Companion.ACCESS_TOKEN
import com.example.mapapplication.utility.Constants.Companion.DEVICE_ID
import com.example.mapapplication.utility.Constants.Companion.USER_ID
import com.example.mapapplication.utility.SharedPrefManager
import okhttp3.Interceptor
import okhttp3.Response

class TokenRefreshInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        var request = chain.request()
        var response = chain.proceed(request)

        if (response.code == 400) {

            val bodyString = response.peekBody(Long.MAX_VALUE).string()

            if (bodyString.contains("Invalid JWT Token supplied")) {

                response.close()

                val userId =
                    SharedPrefManager.getStringPreference(USER_ID)

                val deviceId =
                    SharedPrefManager.getStringPreference(DEVICE_ID)

                val tokenResponse =
                    RetrofitBuilder.unauthenticatedApiInterface
                        .fetchToken(userId, deviceId)
                        .execute()

                if (tokenResponse.isSuccessful) {

                    val newToken =
                        tokenResponse.body()?.loginResponse?.token

                    if (!newToken.isNullOrEmpty()) {

                        SharedPrefManager.setStringPreference(
                            ACCESS_TOKEN,
                            newToken
                        )

                        request = request.newBuilder()
                            .header(
                                "Authorization",
                                "Bearer $newToken"
                            )
                            .build()

                        return chain.proceed(request)
                    }
                }
            }
        }

        return response
    }
}