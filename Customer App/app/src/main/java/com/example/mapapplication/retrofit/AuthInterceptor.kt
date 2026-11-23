package com.example.mapapplication.retrofit

import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        // Check for custom token header
        val useCustomerToken = originalRequest.header("Use-Customer-Token") != null

        // Remove custom header so it doesn't go to server
        requestBuilder.removeHeader("Use-Customer-Token")

       /* val token = if (useCustomerToken) {
            SharedPrefManager.getStringPreference(Constants.CUSTOMER_TOKEN)
        } else {
            SharedPrefManager.getStringPreference(Constants.ACCESS_TOKEN)
        }*/
        val token = SharedPrefManager.getStringPreference(Constants.ACCESS_TOKEN)

        token?.let {
            requestBuilder.addHeader("Authorization", "Bearer $it")
        }

        return chain.proceed(requestBuilder.build())
    }
}
/*class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        //val token = TokenManager.getAccessToken()
        val request = chain.request().newBuilder()
        val token = SharedPrefManager.getStringPreference(Constants.ACCESS_TOKEN)
        token?.let {
            request.addHeader("Authorization", "Bearer $token")
        }
        return chain.proceed(request.build())
    }
}*/
