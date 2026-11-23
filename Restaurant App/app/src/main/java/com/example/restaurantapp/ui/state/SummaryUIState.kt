package com.example.restaurantapp.ui.state

import com.example.restaurantapp.model.data.SummarySection

/*data class SummaryUIState(
    val isLoading: Boolean = false,
    val sections: List<SummarySection> = emptyList(),
    val error: String? = null
)*/

data class SummaryUIState(
    val items: List<Pair<String, String>> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isNoData: Boolean = false
)
