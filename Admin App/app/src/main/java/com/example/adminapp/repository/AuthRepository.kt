package com.example.adminapp.repository

import com.example.adminapp.model.request.LogInRequest
import com.example.adminapp.model.response.LogInResponse
import com.example.adminapp.network.AuthApiService
import retrofit2.Response
import javax.inject.Inject


class AuthRepository @Inject constructor(
    private val apiService: AuthApiService
) {
    suspend fun login(request: LogInRequest): Response<LogInResponse> {
        return apiService.login(request)
    }
}