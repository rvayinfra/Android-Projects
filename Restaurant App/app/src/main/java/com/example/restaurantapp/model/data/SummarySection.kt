package com.example.restaurantapp.model.data

import com.example.restaurantapp.utils.enums.SummaryType

/*data class SummarySection(
    val title: String,
    val items: List<Pair<String, String>>
)*/

data class SummarySection(
    val type: SummaryType,
    val items: List<Pair<String, String>>
)
