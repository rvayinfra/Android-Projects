package com.example.adminapp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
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
import com.example.adminapp.components.SystemBarStyle
import com.example.adminapp.components.SystemBars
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
import com.example.adminapp.utils.Session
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
import com.example.adminapp.ui.screens.ProofreadMenuScreen
import com.example.adminapp.ui.screens.RestaurantTimingsScreen
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.RestaurantTimingsViewModel

/** System bar padding for the screens. Read inside each screen, so a change never rebuilds the graph. */
val LocalScreenPadding = compositionLocalOf { PaddingValues() }

/** Redesigned screens: they fill the screen and handle the system bars themselves. */
private val fullScreenRoutes = setOf(
    Screen.Login.route,
    Screen.RestaurantDetails.route,
    Screen.MapPicker.route,
    Screen.OwnerDetails.route,
    Screen.LicenceUpload.route,
    Screen.FacilitiesAmenities.route,
    Screen.Home.route,
    Screen.Overview.route,
    Screen.MenuHome.route,
    Screen.RestaurantTimings.route,
    Screen.MenuDetails.route,
    Screen.ProofreadMenu.route
)

/** Every screen not in [fullScreenRoutes] uses this, to keep clear of the system bars. */
private fun NavGraphBuilder.paddedComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable (NavBackStackEntry) -> Unit
) = composable(route, arguments) { entry ->
    val screenPadding = LocalScreenPadding.current
    Box(
        modifier = Modifier
            .padding(screenPadding)
            // Stops the screen's own Scaffold and top bar from adding the same space again.
            .consumeWindowInsets(screenPadding)
    ) {
        content(entry)
    }
}

/** Name of a restaurant in Home's lists. */
@Composable
private fun NavHostController.restaurantName(businessId: String): String {
    val homeEntry = remember(this) { getBackStackEntry("mainRoot") }
    val state by hiltViewModel<HomeViewModel>(homeEntry).uiState.collectAsState()
    return (state.approved + state.onboarded).firstOrNull { it.id == businessId }?.name.orEmpty()
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    if (currentRoute != null) {
        SystemBars(
            if (currentRoute in fullScreenRoutes) SystemBarStyle.FULL_SCREEN else SystemBarStyle.CLASSIC
        )
    }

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
        startDestination = startDestination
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

            paddedComposable(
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
            // Menu sessions + weekly off: the first step of adding a menu, and an edit screen.
            composable(
                route = Screen.RestaurantTimings.route,
                arguments = listOf(
                    navArgument("businessId") { type = NavType.StringType },
                    navArgument("mode") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
                val mode = TimingsScreenMode.valueOf(
                    backStackEntry.arguments?.getString("mode") ?: TimingsScreenMode.EDIT.name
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
            MenuHomeScreen(
                navController = navController,
                viewModel = viewModel,
                businessId = businessId,
                restaurantName = navController.restaurantName(businessId),
                isOnboarded = isOnboarded
            )
        }

        composable(
            route = Screen.ProofreadMenu.route,
            arguments = listOf(navArgument("businessId") { type = NavType.StringType })
        ) { backStackEntry ->
            val viewModel: MenuHomeViewModel = hiltViewModel()
            val businessId = backStackEntry.arguments?.getString("businessId") ?: ""
            ProofreadMenuScreen(
                navController = navController,
                viewModel = viewModel,
                businessId = businessId,
                restaurantName = navController.restaurantName(businessId)
            )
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

            // The menu this item was opened from.
            val menuEntry = remember(backStackEntry) {
                navController.getBackStackEntry(
                    if (mode == MenuScreenMode.PROOFREAD) Screen.ProofreadMenu.route
                    else Screen.MenuHome.route
                )
            }
            val menuViewModel: MenuHomeViewModel = hiltViewModel(menuEntry)
            val menuDetailsViewModel: MenuDetailsViewModel = hiltViewModel()

            MenuDetailsScreen(
                navController = navController,
                viewModel = menuDetailsViewModel,
                menuViewModel = menuViewModel,
                businessId = businessId,
                mode = mode,
                menuItemId = menuItemId
            )
        }

        paddedComposable(Screen.Admin.route) {
            val viewModel: AdminViewModel = hiltViewModel()
            AdminScreen(navController, viewModel)
        }

        paddedComposable(Screen.AdminCreate.route) {
            val viewModel: CreateAdminViewModel = hiltViewModel()
            CreateAdminScreen(navController, viewModel)
        }
        paddedComposable(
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
