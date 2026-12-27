package com.example.adminapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.adminapp.components.BottomNavBar
import com.example.adminapp.components.FloatingAddButton
import com.example.adminapp.model.data.BottomNavItem
import com.example.adminapp.viewmodel.MenuHomeViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.MenuItemCard
import com.example.adminapp.components.MenuListContent
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.screens.bottomTabs.AdminTabContent
import com.example.adminapp.ui.screens.bottomTabs.ManagerTabContent
import com.example.adminapp.ui.screens.bottomTabs.ProfileTabContent
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.ui.theme.appThemeColor
import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.AdminViewModel
import com.example.adminapp.viewmodel.IMenuHomeViewModel
import com.example.adminapp.viewmodel.ManagerViewModel
import com.example.adminapp.viewmodel.ProfileViewModel

@Composable
fun MenuHomeScreen(
    navController: NavController,
    viewModel: IMenuHomeViewModel,
    businessId: String,
    isOnboarded: Boolean
) {
    val state by viewModel.uiState.collectAsState()

    val shouldRefresh by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("shouldRefresh", false)
        ?.collectAsState() ?: remember { mutableStateOf(false) }

    val refreshImageItemIdState = navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("refreshImageForItem", null as String?)
        ?.collectAsState()

    val refreshImageItemId = refreshImageItemIdState?.value

    // Initial fetch when screen loads
    LaunchedEffect(key1 = businessId) {
        viewModel.fetchMenuList(businessId)
    }

    // Full refresh
    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            viewModel.clearImageCache()
            viewModel.fetchMenuList(businessId)
            navController.currentBackStackEntry?.savedStateHandle?.set("shouldRefresh", false)
        }
    }

    LaunchedEffect(state.menuItems) {
        state.menuItems.forEach { item ->
            val imageId = item.images.lastOrNull()?.id
            viewModel.downloadAndCacheMenuImage(item.id, imageId, businessId)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onBottomNavSelected(0)
    }

    val navBackStackEntry = navController.currentBackStackEntryAsState().value
    val savedStateHandle = navBackStackEntry?.savedStateHandle
    val navigateToManagerTab = savedStateHandle?.get<Boolean>("navigate_to_manager_tab") == true
    LaunchedEffect(navigateToManagerTab) {
        if (navigateToManagerTab) {
            viewModel.onBottomNavSelected(1) // Select Admin tab
            savedStateHandle.set("navigate_to_manager_tab", false)
        }
    }

    Scaffold(
        topBar = {
            val topBarTitle = when (state.selectedBottomIndex) {
                0 -> "Menu"
                1 -> "Managers"
                2 -> "Profile"
                else -> ""
            }

            HomeTopBar(
                title = topBarTitle,
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            BottomNavBar(
                items = listOf(
                    BottomNavItem("Menu", Icons.Default.RestaurantMenu, "menu"),
                    BottomNavItem("Managers", Icons.Default.Person, "managers"),
                    BottomNavItem("Profile", Icons.Default.Accessibility, "profile")
                ),
                selectedIndex = state.selectedBottomIndex,
                onItemSelected = { viewModel.onBottomNavSelected(it) }
            )
        },
        floatingActionButton = {
                when (state.selectedBottomIndex) {
                    0 -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(bottom = 56.dp) // above bottom bar
                        ) {
                            FloatingAddButton(
                                text = "+Menu",
                                onClick = {
                                    navController.navigate(
                                        Screen.MenuDetails.createRoute(
                                            businessId,
                                            MenuScreenMode.ADD
                                        )
                                    )
                                }
                            )
                            // Onboarded restaurants are already approved.
                            if (!isOnboarded) {
                                FloatingAddButton(
                                    text = "Approve",
                                    icon = Icons.Default.ArrowOutward,
                                    isEnabled = state.menuItems.isNotEmpty(),
                                    onClick = {
                                        navController.navigate(
                                            Screen.MenuQualityCheck.createRoute(
                                                businessId
                                            )
                                        )
                                    },
                                    containerColor = if (state.menuItems.isNotEmpty()) appThemeColor else Color.LightGray,
                                    textColor = if (state.menuItems.isNotEmpty()) Color.Black else Color.DarkGray
                                )
                            }
                        }
                    }

                    1 -> FloatingAddButton(
                        text = "+ Manager",
                        onClick = {
                            navController.navigate(Screen.ManagerCreate.createRoute(
                                businessId
                            ))
                        }
                    )
                }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(VeryLightGrey)
        ) {
            when (state.selectedBottomIndex) {
                0 -> MenuListContent(
                    navController = navController,
                    viewModel = viewModel,
                    state = state,
                    businessId = businessId
                )

                1 -> {
                    val managerViewModel: ManagerViewModel = hiltViewModel()
                    ManagerTabContent(navController = navController, viewModel = managerViewModel, businessId = businessId)
                }

                2 -> {
                    val profileViewModel: ProfileViewModel = hiltViewModel()
                    ProfileTabContent(
                        businessId = businessId,
                        viewModel = profileViewModel,
                        onEditTimings = {
                            navController.navigate(
                                Screen.RestaurantTimings.createRoute(businessId, TimingsScreenMode.EDIT)
                            )
                        }
                    )
                }
            }
        }
    }
}