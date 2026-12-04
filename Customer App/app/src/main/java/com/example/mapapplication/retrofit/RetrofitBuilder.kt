package com.example.mapapplication.retrofit

import TokenAuthenticator
import com.example.mapapplication.BuildConfig
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.example.mapapplication.retrofit.UrlConstants.Companion.BASE_URL
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.converter.simplexml.SimpleXmlConverterFactory

object RetrofitBuilder {

    // Full body logging is slow (buffers + prints every response); debug builds only
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.NONE
    }
    private val retrofit by lazy {

        val client = OkHttpClient()
        //val interceptor = HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
        val clientBuilder: OkHttpClient.Builder =
            client.newBuilder().addInterceptor(loggingInterceptor)
                .addInterceptor(AuthInterceptor())
                .addInterceptor(TokenRefreshInterceptor())
         Retrofit.Builder().baseUrl(BASE_URL)
            // .addConverterFactory(ScalarsConverterFactory.create()) // Add this first
             .addConverterFactory(GsonConverterFactory.create())
            .client(clientBuilder.build())
            .build()
    }

    val apiInterface: ApiInterface by lazy {
        retrofit.create(ApiInterface::class.java)
    }

    private val unauthenticatedRetrofit by lazy {
        val unauthenticatedClient: OkHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()

        Retrofit.Builder().baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(unauthenticatedClient)
            .build()
    }

    val unauthenticatedApiInterface: ApiInterface by lazy {
        unauthenticatedRetrofit.create(ApiInterface::class.java)
    }




    private val googleRoutesRetrofit by lazy {

        Retrofit.Builder()
            .baseUrl("https://routes.googleapis.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(loggingInterceptor)
                    .build()
            )
            .build()
    }

    val googleRoutesApiInterface: GoogleRoutesApiInterface by lazy {
        googleRoutesRetrofit.create(
            GoogleRoutesApiInterface::class.java
        )
    }



}