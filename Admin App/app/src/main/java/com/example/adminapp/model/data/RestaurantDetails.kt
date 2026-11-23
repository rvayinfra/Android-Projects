package com.example.adminapp.model.data

import com.google.android.gms.maps.model.LatLng

data class RestaurantDetails(
    val name: String = "",
    val phone: String = "",
    val location: String = "",
    val district: String = "",
    val state: String = "",
    val pinCode: String = "",
    val country : String = ""
)