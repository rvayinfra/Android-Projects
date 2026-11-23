package com.example.mapapplication.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import com.example.mapapplication.utility.LocationListener


class LocationService : Service() {

    private var locationListener: LocationListener? = null
    private var callBack : CallBack? = null
    private val binder = LocalBinder()

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onCreate() {
        super.onCreate()
        locationListener = LocationListener(applicationContext)
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return super.onStartCommand(intent, flags, startId)
        //startLocationUpdates()
        return START_STICKY
    }

    private fun startLocationUpdates(){
        locationListener?.updateLocation()
    }
    class LocalBinder : Binder() {
        fun getService() : LocationService{
            return LocationService()
        }
    }

    fun setCallback(callBack : CallBack){
        this.callBack = callBack
        callBack?.locationRequest()
    }
    interface CallBack{
        fun locationRequest()
    }
}