package com.example.restaurantapp.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.model.request.BillingOrderSummaryRequest
import com.example.restaurantapp.model.request.OrderSummaryRequest
import com.example.restaurantapp.repository.SecureRepository
import com.example.restaurantapp.ui.state.ReportRow
import com.example.restaurantapp.ui.state.ReportUiState
import com.example.restaurantapp.ui.state.SummaryUIState
import com.example.restaurantapp.utils.Constants
import com.example.restaurantapp.utils.DateUtils
import com.example.restaurantapp.utils.SharedPrefManager
import com.example.restaurantapp.utils.enums.BillingFilter
import com.example.restaurantapp.utils.extensions.toReportRow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository: SecureRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel(), IReportViewModel {

    private val _uiState = MutableStateFlow(ReportUiState())
    override val uiState = _uiState.asStateFlow()

    init {
        onFilterSelected(BillingFilter.Today)   // Load today's data initially
    }

    override fun onFilterSelected(filter: BillingFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }

        val today = LocalDate.now()

        when (filter) {
            BillingFilter.Today ->
                loadData(today, today)

            BillingFilter.Yesterday -> {
                val d = today.minusDays(1)
                loadData(d, d)
            }

            BillingFilter.ThisWeek -> {
                val start = today.with(DayOfWeek.MONDAY)
                loadData(start, today)
            }

            BillingFilter.ThisMonth -> {
                val start = today.withDayOfMonth(1)
                loadData(start, today)
            }

            BillingFilter.LastMonth -> {
                val prev = today.minusMonths(1)
                loadData(
                    prev.withDayOfMonth(1),
                    prev.withDayOfMonth(prev.lengthOfMonth())
                )
            }

            BillingFilter.ThisYear -> {
                loadData(
                    today.withDayOfYear(1),
                    today
                )
            }

            BillingFilter.DateRange,
            BillingFilter.SelectDate -> Unit
        }
    }

    override fun onDateRangeSelected(start: LocalDate, end: LocalDate) {
        _uiState.update { it.copy(startDate = start, endDate = end) }
        loadData(start, end)
    }

    override fun onSingleDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
        loadData(date, date)
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun loadData(start: LocalDate, end: LocalDate) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val (fromDate, toDate) = DateUtils.dateUtcRange(start, end)

            try {
                val request = BillingOrderSummaryRequest(
                    orderSummaryRequest = OrderSummaryRequest(
                        fromDate = fromDate,
                        toDate = toDate,
                        businessId = SharedPrefManager
                            .getStringPreference(Constants.BUSINESS_ID)
                    )
                )

                val response = repository.getOrderSummaryReport(request)

                if (response.isSuccessful) {
                    val rows = response.body()
                        ?.list
                        ?.mapNotNull { it?.toReportRow() }
                        .orEmpty()

                    _uiState.update {
                        it.copy(
                            rows = rows,
                            startDate = start,
                            endDate = end,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Failed to load report"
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

interface IReportViewModel {
    val uiState: StateFlow<ReportUiState>
    fun onFilterSelected(filter: BillingFilter)
    fun onDateRangeSelected(start: LocalDate, end: LocalDate)
    fun onSingleDateSelected(date: LocalDate)
}