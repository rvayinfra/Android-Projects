package com.example.restaurantapp.ui.state

import android.graphics.Bitmap
import com.example.restaurantapp.model.data.MenuItem

data class MenuUiState(
    val selectedBottomIndex: Int = 0,
    val menuItems: List<MenuItem> = emptyList(),
    val imageMap: Map<String, Bitmap> = emptyMap()
)