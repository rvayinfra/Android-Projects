package com.example.restaurantapp.ui.state

import com.example.restaurantapp.model.response.OrdersListItem

/*data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedBottomIndex: Int = 0,
    val isMasterDataLoaded: Boolean,
)*/

/*data class HomeUiState(
    val isLoading: Boolean = false,
    val isMasterDataLoaded: Boolean = false,
    val error: String? = null,
    val orders: List<OrdersListItem> = emptyList(),
    val ordersLoading: Boolean = false,
    val ordersError: String? = null,
    val expandedOrderId: String? = null
)*/


data class HomeUiState(
    val isLoading: Boolean = false,
    val isMasterDataLoaded: Boolean = false,
    val error: String? = null,
    val businessId: String? = null,
    val orders: List<OrdersListItem> = emptyList(),
    val filteredOrders: List<OrdersListItem> = emptyList(),

    val ordersLoading: Boolean = false,
    val ordersError: String? = null,

    val expandedOrderId: String? = null,

    val selectedStatusRoute: String = "order_list",
    val showOtpDialog: Boolean = false,
    val otpOrderId: String? = null,
    val otpError: String? = null,

    val ordersLoadedOnce: Boolean = false,

    val etaMap: Map<String, Double> = emptyMap()
)
