package com.example.restaurantapp.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.model.request.BillingOrderSummaryRequest
import com.example.restaurantapp.model.request.OrderSummaryRequest
import com.example.restaurantapp.repository.SecureRepository
import com.example.restaurantapp.ui.state.SummaryUIState
import com.example.restaurantapp.utils.Constants
import com.example.restaurantapp.utils.DateUtils
import com.example.restaurantapp.utils.SharedPrefManager
import com.example.restaurantapp.utils.extensions.isNoData
import com.example.restaurantapp.utils.extensions.toSummaryItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: SecureRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel(), ITodayViewModel {

    private val _uiState = MutableStateFlow(SummaryUIState())
    override val uiState: StateFlow<SummaryUIState> = _uiState.asStateFlow()

    init {
        loadSummary()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun loadSummary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val (fromDate, toDate) = DateUtils.todayUtcRange()

            try {
                val request = BillingOrderSummaryRequest(
                    orderSummaryRequest = OrderSummaryRequest(
                        fromDate = fromDate,
                        toDate = toDate,
                        businessId = SharedPrefManager.getStringPreference(Constants.BUSINESS_ID)/*"6916d3ae38efda5a5c6f7093"*/
                    )
                )

                val response = repository.getOrderSummary(request)

                if (response.isSuccessful) {

                    val summary = response.body()?.orderSummaryResponse

                    if (summary == null || summary.isNoData()) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                items = emptyList(),
                                isNoData = true,
                                error = null
                            )
                        }
                    } else {
                        val items = response.body()?.toSummaryItems().orEmpty()

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                items = items,
                                isNoData = false,
                                error = null
                            )
                        }
                    }

                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Failed to load summary"
                        )
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}

interface ITodayViewModel {
    val uiState: StateFlow<SummaryUIState>
    fun loadSummary()
}