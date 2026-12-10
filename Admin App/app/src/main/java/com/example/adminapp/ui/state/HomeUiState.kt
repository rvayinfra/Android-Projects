package com.example.adminapp.ui.state

import android.graphics.Bitmap
import com.example.adminapp.model.data.Restaurant

data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTabIndex: Int = 0,
    val selectedBottomIndex: Int = 0,
    val pending: List<Restaurant> = emptyList(),
    val approved: List<Restaurant> = emptyList(),
    val onboarded: List<Restaurant> = emptyList(),
    val availableRegions: List<String> = emptyList(),
    val selectedRegion: String = "",
    val imageMap: Map<String, Bitmap> = emptyMap(),
    val isMasterDataLoaded: Boolean,
    val searchQuery: String = "",
    /** Id of the restaurant whose delete call is in flight, if any. */
    val deletingRestaurantId: String? = null
) {
    val currentTabRestaurants: List<Restaurant>
        get() {
            val list = when (selectedTabIndex) {
                0 -> approved
                1 -> pending
                2 -> onboarded
                else -> emptyList()
            }
            if (searchQuery.isBlank() || searchQuery.length < 3) return list

            // Filter only after 3 characters
            return list.filter {
                it.name.contains(searchQuery, ignoreCase = true)
            }
        }
}
/*
data class HomeUiState(
    val pending: List<Restaurant> = emptyList(),
    val approved: List<Restaurant> = emptyList(),
    val onboarded: List<Restaurant> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTabIndex: Int = 0,
    val selectedBottomIndex: Int = 0
)*/
