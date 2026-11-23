package com.example.mapapplication.model.childitems

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Parcelable
import com.google.android.gms.maps.model.LatLng
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

/*@Parcelize
data class RecyclerData(var id : String?, var name: String?, var description: String?, var address : String?, var image: Bitmap?,
                        var locationPoint : LatLng, var isFavorite: Boolean = false,
                        var distanceInMeters: Float,
                        var estimatedTime: String = "") : Parcelable*/

@Parcelize
data class RecyclerData(
    val id: String?,
    val name: String?,
    val description: String?,
    val address: String?,
    @IgnoredOnParcel
    val image: Bitmap?, // keep as val
    val imageId: String? = null,
    val locationPoint: LatLng,
    var isFavorite: Boolean = false,
    val distanceInMeters: Float,
    val estimatedTime: String = "ETA",
    val requiresUTurn: Boolean = false,
    val etaProcessed: Boolean = false
) : Parcelable
