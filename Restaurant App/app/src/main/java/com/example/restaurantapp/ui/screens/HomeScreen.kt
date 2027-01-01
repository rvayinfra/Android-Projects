package com.example.restaurantapp.ui.screens

import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.restaurantapp.components.EmptyMessageBlock
import com.example.restaurantapp.components.MainBottomBar
import com.example.restaurantapp.components.MainTab
import com.example.restaurantapp.components.OrderCard
import com.example.restaurantapp.components.OrderSearchField
import com.example.restaurantapp.components.OrderTab
import com.example.restaurantapp.components.OrdersHeader
import com.example.restaurantapp.navigation.Screen
import com.example.restaurantapp.ui.state.HomeUiState
import com.example.restaurantapp.ui.theme.BrandAmber
import com.example.restaurantapp.ui.theme.EmptyMessage
import com.example.restaurantapp.ui.theme.ErrorRed
import com.example.restaurantapp.ui.theme.appThemeColor
import com.example.restaurantapp.utils.Constants
import com.example.restaurantapp.utils.SharedPrefManager
import com.example.restaurantapp.viewmodel.HomeViewModel
import com.example.restaurantapp.viewmodel.IHomeViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: IHomeViewModel = hiltViewModel<HomeViewModel>()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val businessId = uiState.businessId
        ?: SharedPrefManager.getStringPreference(Constants.BUSINESS_ID)

    OrdersSystemBars()

    LaunchedEffect(Unit) {
        viewModel.onHomeEntered()
    }

    // Starts again once the business id is known, which is after the first login.
    DisposableEffect(businessId) {
        if (businessId != null) viewModel.startPollingNewOrders(businessId)
        onDispose { viewModel.stopPollingNewOrders() }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.stopAllEtaPolling() }
    }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onMessageShown()
        }
    }

    val firstLoad = !uiState.ordersLoadedOnce && (uiState.isLoading || uiState.ordersLoading)
    val isRefreshing = !firstLoad && (uiState.isLoading || uiState.ordersLoading)
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = viewModel::onHomeEntered
    )

    val selectedTab = OrderTab.entries.find { it.route == uiState.selectedStatusRoute } ?: OrderTab.NEW

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            OrdersHeader(
                restaurantName = uiState.restaurantName.ifBlank {
                    uiState.orders.firstNotNullOfOrNull { it.businessName }.orEmpty()
                },
                selectedTab = selectedTab,
                badgeCount = { tab ->
                    tab.badgeStatus?.let { status ->
                        uiState.orders.count { it.orderStatus.equals(status, ignoreCase = true) }
                    } ?: 0
                },
                onTabSelected = { viewModel.onFilterStatusChange(it.route) }
            )
        },
        bottomBar = {
            MainBottomBar(
                selectedTab = MainTab.ORDERS,
                onTabSelected = { tab ->
                    val route = when (tab) {
                        MainTab.ORDERS -> null
                        MainTab.MENU -> Screen.MenuHome.createRoute(businessId.orEmpty())
                        MainTab.BILLING -> Screen.Billing.route
                        MainTab.PROFILE -> Screen.Profile.createRoute(businessId.orEmpty())
                    }
                    if (route != null) navController.navigate(route) { launchSingleTop = true }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                // The keyboard covers the bottom menu, so only the rest of its height is added.
                .consumeWindowInsets(padding)
                .imePadding()
        ) {
            if (selectedTab == OrderTab.READY) {
                OrderSearchField(
                    query = uiState.searchQuery,
                    onQueryChange = viewModel::onSearchChange,
                    keyboardType = if (uiState.orders.all { order ->
                            order.orderId.orEmpty().all { it.isDigit() }
                        }) KeyboardType.Number else KeyboardType.Ascii,
                    modifier = Modifier.padding(start = 12.dp, top = 16.dp, end = 12.dp)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .pullRefresh(pullRefreshState)
            ) {
                if (firstLoad) {
                    CircularProgressIndicator(
                        color = BrandAmber,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    // Each tab keeps its own scroll position.
                    key(selectedTab) { OrdersList(uiState, selectedTab, viewModel) }
                }
                PullRefreshIndicator(
                    refreshing = isRefreshing,
                    state = pullRefreshState,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

/** The cards, or a message in their place. Always a list, so pulling down to refresh works. */
@Composable
private fun OrdersList(uiState: HomeUiState, tab: OrderTab, viewModel: IHomeViewModel) {
    val error = uiState.ordersError ?: uiState.error
    LazyColumn(
        state = rememberLazyListState(),
        modifier = Modifier.fillMaxSize(),
        contentPadding = if (error != null || uiState.filteredOrders.isEmpty()) PaddingValues(0.dp)
        else PaddingValues(start = 12.dp, top = 16.dp, end = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        when {
            error != null -> item {
                CenteredMessage(Modifier.fillParentMaxSize()) {
                    Text(
                        text = error,
                        style = EmptyMessage,
                        color = ErrorRed,
                        textAlign = TextAlign.Center
                    )
                }
            }

            uiState.filteredOrders.isEmpty() -> item {
                CenteredMessage(Modifier.fillParentMaxSize()) {
                    if (uiState.searchQuery.isNotBlank()) {
                        EmptyMessageBlock(
                            icon = Icons.Rounded.Search,
                            heading = "No Order Found",
                            message = "Check the Order Number\nwith the customer."
                        )
                    } else {
                        EmptyMessageBlock(
                            icon = tab.icon,
                            heading = tab.emptyHeading,
                            message = tab.emptyMessage
                        )
                    }
                }
            }

            else -> items(uiState.filteredOrders) { order ->
                val orderId = order.orderId.orEmpty()
                OrderCard(
                    order = order,
                    isExpanded = order.orderId != null && uiState.expandedOrderId == orderId,
                    eta = uiState.etaMap[orderId],
                    actionsEnabled = uiState.updatingOrderId == null,
                    isUpdating = order.orderId != null && uiState.updatingOrderId == orderId,
                    otp = uiState.otp,
                    otpError = uiState.otpError,
                    isOtpWrong = uiState.isOtpWrong,
                    onExpandClick = { viewModel.onExpandCollapse(orderId) },
                    onAccept = { viewModel.onAcceptOrder(orderId) },
                    onReject = { viewModel.onRejectOrder(orderId) },
                    onReady = { viewModel.onPrepareOrder(orderId) },
                    onOtpChange = viewModel::onOtpChange,
                    onComplete = { viewModel.onCompleteOrder(orderId) }
                )
            }
        }
    }
}

@Composable
private fun CenteredMessage(modifier: Modifier, content: @Composable () -> Unit) {
    Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) { content() }
}

/**
 * The amber header and white bottom menu are drawn behind the system bars, with black icons.
 * Leaving puts back what the screens that aren't redesigned yet expect.
 */
@Composable
private fun OrdersSystemBars() {
    val systemUiController = rememberSystemUiController()
    val window = LocalActivity.current?.window
    val darkTheme = isSystemInDarkTheme()

    SideEffect {
        systemUiController.setStatusBarColor(color = Color.Transparent, darkIcons = true)
        systemUiController.navigationBarDarkContentEnabled = true
        systemUiController.isNavigationBarContrastEnforced = false
    }

    DisposableEffect(window) {
        val previousMode = window?.attributes?.softInputMode
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        onDispose {
            if (previousMode != null) window.setSoftInputMode(previousMode)
            systemUiController.setStatusBarColor(color = appThemeColor, darkIcons = false)
            systemUiController.navigationBarDarkContentEnabled = !darkTheme
            systemUiController.isNavigationBarContrastEnforced = true
        }
    }
}
