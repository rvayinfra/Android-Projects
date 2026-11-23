package com.example.mapapplication.utility.extension

import com.example.mapapplication.model.childitems.RecyclerData

fun RecyclerData.etaMinutes(): Int {
    return estimatedTime
        .substringBefore(" ")
        .toIntOrNull()
        ?: Int.MAX_VALUE
}