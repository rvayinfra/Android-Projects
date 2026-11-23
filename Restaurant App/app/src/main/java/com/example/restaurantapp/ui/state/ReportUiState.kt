package com.example.restaurantapp.ui.state

import com.example.restaurantapp.utils.enums.BillingFilter
import com.example.restaurantapp.utils.enums.ReportPeriodType
import java.time.LocalDate

data class ReportUiState(
    val selectedFilter: BillingFilter = BillingFilter.Today,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val selectedDate: LocalDate? = null,
    val rows: List<ReportRow> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class ReportRow(
    val date: String,
    val orders: String,
    val sales: String,
    val payout: String,
    val type: ReportPeriodType
)