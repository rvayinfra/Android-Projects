package com.example.restaurantapp.viewmodel

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.model.response.OrderStatusUpdateResponse
import com.example.restaurantapp.model.response.OrdersListItem
import com.example.restaurantapp.repository.SecureRepository
import com.example.restaurantapp.ui.state.HomeUiState
import com.example.restaurantapp.utils.Constants.BUSINESS_ID
import com.example.restaurantapp.utils.Constants.LAST_ORDER_CREATED_TIME
import com.example.restaurantapp.utils.OrderEta
import com.example.restaurantapp.utils.OrderFormat
import com.example.restaurantapp.utils.SharedPrefManager
import com.example.restaurantapp.utils.SharedPrefManager.Companion.getStringPreference
import com.example.restaurantapp.utils.SharedPrefManager.Companion.setStringPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import retrofit2.Response
import javax.inject.Inject
import kotlin.math.roundToInt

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
                    it.copy(
                        isLoading = false,
                        // Without a business id, the next refresh has to load it again.
                        isMasterDataLoaded = businessId != null,
                        businessId = businessId,
                        error = if (businessId == null) "Couldn't load your restaurant. Pull down to try again." else null
                    )
                }

                if (businessId != null) {
                    fetchRestaurantName(businessId)
                    fetchOrders(businessId)
                }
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

    private fun fetchRestaurantName(businessId: String) {
        viewModelScope.launch {
            try {
                val name = repository.getBusinessDetails(businessId)
                    .body()?.businessResponse?.business?.name
                if (name != null) _uiState.update { it.copy(restaurantName = name) }
            } catch (_: Exception) {
                // The header uses the name from the orders instead.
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
                            ordersLoading = false,
                            ordersLoadedOnce = true
                        ).refiltered()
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
        _uiState.update { it.expand(if (it.expandedOrderId == orderId) null else orderId) }
    }

    override fun onAcceptOrder(orderId: String) =
        changeStatus(orderId, "ACCEPTED", "Couldn't accept the order. Try again.") {
            repository.acceptOrder(orderId)
        }

    override fun onPrepareOrder(orderId: String) =
        changeStatus(orderId, "PREPARED", "Couldn't mark the order as ready. Try again.") {
            repository.prepareOrder(orderId)
        }

    private fun changeStatus(
        orderId: String,
        newStatus: String,
        failureMessage: String,
        call: suspend () -> Response<OrderStatusUpdateResponse>
    ) {
        if (_uiState.value.updatingOrderId != null) return
        _uiState.update { it.copy(updatingOrderId = orderId) }

        viewModelScope.launch {
            val succeeded = try {
                call().isSuccessful
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
            if (succeeded) updateOrderStatus(orderId, newStatus)
            _uiState.update {
                it.copy(
                    updatingOrderId = null,
                    message = if (succeeded) it.message else failureMessage
                )
            }
        }
    }

    override fun onRejectOrder(orderId: String) {
        // TODO: call the reject API once the backend has one.
        _uiState.update { it.copy(message = "Rejecting orders isn't available yet.") }
    }

    override fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    override fun onSearchChange(query: String) {
        _uiState.update { state ->
            val searched = state.copy(searchQuery = query).refiltered()
            // The order being looked for opens by itself.
            searched.expand(
                if (query.isBlank()) null else searched.filteredOrders.singleOrNull()?.orderId
            )
        }
    }

    override fun onOtpChange(otp: String) {
        _uiState.update {
            it.copy(
                otp = otp.filter { char -> char in '0'..'9' }.take(OTP_LENGTH),
                otpError = null,
                isOtpWrong = false
            )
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
                if (order.orderId != orderId) order
                else if (newStatus != "COMPLETED") order.copy(orderStatus = newStatus)
                else order.copy(
                    orderStatus = newStatus,
                    completedDateTime = order.completedDateTime ?: System.currentTimeMillis()
                )
            }

            state.copy(orders = updatedOrders).refiltered()
        }
    }

    override fun onCompleteOrder(orderId: String) {
        val state = _uiState.value
        if (state.updatingOrderId != null || state.otp.length != OTP_LENGTH) return
        val otp = state.otp
        _uiState.update { it.copy(updatingOrderId = orderId, otpError = null, isOtpWrong = false) }

        viewModelScope.launch {
            try {
                val verifyRes = repository.verifyOrder(orderId, otp)
                if (!verifyRes.isSuccessful) {
                    if (verifyRes.code() >= 500) {
                        showOtpError(orderId, "Couldn't check the OTP. Try again.", wrongOtp = false)
                    } else {
                        showOtpError(orderId, "Wrong OTP. Check with the customer.", wrongOtp = true)
                    }
                    return@launch
                }

                if (repository.completeOrder(orderId).isSuccessful) {
                    updateOrderStatus(orderId, "COMPLETED")
                    _uiState.update {
                        it.copy(searchQuery = "", message = "Order completed").refiltered().expand(null)
                    }
                } else {
                    showOtpError(orderId, "Couldn't complete the order. Try again.", wrongOtp = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                showOtpError(orderId, "Couldn't complete the order. Try again.", wrongOtp = false)
            } finally {
                _uiState.update { it.copy(updatingOrderId = null) }
            }
        }
    }

    /** Ignored when the user has moved on to another order. */
    private fun showOtpError(orderId: String, error: String, wrongOtp: Boolean) {
        _uiState.update {
            if (it.expandedOrderId == orderId) it.copy(otpError = error, isOtpWrong = wrongOtp) else it
        }
    }

    override fun onFilterStatusChange(statusRoute: String) {
        _uiState.update {
            if (it.selectedStatusRoute == statusRoute) it
            else it.copy(selectedStatusRoute = statusRoute, searchQuery = "").refiltered().expand(null)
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

            state.copy(orders = updatedList).refiltered()
        }
    }

    private fun getLatestCreatedDateTime(orders: List<OrdersListItem>): String? {
        return orders
            .mapNotNull { it.createdDateTime }
            .maxOrNull()
    }

    /** Opens a card (null closes it) and forgets the OTP typed on the previous one. */
    private fun HomeUiState.expand(orderId: String?): HomeUiState =
        if (orderId == expandedOrderId) this
        else copy(expandedOrderId = orderId, otp = "", otpError = null, isOtpWrong = false)

    /** Updates the list on screen after the orders, the tab or the search changed. */
    private fun HomeUiState.refiltered(): HomeUiState = copy(
        filteredOrders = when (selectedStatusRoute) {
            "ready" -> orders.withStatus("PREPARED").filter {
                searchQuery.isBlank() ||
                    it.orderId.orEmpty().contains(searchQuery.trim(), ignoreCase = true)
            }
            "in_process" -> orders.withStatus("ACCEPTED")
            "completed" -> orders.withStatus("COMPLETED")
                .sortedByDescending { OrderFormat.completedMillis(it) ?: 0L }
            else -> orders.withStatus("CREATED")
        }
    )

    private fun List<OrdersListItem>.withStatus(status: String) =
        filter { it.orderStatus.equals(status, ignoreCase = true) }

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
                    updateEta(orderId, etaValue)
                }
            }
        } catch (e: Exception) {
            Log.d("ETA", "Error fetching ETA: ${e.message}")
        }
    }


    private fun updateEta(orderId: String, eta: Double) {
        _uiState.update { state ->
            val arrival = OrderEta(
                minutes = eta.roundToInt(),
                arrivesAt = System.currentTimeMillis() + (eta * 60_000).toLong()
            )
            state.copy(etaMap = state.etaMap + (orderId to arrival))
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

private const val OTP_LENGTH = 4

interface IHomeViewModel {
    val uiState: StateFlow<HomeUiState>

    fun loadMasterDataIfNeeded()

    fun fetchOrders(businessId: String?)
    fun onExpandCollapse(orderId: String)
    fun onFilterStatusChange(statusRoute: String)
    fun onAcceptOrder(orderId: String)
    fun onPrepareOrder(orderId: String)
    fun onRejectOrder(orderId: String)
    fun onSearchChange(query: String)
    fun onOtpChange(otp: String)
    fun onCompleteOrder(orderId: String)
    fun onMessageShown()
    fun startPollingNewOrders(businessId: String?)
    fun stopAllEtaPolling()
    fun stopPollingNewOrders()
    fun onHomeEntered()
}

