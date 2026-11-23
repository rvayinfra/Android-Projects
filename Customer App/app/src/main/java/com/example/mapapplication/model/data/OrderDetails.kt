package com.example.mapapplication.model.data

import android.os.Parcelable
import com.google.android.gms.maps.model.LatLng
import kotlinx.android.parcel.Parcelize

@Parcelize
data class OrderDetails(
    val restaurantName: String,
    val restaurantId: String,
    val invoiceNumber : String,
    val orderNumber : String,
    val totalAmount : Double,
    var locationPoint : LatLng?,
    val address: String?,
    val totalItemCount: Int,
    val orderId : String?,
    val orderedItems: List<OrderedItem>
) : Parcelable