package com.example.adminapp

import android.app.Application
import com.google.android.libraries.places.api.Places
import dagger.hilt.android.HiltAndroidApp
import java.util.Locale

@HiltAndroidApp
class MyApplication : Application() {
    companion object{
        lateinit var myApplicationObject: MyApplication
    }

    override fun onCreate() {
        super.onCreate()
        myApplicationObject = this

        // Same setup as the Customer App: Places API (New). The legacy Places API
        // (Places.initialize) can't be used on newer Cloud projects.
        if (!Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(
                applicationContext,
                getString(R.string.maps_api_key),
                Locale.getDefault()
            )
        }
    }
}