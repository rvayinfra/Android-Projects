package com.example.adminapp.network

import com.example.adminapp.model.request.LogInRequest
import com.example.adminapp.model.response.LogInResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("login")
    suspend fun login(@Body request: LogInRequest): Response<LogInResponse>

    /** For [TokenInterceptor], which can't suspend. */
    @POST("login")
    fun loginBlocking(@Body request: LogInRequest): Call<LogInResponse>
}