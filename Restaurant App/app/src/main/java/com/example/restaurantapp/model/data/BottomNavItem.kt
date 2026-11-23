package com.example.restaurantapp.model.data

import androidx.compose.ui.graphics.vector.ImageVector

/*
data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)*/


data class BottomNavItem(
    val label: String,
    val icon: ImageVector? = null,
    val route: String
)
