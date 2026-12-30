package com.example.adminapp.ui.state

import android.graphics.Bitmap
import com.example.adminapp.model.data.MenuItem
import com.example.adminapp.model.data.RestaurantSession

data class MenuUiState(
    val selectedBottomIndex: Int = 0,
    val menuItems: List<MenuItem> = emptyList(),
    /** The restaurant's sessions, for showing when items are served. */
    val sessions: List<RestaurantSession> = emptyList(),
    val imageMap: Map<String, Bitmap> = emptyMap(),
    /** False until the menu was loaded once. */
    val isLoaded: Boolean = false,
    val error: String? = null,
    val isApproving: Boolean = false,
    val approveError: String? = null
)
