package com.example.adminapp.model.data

import com.example.adminapp.utils.enums.RestaurantStatus

data class Restaurant(
    val id: String?,
    val name: String,
    val location: String,
    val rating: Float,
    val status: RestaurantStatus,
    //val imageUrl: String? = null,
    val imageId: String? = null,
    val temporarilyClosed: Boolean = false,
    val reopenAt: String? = null,
    /** Null when the server didn't say. */
    val isOpenNow: Boolean? = null
)