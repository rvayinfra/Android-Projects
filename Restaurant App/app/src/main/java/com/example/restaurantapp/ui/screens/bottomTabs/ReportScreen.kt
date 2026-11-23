package com.example.restaurantapp.ui.screens.bottomTabs

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.restaurantapp.components.BillingFilterDropdown
import com.example.restaurantapp.components.NoDataView
import com.example.restaurantapp.components.ReportTable
import com.example.restaurantapp.ui.state.ReportRow
import com.example.restaurantapp.utils.enums.ReportPeriodType
import com.example.restaurantapp.utils.parseDateSafely
import com.example.restaurantapp.utils.sealed.HistorySelection
import com.example.restaurantapp.viewmodel.ReportViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel = hiltViewModel(),
    onDateClick: (HistorySelection) -> Unit,
    onRangeChanged: (LocalDate?, LocalDate?) -> Unit
) {
    val state = viewModel.uiState.collectAsState().value

    LaunchedEffect(state.startDate, state.endDate) {
        if (state.startDate != null && state.endDate != null &&  state.rows.isNotEmpty()) {
            onRangeChanged(state.startDate, state.endDate)
        } else {
            // Report is empty → invalidate range
            onRangeChanged(null, null)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        BillingFilterDropdown(
            selected = state.selectedFilter,
            startDate = state.startDate,
            endDate = state.endDate,
            selectedDate = state.selectedDate,
            onSelected = viewModel::onFilterSelected,
            onDateRangeSelected = viewModel::onDateRangeSelected,
            onSingleDateSelected = viewModel::onSingleDateSelected
        )

        Spacer(Modifier.height(20.dp))

        when {
            state.isLoading -> {
                CircularProgressIndicator()
            }

            state.error != null -> {
                Text(
                    text = state.error,
                    color = Color.Red
                )
            }

            state.rows.isEmpty() -> {
                NoDataView()
            }

            else -> {
                ReportTable(
                    rows = state.rows,
                    onDateClick = { row ->

                        val selection = when (row.type) {

                            ReportPeriodType.DAY -> {
                                val date = parseDateSafely(row.date)
                                HistorySelection.Day(date)
                            }

                            ReportPeriodType.MONTH -> {
                                val ym = YearMonth.parse(
                                    row.date,
                                    DateTimeFormatter.ofPattern("yyyy-MM")
                                )
                                HistorySelection.Month(ym)
                            }
                        }

                        onDateClick(selection)
                    }
                )
            }
        }
    }
}

/*@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel = hiltViewModel(),
    onDateClick: (ReportRow) -> Unit
) {
    val state = viewModel.uiState.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        BillingFilterDropdown(
            selected = state.selectedFilter,
            startDate = state.startDate,
            endDate = state.endDate,
            selectedDate = state.selectedDate,
            onSelected = viewModel::onFilterSelected,
            onDateRangeSelected = viewModel::onDateRangeSelected,
            onSingleDateSelected = viewModel::onSingleDateSelected
        )

        Spacer(Modifier.height(20.dp))

        when {
            state.isLoading -> {
                CircularProgressIndicator()
            }

            state.error != null -> {
                Text(
                    text = state.error,
                    color = Color.Red
                )
            }

            state.rows.isEmpty() -> {
                NoDataView()
            }

            else -> {
                ReportTable(state.rows)
            }
        }
    }
}*/

/*
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel = hiltViewModel()
) {
    val state = viewModel.uiState.collectAsState().value

    Column(Modifier.fillMaxSize().padding(16.dp)) {

        BillingFilterDropdown(
            selected = state.selectedFilter,
            startDate = state.startDate,
            endDate = state.endDate,
            selectedDate = state.selectedDate,          // 👈 pass state
            onSelected = viewModel::onFilterSelected,
            onDateRangeSelected = viewModel::onDateRangeSelected,
            onSingleDateSelected = viewModel::onSingleDateSelected
        )

        Spacer(Modifier.height(20.dp))

        if (state.isLoading) {
            CircularProgressIndicator()
        } else if (state.error != null) {
            Text(
                text = state.error,
                color = Color.Red
            )
        } else {
            ReportTable(state.rows)
        }
        //ReportTable(state.rows)
    }
}*/
