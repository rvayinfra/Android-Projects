package com.example.restaurantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.restaurantapp.components.FloatingAddButton
import com.example.restaurantapp.components.HomeTopBar
import com.example.restaurantapp.components.MenuItemCard
import com.example.restaurantapp.navigation.Screen
import com.example.restaurantapp.ui.theme.VeryLightGrey
import com.example.restaurantapp.utils.enums.MenuScreenMode
import com.example.restaurantapp.viewmodel.IMenuHomeViewModel

@Composable
fun MenuHomeScreen(
    navController: NavController,
    viewModel: IMenuHomeViewModel,
    businessId: String,
    isReadOnly: Boolean
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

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
        floatingActionButton = {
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
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(VeryLightGrey)
        ) {
            if (state.menuItems.isEmpty()) {
                Text("Start Adding Items", color = Color.Gray)
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(state.menuItems) { menuItem ->
                        val menuId = menuItem.id
                        val imageId = menuItem.images.lastOrNull()?.id
                        val imageBitmap = state.imageMap[menuId]

                        LaunchedEffect(menuId, imageId,imageBitmap) {
                            if (imageBitmap == null) {
                                viewModel.downloadAndCacheMenuImage(menuId, imageId, businessId)
                            }
                        }

                        MenuItemCard(
                            menuItem = menuItem,
                            imageBitmap = imageBitmap
                        ) {
                            navController.navigate(
                                Screen.MenuDetails.createRoute(
                                    businessId = businessId,
                                    mode = MenuScreenMode.VIEW_EDIT,
                                    menuItemId = menuItem.id
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}