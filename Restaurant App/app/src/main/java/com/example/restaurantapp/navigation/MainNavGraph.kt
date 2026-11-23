package com.example.restaurantapp.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.restaurantapp.ui.screens.BillingScreen
import com.example.restaurantapp.ui.screens.HomeScreen
import com.example.restaurantapp.ui.screens.MenuHomeScreen
import com.example.restaurantapp.viewmodel.MenuHomeViewModel

@Composable
fun MainNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController)
        }

        composable(Screen.Billing.route) {
            BillingScreen(navController)
        }

        composable(Screen.MenuHome.route) { backStackEntry ->
            val viewModel: MenuHomeViewModel = hiltViewModel()
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            val readOnly = backStackEntry.arguments?.getBoolean("readonly") ?: false

            MenuHomeScreen(navController, viewModel, businessId, readOnly)
        }
    }
}