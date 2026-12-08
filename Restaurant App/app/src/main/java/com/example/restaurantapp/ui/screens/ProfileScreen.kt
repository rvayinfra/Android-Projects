package com.example.restaurantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.restaurantapp.components.RestaurantAvailabilityCard
import com.example.restaurantapp.navigation.Screen
import com.example.restaurantapp.ui.theme.VeryLightGrey
import com.example.restaurantapp.viewmodel.IProfileViewModel
import com.example.restaurantapp.viewmodel.IRestaurantTimingsViewModel

/**
 * Restaurant profile: timings & availability (temporary close / reopen, edit timings).
 * Shown inside MainScaffold, which provides the top bar.
 */
@Composable
fun ProfileScreen(
    navController: NavController,
    businessId: String,
    viewModel: IProfileViewModel,
    timingsViewModel: IRestaurantTimingsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    // getBusiness is only used to know whether the restaurant is temporarily closed.
    LaunchedEffect(businessId) {
        viewModel.fetchBusinessDetails(businessId)
    }

    // The card shows the server's closed state, not just the last action in this session.
    LaunchedEffect(uiState.business) {
        uiState.business?.let { timingsViewModel.syncAvailability(it.temporarilyClosed, it.reopenAt) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VeryLightGrey)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        RestaurantAvailabilityCard(
            businessId = businessId,
            viewModel = timingsViewModel,
            onEditTimings = {
                navController.navigate(Screen.RestaurantTimings.createRoute(businessId))
            }
        )
    }
}
