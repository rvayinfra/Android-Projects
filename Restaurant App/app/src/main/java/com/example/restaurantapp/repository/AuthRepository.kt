package com.example.restaurantapp.repository

import com.example.restaurantapp.model.request.LogInRequest
import com.example.restaurantapp.model.response.LogInResponse
import com.example.restaurantapp.network.AuthApiService
import retrofit2.Response
import javax.inject.Inject


class AuthRepository @Inject constructor(
    private val apiService: AuthApiService
) {
    suspend fun login(request: LogInRequest): Response<LogInResponse> {
        return apiService.login(request)
    }
}