package com.example.restaurantapp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.restaurantapp.ui.screens.HomeScreen
import com.example.restaurantapp.ui.screens.LoginScreen
import com.example.restaurantapp.ui.screens.MenuDetailsScreen
import com.example.restaurantapp.ui.screens.MenuHomeScreen
import com.example.restaurantapp.ui.screens.BillingScreen
import com.example.restaurantapp.ui.screens.ProfileScreen
import com.example.restaurantapp.ui.screens.RestaurantTimingsScreen
import com.example.restaurantapp.viewmodel.RestaurantTimingsViewModel
import com.example.restaurantapp.utils.Session
import com.example.restaurantapp.utils.enums.MenuScreenMode
import com.example.restaurantapp.viewmodel.HomeViewModel
import com.example.restaurantapp.viewmodel.LoginViewModel
import com.example.restaurantapp.viewmodel.MenuDetailsViewModel
import com.example.restaurantapp.viewmodel.MenuHomeViewModel
import com.example.restaurantapp.viewmodel.ProfileViewModel

/** Space taken by the system bars, from MainActivity. */
val LocalScreenPadding = compositionLocalOf { PaddingValues() }

/** A screen that stays clear of the system bars. */
private fun NavGraphBuilder.paddedComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable (NavBackStackEntry) -> Unit
) = composable(route, arguments) { entry ->
    Box(modifier = Modifier.padding(LocalScreenPadding.current)) {
        content(entry)
    }
}

@Composable
fun AppNavGraph(navController: NavHostController) {

    LaunchedEffect(navController) {
        Session.expired.collect {
            if (navController.currentDestination?.route != Screen.Login.route) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        paddedComposable(Screen.Login.route) {
            val viewModel: LoginViewModel = hiltViewModel()
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("mainRoot") {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }

        // ✅ NESTED GRAPH (not NavHost)
        navigation(
            startDestination = Screen.Home.route,
            route = "mainRoot"
        ) {
            // Fills the screen behind the system bars, with its own header and bottom menu.
            composable(Screen.Home.route) {
                HomeScreen(navController)
            }

            paddedComposable(Screen.MenuHome.route) { backStackEntry ->
                val viewModel: MenuHomeViewModel = hiltViewModel()
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
                val readOnly = backStackEntry.arguments?.getBoolean("readonly") ?: false

                MainScaffold(navController) {
                    MenuHomeScreen(navController, viewModel, businessId, readOnly)
                }
            }

            paddedComposable(
                route = Screen.MenuDetails.route,
                arguments = listOf(
                    navArgument("businessId") { type = NavType.StringType },
                    navArgument("mode") { type = NavType.StringType },
                    navArgument("menuItemId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId")!!
                val mode = MenuScreenMode.valueOf(backStackEntry.arguments?.getString("mode")!!)
                val menuItemId = backStackEntry.arguments?.getString("menuItemId")

                val sharedMenuHomeViewModel: MenuHomeViewModel =
                    hiltViewModel(navController.previousBackStackEntry!!)
                val menuDetailsViewModel: MenuDetailsViewModel = hiltViewModel()

                MenuDetailsScreen(
                    navController = navController,
                    viewModel = menuDetailsViewModel,
                    businessId = businessId,
                    mode = mode,
                    menuItemId = menuItemId,
                    allMenuItems = sharedMenuHomeViewModel.uiState.value.menuItems
                )
            }

            paddedComposable(Screen.Billing.route) {
                MainScaffold(navController) {
                    BillingScreen(navController)
                }
            }

            // Profile: timings & availability + business details.
            paddedComposable(
                route = Screen.Profile.route,
                arguments = listOf(navArgument("businessId") { type = NavType.StringType })
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
                val profileViewModel: ProfileViewModel = hiltViewModel()
                val timingsViewModel: RestaurantTimingsViewModel = hiltViewModel()

                MainScaffold(navController) {
                    ProfileScreen(navController, businessId, profileViewModel, timingsViewModel)
                }
            }

            // Edit menu sessions + weekly off (opened from Profile).
            paddedComposable(
                route = Screen.RestaurantTimings.route,
                arguments = listOf(navArgument("businessId") { type = NavType.StringType })
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
                val viewModel: RestaurantTimingsViewModel = hiltViewModel()

                RestaurantTimingsScreen(
                    navController = navController,
                    viewModel = viewModel,
                    businessId = businessId
                )
            }
        }
    }


/*@Composable
fun AppNavGraph(navController: NavHostController) {


    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = hiltViewModel()
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("mainRoot") {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }

        composable("mainRoot") {
            MainScaffold(navController)
        }
    }*/


    /*NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // LOGIN
        composable(Screen.Login.route) {
            val viewModel: LoginViewModel = hiltViewModel()
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("mainRoot") {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }

        navigation(
            startDestination = Screen.Home.route,
            route = "mainRoot"
        ) {
            composable(Screen.Home.route) { entry ->
                val parentEntry = remember(entry) {
                    navController.getBackStackEntry("mainRoot")
                }
                val viewModel: HomeViewModel = hiltViewModel(parentEntry)
                val state by viewModel.uiState.collectAsState()

                LaunchedEffect(Unit) {
                    viewModel.loadMasterDataIfNeeded()
                }

                HomeScreen(navController, viewModel)
            }
        }
        composable(
            route = Screen.Profile.route,
            arguments = listOf(navArgument("businessId") { type = NavType.StringType })
        ) { backStackEntry ->
            val viewModel: ProfileViewModel = hiltViewModel()
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            ProfileScreen(navController, businessId, viewModel)
        }

        composable(
            route = Screen.MenuHome.route,
            arguments = listOf(
                navArgument("businessId") { type = NavType.StringType },
                navArgument("readonly") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val viewModel: MenuHomeViewModel = hiltViewModel()
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            val isReadOnly = backStackEntry.arguments?.getBoolean("readonly") ?: false
            MenuHomeScreen(navController, viewModel, businessId, isReadOnly)
        }

        composable(
            route = Screen.MenuDetails.route,
            arguments = listOf(
                navArgument("businessId") { type = NavType.StringType },
                navArgument("mode") { type = NavType.StringType },
                navArgument("menuItemId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val businessId = backStackEntry.arguments?.getString("businessId")!!
            val mode = MenuScreenMode.valueOf(backStackEntry.arguments?.getString("mode")!!)
            val menuItemId = backStackEntry.arguments?.getString("menuItemId")

            val sharedMenuHomeViewModel: MenuHomeViewModel =
                hiltViewModel(navController.previousBackStackEntry!!)
            val menuDetailsViewModel: MenuDetailsViewModel = hiltViewModel()

            MenuDetailsScreen(
                navController = navController,
                viewModel = menuDetailsViewModel,
                businessId = businessId,
                mode = mode,
                menuItemId = menuItemId,
                allMenuItems = sharedMenuHomeViewModel.uiState.value.menuItems
            )
        }

        composable(Screen.Billing.route) {
            BillingScreen(navController)
        }

    }*/
}

