package com.example.adminapp.ui.state

import android.graphics.Bitmap
import com.example.adminapp.model.data.Restaurant
import com.example.adminapp.utils.enums.HomeTab

data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTab: HomeTab = HomeTab.PENDING,
    val selectedBottomIndex: Int = 0,
    val pending: List<Restaurant> = emptyList(),
    /** Approved but not onboarded, including those in review. */
    val approved: List<Restaurant> = emptyList(),
    val onboarded: List<Restaurant> = emptyList(),
    /** Restaurants in review: id to the ids of the proofread menu items. */
    val reviews: Map<String, Set<String>> = emptyMap(),
    /** Menu item ids by restaurant id, for the restaurants whose menu was loaded. */
    val menuItemIds: Map<String, List<String>> = emptyMap(),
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
            val list = when (selectedTab) {
                HomeTab.PENDING -> pending
                HomeTab.APPROVED -> approved.filter { it.id !in reviews }
                HomeTab.REVIEW -> approved.filter { it.id in reviews }
                HomeTab.ONBOARDED -> onboarded
            }
            if (!isSearching) return list

            // Filter only after 3 characters
            return list.filter {
                it.name.contains(searchQuery.trim(), ignoreCase = true) ||
                    it.location.contains(searchQuery.trim(), ignoreCase = true)
            }
        }

    val isSearching: Boolean
        get() = searchQuery.trim().length >= 3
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
