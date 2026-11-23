package com.example.mapapplication.utility

import android.content.Context
import com.example.mapapplication.listeners.LocationTracker

class LocationListener(context: Context): LocationTracker {
    private var update : Update? = null
    override fun updateLocation() {

    }

    interface Update{
        fun update()
    }
}