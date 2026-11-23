package com.example.restaurantapp.ui.state

import android.graphics.Bitmap
import android.net.Uri

data class MenuDetailsUiState(
    val name: String = "",
    val description: String = "",
    val ingredients: String = "",
    val category: String = "",
    val subCategory: String = "",
    val itemType: String = "",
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
    val error: String? = null
)