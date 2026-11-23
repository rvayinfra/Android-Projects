package com.example.mapapplication.model.data

import android.os.Parcelable
import com.example.mapapplication.utility.PlateType
import kotlinx.android.parcel.Parcelize

@Parcelize
data class OrderedItem(
    val itemId: String,
    val itemName: String,
    val plateType: PlateType,
    val quantity: Int,
    val unitPrice: Double,
    val rowTotal: Double
) : Parcelable