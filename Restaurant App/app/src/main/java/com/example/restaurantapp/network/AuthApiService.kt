package com.example.restaurantapp.network

import com.example.restaurantapp.model.request.LogInRequest
import com.example.restaurantapp.model.response.LogInResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("login")
    suspend fun login(@Body request: LogInRequest): Response<LogInResponse>
}