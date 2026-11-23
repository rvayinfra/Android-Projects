package com.example.restaurantapp.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.model.response.OrdersListItem
import com.example.restaurantapp.repository.SecureRepository
import com.example.restaurantapp.ui.state.HomeUiState
import com.example.restaurantapp.utils.Constants.BUSINESS_ID
import com.example.restaurantapp.utils.Constants.LAST_ORDER_CREATED_TIME
import com.example.restaurantapp.utils.SharedPrefManager
import com.example.restaurantapp.utils.SharedPrefManager.Companion.getStringPreference
import com.example.restaurantapp.utils.SharedPrefManager.Companion.setStringPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: SecureRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel(), IHomeViewModel {

    private val _uiState = MutableStateFlow(HomeUiState())
    override val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val etaJobs = mutableMapOf<String, Job>()

    private var pollingJob: Job? = null

    override fun loadMasterDataIfNeeded() {
        if (!_uiState.value.isMasterDataLoaded) {
            loadMasterDataAndOrders()
        }
    }

    override fun onHomeEntered() {
        val state = _uiState.value

        if (!state.isMasterDataLoaded) {
            loadMasterDataAndOrders()
        } else {
            state.businessId?.let {
                fetchOrders(it)
            }
        }
    }

    private fun loadMasterDataAndOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val masterDataResponse = repository.masterDataSync()
                val masterData = masterDataResponse.body()

                val businessId = masterData?.businessId
                SharedPrefManager.setStringPreference(BUSINESS_ID, businessId)

                _uiState.update {
                    it.copy(isLoading = false, isMasterDataLoaded = true)
                }

                fetchOrders(businessId)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unexpected error"
                    )
                }
            }
        }
    }

    override fun fetchOrders(businessId: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(ordersLoading = true, ordersError = null) }

            try {
                val response = repository.fetchOrders(businessId)
                if (response.isSuccessful) {
                    val orders =
                        response.body()?.ordersListResponse?.ordersList?.filterNotNull() ?: emptyList()


                    //  SAVE LATEST createdDateTime
                    val latestCreatedTime = getLatestCreatedDateTime(orders)
                    latestCreatedTime?.let {
                        setStringPreference(
                            LAST_ORDER_CREATED_TIME,
                            it
                        )
                    }

                    orders.forEach { order ->
                        val id = order.orderId ?: return@forEach

                        if (order.orderStatus in listOf("CREATED", "ACCEPTED", "PREPARED")) {
                            startEtaPolling(id)
                        } else {
                            stopEtaPolling(id)
                        }
                    }


                    _uiState.update {
                        it.copy(
                            orders = orders,
                            filteredOrders = filterOrders(orders, it.selectedStatusRoute),
                            ordersLoading = false,
                            ordersLoadedOnce = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(ordersLoading = false, ordersError = "Failed to fetch orders")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        ordersLoading = false,
                        ordersError = e.localizedMessage ?: "Network error"
                    )
                }
            }
        }
    }

    override fun onExpandCollapse(orderId: String) {
        _uiState.update { state ->
            state.copy(
                expandedOrderId = if (state.expandedOrderId == orderId) null else orderId
            )
        }
    }

    override fun onAcceptOrder(orderId: String) {
        viewModelScope.launch {
            try {
                val response = repository.acceptOrder(orderId)

                if (response.isSuccessful) {
                    updateOrderStatus(orderId, "ACCEPTED")
                }
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    override fun onPrepareOrder(orderId: String) {
        viewModelScope.launch {
            try {
                val response = repository.prepareOrder(orderId)

                if (response.isSuccessful) {
                    updateOrderStatus(orderId, "PREPARED")
                }
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    override fun onCompleteClick(orderId: String) {
        _uiState.update {
            it.copy(showOtpDialog = true, otpOrderId = orderId)
        }
    }

    private fun updateOrderStatus(orderId: String, newStatus: String) {


        if (newStatus in listOf("CREATED", "ACCEPTED", "PREPARED")) {
            startEtaPolling(orderId)
        } else {
            stopEtaPolling(orderId)
        }

        _uiState.update { state ->
            val updatedOrders = state.orders.map { order ->
                if (order.orderId == orderId) order.copy(orderStatus = newStatus)
                else order
            }

            state.copy(
                orders = updatedOrders,
                filteredOrders = filterOrders(updatedOrders, state.selectedStatusRoute)
            )
        }
    }

    override fun onVerifyOtpAndComplete(otp: String) {
        val orderId = _uiState.value.otpOrderId ?: return

        viewModelScope.launch {
            try {
                _uiState.update { it.copy(otpError = null) }

                val verifyRes = repository.verifyOrder(orderId, otp)

                if (!verifyRes.isSuccessful) {
                    _uiState.update { it.copy(otpError = "Invalid OTP. Please try again.") }
                    return@launch
                }

                val compRes = repository.completeOrder(orderId)

                if (compRes.isSuccessful) {
                    updateOrderStatus(orderId, "COMPLETED")
                    _uiState.update { it.copy(showOtpDialog = false, otpOrderId = null) }
                }

            } catch (e: Exception) {
                _uiState.update { it.copy(otpError = e.message ?: "OTP verification failed") }
            }
        }
    }

    override fun onFilterStatusChange(statusRoute: String) {
        val allOrders = _uiState.value.orders
        _uiState.update {
            it.copy(
                selectedStatusRoute = statusRoute,
                filteredOrders = filterOrders(allOrders, statusRoute)
            )
        }
    }

    override fun startPollingNewOrders(businessId: String?) {
        if (pollingJob?.isActive == true) return // already polling

        pollingJob = viewModelScope.launch {
            while (true) {
                delay(15_000) // 30 seconds

                try {
                    val lastCreatedTime = getStringPreference(
                            LAST_ORDER_CREATED_TIME
                        )

                    val response = repository.fetchNewOrders(businessId, lastCreatedTime)

                    if (response.isSuccessful) {
                        val newOrders =
                            response.body()?.ordersListResponse?.ordersList?.filterNotNull()
                                ?: emptyList()

                        if (newOrders.isNotEmpty()) {
                            mergeNewOrders(newOrders)

                            // UPDATE latest createdDateTime
                            val latestCreatedTime = getLatestCreatedDateTime(newOrders)
                            latestCreatedTime?.let {
                                setStringPreference(
                                    LAST_ORDER_CREATED_TIME,
                                    it
                                )
                            }
                        }
                        //mergeNewOrders(newOrders)
                    }

                } catch (_: Exception) {}
            }
        }
    }

    private fun mergeNewOrders(newOrders: List<OrdersListItem>) {
        _uiState.update { state ->

            // Avoid duplicates
            val existingIds = state.orders.mapNotNull { it.orderId }.toSet()

            val onlyNewOnes = newOrders.filter { it.orderId !in existingIds }

            if (onlyNewOnes.isEmpty()) return@update state

            val updatedList = state.orders + onlyNewOnes

            state.copy(
                orders = updatedList,
                filteredOrders = filterOrders(updatedList, state.selectedStatusRoute)
            )
        }
    }

    private fun getLatestCreatedDateTime(orders: List<OrdersListItem>): String? {
        return orders
            .mapNotNull { it.createdDateTime }
            .maxOrNull()
    }

    override fun closeOtpDialog() {
        _uiState.update { it.copy(showOtpDialog = false, otpOrderId = null, otpError = null) }
    }
    private fun filterOrders(orders: List<OrdersListItem>, route: String): List<OrdersListItem> {
        return when (route) {
            "order_list" -> orders.filter { it.orderStatus.equals("CREATED", ignoreCase = true) }
            "in_process" -> orders.filter { it.orderStatus.equals("ACCEPTED", ignoreCase = true) }
            "ready" -> orders.filter { it.orderStatus.equals("PREPARED", ignoreCase = true) }
            "completed" -> orders.filter { it.orderStatus.equals("COMPLETED", ignoreCase = true) }
            else -> orders
        }
    }

    private fun startEtaPolling(orderId: String) {
        if (etaJobs.containsKey(orderId)) return  // Already polling

        val job = viewModelScope.launch {
            // 🔥 1️⃣ IMMEDIATE CALL
            fetchAndUpdateEta(orderId)

            // 🔁 2️⃣ PERIODIC CALLS
            while (isActive) {
                delay(10_000)
                fetchAndUpdateEta(orderId)
            }
        }

        etaJobs[orderId] = job
    }

    /*private fun startEtaPolling(orderId: String) {
        if (etaJobs.containsKey(orderId)) return  // Already polling

        val job = viewModelScope.launch {
            while (isActive) {
                delay(10000)

                try {
                    val response = repository.fetchETA(orderId)

                    if (response.isSuccessful) {
                        val etaValue = response.body()
                            ?.orderResponse
                            ?.order
                            ?.eta
                            ?.toString()
                            ?.toDoubleOrNull()
                        Log.d("ETA value ", "ETA value response "+ etaValue + "....."+ response.body()?.orderResponse?.order?.eta)
                        if (etaValue != null) {
                            val roundedEta = String.format("%.1f", etaValue).toDouble()
                            updateEta(orderId, roundedEta)
                        }
                    }
                } catch (e: Exception) {
                    Log.d("Error","error "+e.message)
                }
            }
        }

        etaJobs[orderId] = job
    }*/

    private suspend fun fetchAndUpdateEta(orderId: String) {
        try {
            val response = repository.fetchETA(orderId)

            if (response.isSuccessful) {
                val etaValue = response.body()
                    ?.orderResponse
                    ?.order
                    ?.eta
                    ?.toString()
                    ?.toDoubleOrNull()

                if (etaValue != null) {
                    val roundedEta = String.format("%.1f", etaValue).toDouble()
                    updateEta(orderId, roundedEta)
                }
            }
        } catch (e: Exception) {
            Log.d("ETA", "Error fetching ETA: ${e.message}")
        }
    }


    private fun updateEta(orderId: String, eta: Double) {
        _uiState.update { state ->
            val newMap = state.etaMap.toMutableMap()
            newMap[orderId] = eta

            state.copy(etaMap = newMap)
        }
    }
    private fun stopEtaPolling(orderId: String) {
        etaJobs[orderId]?.cancel()
        etaJobs.remove(orderId)
    }

    override fun stopAllEtaPolling() {
        etaJobs.values.forEach { it.cancel() }
        etaJobs.clear()
    }

    override fun onCleared() {
        stopAllEtaPolling()
    }

    override fun stopPollingNewOrders() {
        pollingJob?.cancel()
        pollingJob = null
    }
}

interface IHomeViewModel {
    val uiState: StateFlow<HomeUiState>

    fun loadMasterDataIfNeeded()

    fun fetchOrders(businessId: String?)
    fun onExpandCollapse(orderId: String)
    fun onFilterStatusChange(statusRoute: String)
    fun onAcceptOrder(orderId: String)
    fun onPrepareOrder(orderId: String)
    fun onCompleteClick(orderId: String)
    fun onVerifyOtpAndComplete(otp: String)
    fun closeOtpDialog()
    fun startPollingNewOrders(businessId: String?)
    fun stopAllEtaPolling()
    fun stopPollingNewOrders()
    fun onHomeEntered()
}

