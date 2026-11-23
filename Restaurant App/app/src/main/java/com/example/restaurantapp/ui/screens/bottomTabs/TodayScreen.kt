package com.example.restaurantapp.ui.screens.bottomTabs

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.restaurantapp.components.NoDataView
import com.example.restaurantapp.components.SummaryCardUI
import com.example.restaurantapp.viewmodel.TodayViewModel

@Composable
fun TodayScreen(
    viewModel: TodayViewModel = hiltViewModel()
) {
    val state = viewModel.uiState.collectAsState().value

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

        state.isNoData -> {
            NoDataView(message = "No data available for today")
        }

        else -> {
            SummaryCardUI(items = state.items)
        }
    }
}