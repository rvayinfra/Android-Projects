package com.example.restaurantapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application() {
    companion object{
        lateinit var myApplicationObject: MyApplication
    }

    override fun onCreate() {
        super.onCreate()
        myApplicationObject = this
    }
}