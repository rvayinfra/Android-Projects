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
import com.example.restaurantapp.utils.extensions.toSummaryItems
import com.example.restaurantapp.utils.sealed.HistorySelection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: SecureRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel(), IHistoryViewModel {

    private val _uiState = MutableStateFlow(SummaryUIState())
    val uiState: StateFlow<SummaryUIState> = _uiState

    @RequiresApi(Build.VERSION_CODES.O)
    fun loadHistory(selection: HistorySelection) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val (fromDate, toDate) = when (selection) {

                is HistorySelection.Day ->
                    DateUtils.dateUtcRange(
                        selection.date,
                        selection.date
                    )

                is HistorySelection.Month ->
                    DateUtils.dateUtcRange(
                        selection.yearMonth.atDay(1),
                        selection.yearMonth.atEndOfMonth()
                    )

                is HistorySelection.Range ->
                    DateUtils.dateUtcRange(selection.start, selection.end)
            }

            val request = BillingOrderSummaryRequest(
                orderSummaryRequest = OrderSummaryRequest(
                    fromDate = fromDate,
                    toDate = toDate,
                    businessId = SharedPrefManager
                        .getStringPreference(Constants.BUSINESS_ID)
                )
            )

            val response = try {
                repository.getOrderSummary(request)
            } catch (e: IOException) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Failed to load history")
                }
                return@launch
            }

            if (response.isSuccessful) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        items = response.body()?.toSummaryItems().orEmpty()
                    )
                }
            } else {
                _uiState.update {
                    it.copy(isLoading = false, error = "Failed to load history")
                }
            }
        }
    }
    fun clear() {
        _uiState.value = SummaryUIState()
    }
}

interface IHistoryViewModel {
   /* val uiState: StateFlow<SummaryUIState>
    fun loadHistory()*/
}