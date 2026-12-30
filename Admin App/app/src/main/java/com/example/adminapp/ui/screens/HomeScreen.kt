package com.example.adminapp.ui.screens

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PeopleOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.AddPill
import com.example.adminapp.components.HomeBottomBar
import com.example.adminapp.components.HomeHeader
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.model.data.BottomNavItem
import com.example.adminapp.model.data.Restaurant
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.screens.bottomTabs.AdminTabContent
import com.example.adminapp.ui.screens.bottomTabs.RestaurantListTabContent
import com.example.adminapp.ui.state.HomeUiState
import com.example.adminapp.ui.theme.appThemeColor
import com.example.adminapp.utils.enums.HomeTab
import com.example.adminapp.utils.enums.RestaurantStatus
import com.example.adminapp.viewmodel.AdminViewModel
import com.example.adminapp.viewmodel.IHomeViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: IHomeViewModel
) {

    val activity = LocalContext.current as? Activity
    val state by viewModel.uiState.collectAsState()
    val imageMap = state.imageMap

    val isRefreshing = state.isLoading
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            viewModel.loadBusinesses(state.selectedRegion, "RESTRAUNT")
        }
    )

    val navBackStackEntry = navController.currentBackStackEntryAsState().value
    val savedStateHandle = navBackStackEntry?.savedStateHandle

    val navigateToAdminTab = savedStateHandle?.get<Boolean>("navigate_to_admin_tab") == true

    LaunchedEffect(navigateToAdminTab) {
        if (navigateToAdminTab) {
            viewModel.onBottomNavSelected(1) // Select Admin tab
            savedStateHandle.set("navigate_to_admin_tab", false)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.onBottomNavSelected(0)
    }

    Scaffold(
        containerColor = Color.White,
        // The header and bottom bar keep clear of the system bars themselves.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            when (state.selectedBottomIndex) {
                0 -> HomeHeader(
                    regions = state.availableRegions,
                    selectedRegion = state.selectedRegion,
                    onRegionSelected = viewModel::onRegionSelected,
                    selectedTab = state.selectedTab,
                    onTabSelected = viewModel::onTabSelected
                )

                1 -> {
                    HomeTopBar(
                        title = "Admins",
                        showBackButton = true,
                        onBackClick = { activity?.finish() }
                    )
                }

                else -> {
                    HomeTopBar(
                        title = "Other",
                        showBackButton = true,
                        onBackClick = { activity?.finish() }
                    )
                }
            }
        },
        floatingActionButton = {
            when (state.selectedBottomIndex) {
                0 -> AddPill(
                    text = "Restaurant",
                    onClick = { navController.navigate(Screen.RestaurantDetails.route) }
                )

                1 -> AddPill(
                    text = "Admin",
                    onClick = { navController.navigate(Screen.AdminCreate.route) }
                )

                else -> {}
            }
        },
        bottomBar = {
            HomeBottomBar(
                items = listOf(
                    BottomNavItem("Restaurants", Icons.Rounded.Restaurant, "home"),
                    BottomNavItem("Admin", Icons.Rounded.PeopleOutline, "admin"),
                    //BottomNavItem("Manager", Icons.Default.People, "manager"),
                    BottomNavItem("Profile", Icons.Rounded.PersonOutline, "profile")
                ),
                selectedIndex = state.selectedBottomIndex,
                onItemSelected = { viewModel.onBottomNavSelected(it) }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .pullRefresh(pullRefreshState)
                .fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
                .imePadding()
        ) {
            when (state.selectedBottomIndex) {
                0 -> {
                    RestaurantListTabContent(
                        state = state,
                        imageMap = imageMap,
                        viewModel = viewModel,
                        navController = navController
                    )
                }

                1 -> {
                    val adminViewModel: AdminViewModel = hiltViewModel()
                    AdminTabContent(
                        navController = navController,
                        viewModel = adminViewModel)
                }

                else -> {
                    Text("Other tab selected", modifier = Modifier.align(Alignment.Center))
                }
            }

            PullRefreshIndicator(
                refreshing = isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

fun skeletonRestaurant() : Restaurant{
    return Restaurant(
        id = "jhfhwj3444432432",
        name = "DemoRestaurant",
        location = "Mysore",
        rating = 4.6f,
        status = RestaurantStatus.APPROVED
    )
}
class PreviewIHomeViewModel() : IHomeViewModel{
    override val uiState: StateFlow<HomeUiState> =
        MutableStateFlow(HomeUiState(
            approved = listOf(skeletonRestaurant(),
                skeletonRestaurant()),
            isMasterDataLoaded = false
        ))
    override val availableRegions: List<String> =
        listOf()
    override val selectedRegion: String = "Karnataka"

    override fun onRegionSelected(region: String) {}

    override fun loadBusinesses(region: String, type: String) {}

    override fun onTabSelected(tab: HomeTab) {}

    override fun onBottomNavSelected(index: Int) {}
    override fun downloadAndCacheBusinessImage(businessId: String, imageId: String?, context: Context) {}
    override fun loadMasterDataIfNeeded() {}
    override fun loadMenuItemIds(businessId: String) {}
    override fun onSearchQueryChanged(query: String) {}
    override fun deleteRestaurant(businessId: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {}

}
@Preview
@Composable
fun PreviewHomeScreen() {
    val navController = rememberNavController()
    HomeScreen(navController = navController,
        viewModel = PreviewIHomeViewModel())
}
