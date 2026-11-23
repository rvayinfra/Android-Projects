package com.example.mapapplication.retrofit

import com.example.mapapplication.model.requests.RoutesRequest
import com.example.mapapplication.model.responses.RoutesResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST


interface GoogleRoutesApiInterface {

    @POST("directions/v2:computeRoutes")
    suspend fun computeRoutes(
        @Body request: RoutesRequest,
        @Header("X-Goog-Api-Key") apiKey: String,
        @Header("X-Goog-FieldMask") fieldMask: String
    ): Response<RoutesResponse>
}
