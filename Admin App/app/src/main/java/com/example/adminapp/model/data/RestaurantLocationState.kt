package com.example.adminapp.model.data

import android.location.Address
import com.google.android.gms.maps.model.LatLng

data class RestaurantLocationState(
    val latLng: LatLng? = null,
    val address: Address? = null
)