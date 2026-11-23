package com.example.restaurantapp.ui.screens.bottomTabs

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.restaurantapp.components.NoDataView
import com.example.restaurantapp.components.SummaryCardUI
import com.example.restaurantapp.utils.sealed.HistorySelection
import com.example.restaurantapp.viewmodel.HistoryViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HistoryScreen(
    selection: HistorySelection?,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    LaunchedEffect(selection) {
        if (selection != null) {
            viewModel.loadHistory(selection)
        } else {
            viewModel.clear()
        }
    }

    val state = viewModel.uiState.collectAsState().value

    when {
        selection == null ->
            NoDataView()

        state.isLoading ->
            CircularProgressIndicator()

        state.error != null ->
            Text(state.error!!, color = Color.Red)

        else ->
            SummaryCardUI(state.items)
    }
}