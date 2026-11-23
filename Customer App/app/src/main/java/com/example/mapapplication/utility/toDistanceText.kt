package com.example.mapapplication.utility

fun Float.toDistanceText(): String {

    return if (this < 1000) {
        "${this.toInt()} m"
    } else {
        String.format("%.1f km", this / 1000f)
    }
}