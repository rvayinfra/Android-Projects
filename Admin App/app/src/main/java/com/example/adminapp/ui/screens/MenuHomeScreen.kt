package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PeopleOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.adminapp.components.AddPill
import com.example.adminapp.components.BottomActionBar
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandHeader
import com.example.adminapp.components.EmptyMessageBlock
import com.example.adminapp.components.HomeBottomBar
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.MenuItemList
import com.example.adminapp.components.MenuItemMark
import com.example.adminapp.components.OutlinedPill
import com.example.adminapp.components.PageHeading
import com.example.adminapp.model.data.BottomNavItem
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.screens.bottomTabs.ManagerTabContent
import com.example.adminapp.ui.screens.bottomTabs.ProfileTabContent
import com.example.adminapp.ui.state.MenuUiState
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.IMenuHomeViewModel
import com.example.adminapp.viewmodel.ManagerViewModel
import com.example.adminapp.viewmodel.ProfileViewModel

/** An approved or onboarded restaurant: its menu, managers and profile. */
@Composable
fun MenuHomeScreen(
    navController: NavController,
    viewModel: IMenuHomeViewModel,
    businessId: String,
    restaurantName: String,
    isOnboarded: Boolean
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    // Also runs when coming back from adding or editing an item.
    LaunchedEffect(businessId) {
        viewModel.fetchMenuList(businessId)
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

    val openTimings = { mode: TimingsScreenMode ->
        navController.navigate(Screen.RestaurantTimings.createRoute(businessId, mode))
    }
    val addItem = {
        navController.navigate(Screen.MenuDetails.createRoute(businessId, MenuScreenMode.ADD))
    }

    Scaffold(
        containerColor = Color.White,
        // The headers and the bottom bar keep clear of the system bars themselves.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            when (state.selectedBottomIndex) {
                0 -> BrandHeader(onBack = { navController.popBackStack() })
                else -> HomeTopBar(
                    title = if (state.selectedBottomIndex == 1) "Managers" else "Profile",
                    showBackButton = true,
                    onBackClick = { navController.popBackStack() }
                )
            }
        },
        bottomBar = {
            Column {
                if (state.selectedBottomIndex == 0) {
                    MenuActions(
                        state = state,
                        isOnboarded = isOnboarded,
                        onStartMenu = { openTimings(TimingsScreenMode.ADD_ITEMS) },
                        onAddItem = addItem,
                        onSubmit = {
                            viewModel.submitForReview(businessId)
                            Toast.makeText(context, "Submitted for review", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        }
                    )
                }
                HomeBottomBar(
                    items = listOf(
                        BottomNavItem("Menu", Icons.Rounded.Restaurant, "menu"),
                        BottomNavItem("Managers", Icons.Rounded.PeopleOutline, "managers"),
                        BottomNavItem("Profile", Icons.Rounded.PersonOutline, "profile")
                    ),
                    selectedIndex = state.selectedBottomIndex,
                    onItemSelected = { viewModel.onBottomNavSelected(it) }
                )
            }
        },
        floatingActionButton = {
            if (state.selectedBottomIndex == 1) {
                AddPill(
                    text = "Manager",
                    onClick = { navController.navigate(Screen.ManagerCreate.createRoute(businessId)) }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
        ) {
            when (state.selectedBottomIndex) {
                0 -> if (state.menuItems.isEmpty()) {
                    EmptyMenu(state = state, restaurantName = restaurantName)
                } else {
                    MenuItemList(
                        heading = "Menu Items",
                        subtitle = restaurantName,
                        state = state,
                        onLoadImage = {
                            viewModel.downloadAndCacheMenuImage(
                                it.id, it.images.lastOrNull()?.id, businessId
                            )
                        },
                        markFor = { MenuItemMark.EDIT },
                        onItemClick = {
                            navController.navigate(
                                Screen.MenuDetails.createRoute(
                                    businessId, MenuScreenMode.VIEW_EDIT, it.id
                                )
                            )
                        },
                        headingAction = {
                            OutlinedPill(
                                text = "Menu Timings",
                                icon = Icons.Outlined.Edit,
                                onClick = { openTimings(TimingsScreenMode.EDIT) }
                            )
                        }
                    )
                }

                1 -> {
                    val managerViewModel: ManagerViewModel = hiltViewModel()
                    ManagerTabContent(navController = navController, viewModel = managerViewModel, businessId = businessId)
                }

                2 -> {
                    val profileViewModel: ProfileViewModel = hiltViewModel()
                    ProfileTabContent(
                        businessId = businessId,
                        viewModel = profileViewModel,
                        onEditTimings = { openTimings(TimingsScreenMode.EDIT) }
                    )
                }
            }
        }
    }
}

/** "+ Menu" while there are no items; then "Add Item", with "Submit" until the restaurant is onboarded. */
@Composable
private fun MenuActions(
    state: MenuUiState,
    isOnboarded: Boolean,
    onStartMenu: () -> Unit,
    onAddItem: () -> Unit,
    onSubmit: () -> Unit
) {
    when {
        state.menuItems.isEmpty() -> if (state.isLoaded) {
            Box(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
                BrandButton(
                    text = "Menu",
                    onClick = onStartMenu,
                    leadingIcon = Icons.Rounded.Add,
                    showArrow = false
                )
            }
        }

        isOnboarded -> BottomActionBar(aboveMenu = true) {
            BrandButton(
                text = "Add Item",
                onClick = onAddItem,
                leadingIcon = Icons.Rounded.Add,
                showArrow = false
            )
        }

        else -> BottomActionBar(aboveMenu = true) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedPill(
                    text = "Add Item",
                    onClick = onAddItem,
                    icon = Icons.Rounded.Add,
                    large = true,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.weight(1f)) {
                    BrandButton(text = "Submit", onClick = onSubmit, showArrow = false)
                }
            }
        }
    }
}

@Composable
private fun EmptyMenu(state: MenuUiState, restaurantName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PageHeading(heading = "Menu", subtitle = restaurantName)
        MenuLoadState(state) {
            EmptyMessageBlock(
                icon = Icons.Rounded.Restaurant,
                heading = "No Menu Items Yet",
                message = "Start Adding Items",
                modifier = Modifier.padding(top = 136.dp)
            )
        }
    }
}

/** For a screen without items to show: the error, a spinner, or [empty] once loaded. */
@Composable
internal fun MenuLoadState(state: MenuUiState, empty: @Composable () -> Unit) {
    when {
        state.error != null -> Text(
            text = state.error,
            style = ErrorText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 136.dp)
        )

        state.isLoaded -> empty()

        else -> CircularProgressIndicator(
            color = BrandAmber,
            modifier = Modifier.padding(top = 136.dp)
        )
    }
}
