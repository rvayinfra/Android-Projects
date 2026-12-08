package com.example.adminapp.ui.screens.bottomTabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.adminapp.components.BusinessOverviewContent
import com.example.adminapp.viewmodel.IProfileViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.VeryLightGrey
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.adminapp.components.RestaurantAvailabilityCard
import com.example.adminapp.viewmodel.IRestaurantTimingsViewModel
import com.example.adminapp.viewmodel.RestaurantTimingsViewModel

@Composable
fun ProfileTabContent(
    businessId: String,
    viewModel: IProfileViewModel = hiltViewModel(),
    timingsViewModel: IRestaurantTimingsViewModel = hiltViewModel<RestaurantTimingsViewModel>(),
    onEditTimings: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(businessId) {
        viewModel.fetchBusinessDetails(businessId)
    }

    // The card shows the server's closed state, not just the last action in this session.
    LaunchedEffect(uiState.business) {
        uiState.business?.let { timingsViewModel.syncAvailability(it.temporarilyClosed, it.reopenAt) }
    }

    // After a close/reopen succeeds, reload so the details below (status, reopen time) match.
    val timingsState by timingsViewModel.uiState.collectAsState()
    LaunchedEffect(timingsState.isTemporarilyClosed, timingsState.reopenAt) {
        val business = uiState.business ?: return@LaunchedEffect
        val changed = timingsState.isTemporarilyClosed != null &&
            (timingsState.isTemporarilyClosed != business.temporarilyClosed ||
                timingsState.reopenAt != business.reopenAt)
        if (changed) viewModel.fetchBusinessDetails(businessId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeryLightGrey)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Restaurant-level controls for a created restaurant (timings, temporary close).
        RestaurantAvailabilityCard(
            businessId = businessId,
            viewModel = timingsViewModel,
            onEditTimings = onEditTimings
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 32.dp)
                    )
                }

                uiState.business != null -> {
                    uiState.business?.let { business ->
                        BusinessOverviewContent(business = business)
                    }
                }

                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage ?: "Unknown error",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Red
                    )
                }

                else -> {
                    Text(
                        text = "No business data available",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}