package com.example.adminapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.adminapp.ui.screens.AdminScreen
import com.example.adminapp.ui.screens.FacilitiesAndAmenitiesScreen
import com.example.adminapp.ui.screens.HomeScreen
import com.example.adminapp.ui.screens.LicenceUploadScreen
import com.example.adminapp.ui.screens.LoginScreen
import com.example.adminapp.ui.screens.MapPickerScreen
import com.example.adminapp.ui.screens.MenuDetailsScreen
import com.example.adminapp.ui.screens.MenuHomeScreen
import com.example.adminapp.ui.screens.MenuQualityCheckScreen
import com.example.adminapp.ui.screens.OverViewScreen
import com.example.adminapp.ui.screens.OwnerDetailsScreen
import com.example.adminapp.ui.screens.RestaurantDetailsScreen
import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.viewmodel.FacilitiesViewModel
import com.example.adminapp.viewmodel.HomeViewModel
import com.example.adminapp.viewmodel.LicenceUploadViewModel
import com.example.adminapp.viewmodel.LoginViewModel
import com.example.adminapp.viewmodel.MenuDetailsViewModel
import com.example.adminapp.viewmodel.MenuHomeViewModel
import com.example.adminapp.viewmodel.MenuQualityCheckViewModel
import com.example.adminapp.viewmodel.OverviewViewModel
import com.example.adminapp.viewmodel.RestaurantDetailsViewModel
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.adminapp.ui.screens.CreateAdminScreen
import com.example.adminapp.ui.screens.CreateManagerScreen
import com.example.adminapp.viewmodel.AdminViewModel
import com.example.adminapp.viewmodel.CreateAdminViewModel
import com.example.adminapp.viewmodel.CreateManagerViewModel
import com.example.adminapp.ui.screens.RestaurantTimingsScreen
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.RestaurantTimingsViewModel

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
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

        // MAIN ROOT (holds Home and all screens needing shared HomeViewModel)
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

                val navBackStackEntry = navController.currentBackStackEntryAsState().value
                val shouldRefreshHomeScreen = navBackStackEntry?.destination?.route == Screen.Home.route

                // Load master data only once per ViewModel
                LaunchedEffect(Unit) {
                    viewModel.loadMasterDataIfNeeded()
                }
                LaunchedEffect(shouldRefreshHomeScreen) {
                    if (shouldRefreshHomeScreen && state.isMasterDataLoaded) {
                        viewModel.loadBusinesses(viewModel.selectedRegion, "RESTRAUNT")
                    }
                }

                HomeScreen(navController, viewModel)
            }
        }
            composable(
                route = Screen.Overview.route,
                arguments = listOf(
                    navArgument("businessId") { type = NavType.StringType },
                    navArgument("source") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
                val sourceStr = backStackEntry.arguments?.getString("source") ?: "FACILITIES_SCREEN"
                val source = OverviewSource.valueOf(sourceStr)

                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("mainRoot")
                }
                //val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)
                val viewModel: OverviewViewModel = hiltViewModel()

                OverViewScreen(
                    navController = navController,
                    viewModel = viewModel,
                  //  homeViewModel = homeViewModel,
                    businessId = businessId,
                    source = source
                )
            }

            composable(
                route = Screen.MenuQualityCheck.route,
                arguments = listOf(navArgument("businessId") { type = NavType.StringType })
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
                val viewModel: MenuQualityCheckViewModel = hiltViewModel()

                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("mainRoot")
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)

                MenuQualityCheckScreen(
                    navController = navController,
                    businessId = businessId,
                    viewModel = viewModel
                   // homeViewModel = homeViewModel
                )
            }

            composable(
                route = Screen.FacilitiesAmenities.route,
                arguments = listOf(navArgument("businessId") { type = NavType.StringType })
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""

                // You can now safely access HomeViewModel here if needed
                val parentEntry = remember(backStackEntry) {
                    navController.getBackStackEntry("mainRoot")
                }
                val homeViewModel: HomeViewModel = hiltViewModel(parentEntry)

                val viewModel: FacilitiesViewModel = hiltViewModel()

                FacilitiesAndAmenitiesScreen(
                    navController = navController,
                    viewModel = viewModel,
                    businessId = businessId
                   // homeViewModel = homeViewModel // Optional if needed
                )
            }
            // Menu sessions + weekly off: a create-restaurant step, and an edit screen from Profile.
            composable(
                route = Screen.RestaurantTimings.route,
                arguments = listOf(
                    navArgument("businessId") { type = NavType.StringType },
                    navArgument("mode") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
                val mode = TimingsScreenMode.valueOf(
                    backStackEntry.arguments?.getString("mode") ?: TimingsScreenMode.ONBOARDING.name
                )
                val viewModel: RestaurantTimingsViewModel = hiltViewModel()

                RestaurantTimingsScreen(
                    navController = navController,
                    viewModel = viewModel,
                    businessId = businessId,
                    mode = mode
                )
            }
        //}

        // OTHER SCREENS
        navigation(
            startDestination = Screen.RestaurantDetails.route,
            route = "restaurantRoot"
        ) {
            composable(Screen.RestaurantDetails.route) {
                val parentEntry = remember(it) {
                    navController.getBackStackEntry("restaurantRoot")
                }
                val viewModel: RestaurantDetailsViewModel = hiltViewModel(parentEntry)
                RestaurantDetailsScreen(navController, viewModel)
            }

            composable(Screen.MapPicker.route) {
                val parentEntry = remember(it) {
                    navController.getBackStackEntry("restaurantRoot")
                }
                val viewModel: RestaurantDetailsViewModel = hiltViewModel(parentEntry)
                MapPickerScreen(
                    navController = navController,
                    onLocationSelected = { latLng, address ->
                        viewModel.setSelectedLocation(latLng, address)
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Screen.OwnerDetails.route) {
            val parentEntry = remember(it) {
                navController.getBackStackEntry("restaurantRoot")
            }
            val viewModel: RestaurantDetailsViewModel = hiltViewModel(parentEntry)
            OwnerDetailsScreen(navController, viewModel)
        }

        composable(
            route = Screen.LicenceUpload.route,
            arguments = listOf(navArgument("businessId") { type = NavType.StringType })
        ) { backStackEntry ->
            val viewModel: LicenceUploadViewModel = hiltViewModel()
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            LicenceUploadScreen(navController, viewModel, businessId)
        }

        composable(
            route = Screen.MenuHome.route,
            arguments = listOf(
                navArgument("businessId") { type = NavType.StringType },
                navArgument("onboarded") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val viewModel: MenuHomeViewModel = hiltViewModel()
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            val isOnboarded = backStackEntry.arguments?.getBoolean("onboarded") ?: false
            MenuHomeScreen(navController, viewModel, businessId, isOnboarded)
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

        composable(Screen.Admin.route) {
            val viewModel: AdminViewModel = hiltViewModel()
            AdminScreen(navController, viewModel)
        }

        composable(Screen.AdminCreate.route) {
            val viewModel: CreateAdminViewModel = hiltViewModel()
            CreateAdminScreen(navController, viewModel)
        }
        composable(
            route = Screen.ManagerCreate.route,
            arguments = listOf(navArgument("businessId") { type = NavType.StringType })
        ) { backStackEntry ->
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            val viewModel: CreateManagerViewModel = hiltViewModel()

            CreateManagerScreen(
                navController = navController,
                viewModel = viewModel,
                businessId = businessId
            )
        }
    }
}
