package com.example.mapapplication.ui.activities.jetpackUI.screens

import TopBar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mapapplication.components.BottomSection
import com.example.mapapplication.components.MapSection
import com.example.mapapplication.components.OrderCompletedDialog
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.viewmodel.HomeViewModel1

@Composable
fun MapHomeScreen(
    viewModel: HomeViewModel1,
    onRestaurantClick: (RecyclerData) -> Unit,
    onMenuClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }


// ✅ Event collection (separate)
    LaunchedEffect(Unit) {
        viewModel.orderCompletedEvent.collect {
            showDialog = true
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {

        Column(modifier = Modifier.fillMaxSize()) {

            // TOP 60%
            Box(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxWidth()
            ) {
                MapSection(
                    uiState = state,
                    onMarkerClick = viewModel::onRestaurantMarkerClicked
                )

                TopBar(
                    hasRestaurants = state.restaurants.isNotEmpty(),
                    isOrderActive = state.isOrderActive,
                    onMenuClick = onMenuClick,
                    onPlaceSelected = { viewModel.onDestinationSelected(it) },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                )
            }

            // BOTTOM 40%
            BottomSection(
                state = state,
                markerClickEvents = viewModel.markerClickEvent,
                onRestaurantClick = onRestaurantClick,
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxWidth()
            )
        }

        // ✅ Dialog at root level
        if (showDialog) {
            OrderCompletedDialog(
                onDismiss = {
                    showDialog = false
                    viewModel.onOrderCompletedDialogDismissed()
                    //viewModel.resetAfterOrderComplete()
                }
            )
        }
    }
}

/*
@Composable
fun MapHomeScreen(
    viewModel: HomeViewModel1,
    onRestaurantClick: (RecyclerData) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // 🚀 Start background updates once
    LaunchedEffect(Unit) {
      //  viewModel.startRestaurantUpdates()
       // viewModel.startEtaUpdates()
    }

    // 🛑 Stop when screen leaves
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopRestaurantUpdates()
            viewModel.stopEtaUpdates()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // 🗺️ MAP
        MapSection(
            uiState = state
        )

        // 🔍 TOP BAR
        TopBar(
            onPlaceSelected = { latLng ->
                viewModel.onDestinationSelected(latLng)
            }
        )

        // 📦 BOTTOM CONTENT
        BottomSection(
            state = state,
            onRestaurantClick = onRestaurantClick
        )
    }
}*/
