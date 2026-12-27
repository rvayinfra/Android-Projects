package com.example.restaurantapp.ui.state

import android.graphics.Bitmap
import android.net.Uri
import com.example.restaurantapp.model.data.ALL_DAY_SESSION
import com.example.restaurantapp.model.data.RestaurantSession

data class MenuDetailsUiState(
    val name: String = "",
    val description: String = "",
    val ingredients: String = "",
    val category: String = "",
    // Empty = not specified: the field is left out of the request
    // (server uses ALL_DAY on add, keeps the current value on update).
    val sessions: Set<String> = setOf(ALL_DAY_SESSION),
    /** Sessions the item was saved with: still offered if they were turned off since. */
    val savedSessions: Set<String> = emptySet(),
    /** The restaurant's sessions, on and off. */
    val restaurantSessions: List<RestaurantSession> = emptyList(),
    val isLoadingSessions: Boolean = false,
    val sessionsError: String? = null,
    val quantity: Int = 0,
    val price: Double = 0.0,
    val isItemAvailable: Boolean = true,
    val isVeg: Boolean = true,
    val isHalfPlateEnabled: Boolean = false,
    val halfPlateQuantity: Int = 0,
    val halfPlatePrice: Double = 0.0,
    val halfPlateDescription: String = "",
    val menuType : String = "",
    val imageUri: Uri? = null,
    val imageBitmap: Bitmap? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val error: String? = null
)