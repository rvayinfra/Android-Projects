package com.example.mapapplication

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.request.CachePolicy
import com.example.mapapplication.retrofit.AuthInterceptor
import com.google.android.libraries.places.api.Places
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

class RVApplication : Application() {
    companion object{
        lateinit var rvApplication: RVApplication
        var isOrderPlaced: Boolean = false
    }
    override fun onCreate() {
        super.onCreate()
        rvApplication = this

        val apiKey = getString(R.string.maps_api_key)
        Places.initializeWithNewPlacesApiEnabled(
            applicationContext,
            apiKey
        )

        // ✅ Initialize Coil with same OkHttpClient config (including AuthInterceptor)
      /*  val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor()) // same token logic
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

        val imageLoader = ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .crossfade(true)
            .respectCacheHeaders(false)
            .diskCachePolicy(CachePolicy.ENABLED)  // enable disk cache
            .memoryCachePolicy(CachePolicy.ENABLED) // enable memory cache
            .build()

        Coil.setImageLoader(imageLoader)*/

    }

}