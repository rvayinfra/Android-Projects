package com.example.mapapplication.ui.activities.jetpackUI.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mapapplication.factory.MainViewModelFactory
import com.example.mapapplication.repositories.MainRepository
import com.example.mapapplication.ui.activities.jetpackUI.screens.CartScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.CouponScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.HomeScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.OrdersScreen
import com.example.mapapplication.ui.activities.jetpackUI.screens.SearchScreen
import com.example.mapapplication.viewmodel.OrdersViewModel1
import com.example.mapapplication.viewmodel.RestaurantViewModel

@Composable
fun NavGraph(businessId: String,restaurantName : String, navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val mainRepository = remember { MainRepository(context) }
    val viewModelFactory = remember { MainViewModelFactory(mainRepository, context) }
    val viewModel: RestaurantViewModel = viewModel(factory = viewModelFactory)
    NavHost(navController, startDestination = "home") {
        composable("home") { HomeScreen(businessId = businessId, restaurantNameParam = restaurantName, navController = navController, viewModel = viewModel) }
        composable("search") { SearchScreen(viewModel = viewModel,navController = navController) }
        composable("cart") { CartScreen(viewModel = viewModel, navController = navController) }
        composable("coupon") { CouponScreen(viewModel = viewModel, navController = navController) }
      /*  composable("orders") {
            val ordersViewModel: OrdersViewModel1 = viewModel(factory = viewModelFactory)

            OrdersScreen(
                viewModel = ordersViewModel,
                onBack = { navController.popBackStack() }
            )
        }*/
    }
}