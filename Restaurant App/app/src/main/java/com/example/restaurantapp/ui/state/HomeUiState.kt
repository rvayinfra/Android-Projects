package com.example.restaurantapp.ui.state

import com.example.restaurantapp.model.response.OrdersListItem
import com.example.restaurantapp.utils.OrderEta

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
    val restaurantName: String = "",
    val orders: List<OrdersListItem> = emptyList(),
    val filteredOrders: List<OrdersListItem> = emptyList(),

    val ordersLoading: Boolean = false,
    val ordersError: String? = null,

    val expandedOrderId: String? = null,

    val selectedStatusRoute: String = "order_list",

    /** "Enter Order Number" on the Ready tab. */
    val searchQuery: String = "",

    /** OTP typed on the expanded Ready card. */
    val otp: String = "",
    val otpError: String? = null,
    val isOtpWrong: Boolean = false,

    /** Order whose accept / ready / complete call is running. */
    val updatingOrderId: String? = null,

    /** One-time message for a toast. */
    val message: String? = null,

    val ordersLoadedOnce: Boolean = false,

    val etaMap: Map<String, OrderEta> = emptyMap()
)
