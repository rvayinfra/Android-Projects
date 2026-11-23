package com.example.adminapp.ui.state

import android.graphics.Bitmap
import com.example.adminapp.model.data.MenuItem

data class MenuUiState(
    val selectedBottomIndex: Int = 0,
    val menuItems: List<MenuItem> = emptyList(),
    val imageMap: Map<String, Bitmap> = emptyMap()
)