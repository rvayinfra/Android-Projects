package com.example.adminapp.model.data

data class HomeScreenConfig(
    val tabConfigs: List<TabConfig>,
    val restaurants: List<Restaurant>,
    val bottomNavItems: List<BottomNavItem>,
    val selectedBottomIndex: Int = 0
)