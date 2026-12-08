package com.example.restaurantapp.navigation

import com.example.restaurantapp.utils.enums.MenuScreenMode


sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Profile : Screen("profile/{businessId}") {
        fun createRoute(businessId: String?) = "profile/$businessId"
    }
    object MenuHome : Screen("menu_home/{businessId}?readonly={readonly}") {
        fun createRoute(businessId: String, readonly: Boolean = false): String {
            return "menu_home/$businessId?readonly=$readonly"
        }
    }
    object MenuDetails : Screen("menu_details/{businessId}/{mode}?menuItemId={menuItemId}") {
        fun createRoute(businessId: String, mode: MenuScreenMode, menuItemId: String? = null): String {
            return if (menuItemId != null) {
                "menu_details/$businessId/${mode.name}?menuItemId=$menuItemId"
            } else {
                "menu_details/$businessId/${mode.name}"
            }
        }
    }
    object Billing : Screen("billing")
    object RestaurantTimings : Screen("restaurant_timings/{businessId}") {
        fun createRoute(businessId: String) = "restaurant_timings/$businessId"
    }
}