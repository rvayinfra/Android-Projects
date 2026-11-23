package com.example.restaurantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.restaurantapp.components.BottomNavBar
import com.example.restaurantapp.components.HomeTopBar
import com.example.restaurantapp.components.OrderCard
import com.example.restaurantapp.components.OtpDialog
import com.example.restaurantapp.model.data.BottomNavItem
import com.example.restaurantapp.navigation.Screen
import com.example.restaurantapp.ui.theme.VeryLightGrey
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
    val systemUiController = rememberSystemUiController()
    val businessId = SharedPrefManager.getStringPreference(Constants.BUSINESS_ID)

    SideEffect {
        systemUiController.setStatusBarColor(
            color = appThemeColor,
            darkIcons = false
        )
    }

    LaunchedEffect(Unit) {
        viewModel.onHomeEntered()
    }

    val isRefreshing = uiState.isLoading
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = {
            uiState.businessId?.let {
                viewModel.fetchOrders(it)
            }
        }
    )

    // ✅ Start / Stop polling safely
    DisposableEffect(Unit) {
        viewModel.startPollingNewOrders(businessId)

        onDispose {
            viewModel.stopPollingNewOrders()
            viewModel.stopAllEtaPolling()
        }
    }

    val navItems = listOf(
        BottomNavItem("Orders", route = "order_list"),
        BottomNavItem("In Process", route = "in_process"),
        BottomNavItem("Ready", route = "ready"),
        BottomNavItem("Completed", route = "completed")
    )

    val selectedIndex = navItems
        .indexOfFirst { it.route == uiState.selectedStatusRoute }
        .takeIf { it >= 0 } ?: 0

    Scaffold(
       /* topBar = {
            HomeTopBar(
                title = "Orders",
                showMenuIcon = true,   // 👉 handled by MainScaffold
                showProfileIcon = true,
                onMenuClick = {},      // 👉 NO-OP here
                onProfileClick = {
                    navController.navigate(
                        Screen.Profile.createRoute(businessId)
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        },*/
        bottomBar = {
            BottomNavBar(
                items = navItems,
                selectedIndex = selectedIndex,
                onItemSelected = { index ->
                    viewModel.onFilterStatusChange(navItems[index].route)
                }
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pullRefresh(pullRefreshState)
                .background(VeryLightGrey)
        ) {
            when {
                uiState.ordersLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.ordersError != null -> {
                    Text(
                        text = uiState.ordersError!!,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.filteredOrders.isEmpty() -> {
                    Text(
                        text = "No orders available for selected status",
                        color = Color.Gray,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .background(VeryLightGrey)
                    ) {
                        Text(
                            text = "Orders List – Billing Counter View",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            color = Color.Black
                        )

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.filteredOrders) { order ->
                                OrderCard(
                                    order = order,
                                    isExpanded = uiState.expandedOrderId == order.orderId,
                                    onExpandClick = {
                                        viewModel.onExpandCollapse(order.orderId ?: "")
                                    },
                                    onAccept = {
                                        viewModel.onAcceptOrder(order.orderId ?: "")
                                    },
                                    onReject = { /* TODO */ },
                                    onReady = {
                                        viewModel.onPrepareOrder(order.orderId ?: "")
                                    },
                                    onComplete = {
                                        viewModel.onCompleteClick(order.orderId ?: "")
                                    },
                                    eta = uiState.etaMap[order.orderId]
                                )
                            }
                        }
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = isRefreshing,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }

    if (uiState.showOtpDialog) {
        OtpDialog(
            onDismiss = viewModel::closeOtpDialog,
            onVerify = { otp ->
                viewModel.onVerifyOtpAndComplete(otp)
            },
            error = uiState.otpError
        )
    }
}


@Composable
private fun DrawerItem(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        style = MaterialTheme.typography.bodyLarge,
        color = Color.Black
    )
}

