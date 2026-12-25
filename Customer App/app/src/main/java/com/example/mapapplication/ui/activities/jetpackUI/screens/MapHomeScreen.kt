package com.example.mapapplication.ui.activities.jetpackUI.screens

import TopBar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mapapplication.components.BottomSection
import com.example.mapapplication.components.MapSection
import com.example.mapapplication.components.OrderCompletedDialog
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.viewmodel.HomeViewModel1

/** Same as the bottom sheet's top corner radius (BottomSection's SheetShape). */
private val SheetCornerOverlap = 28.dp

@Composable
fun MapHomeScreen(
    viewModel: HomeViewModel1,
    onRestaurantClick: (RecyclerData) -> Unit,
    onProfileClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }


// ✅ Event collection (separate)
    LaunchedEffect(Unit) {
        viewModel.orderCompletedEvent.collect {
            showDialog = true
        }
    }


    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {

        val sheetHeight = maxHeight * 0.4f

        // TOP 60%: the map, no background. It runs on under the sheet by the sheet's
        // corner radius so the map (not a blank strip) shows behind the rounded corners.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight - sheetHeight + SheetCornerOverlap)
        ) {
            MapSection(
                uiState = state,
                onMarkerClick = viewModel::onRestaurantMarkerClicked,
                contentPadding = PaddingValues(bottom = SheetCornerOverlap)
            )

            TopBar(
                isOrderActive = state.isOrderActive,
                onProfileClick = onProfileClick,
                onPlaceSelected = { viewModel.onDestinationSelected(it) },
                onDestinationCleared = viewModel::onDestinationCleared,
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
                .align(Alignment.BottomCenter)
                .height(sheetHeight)
                .fillMaxWidth()
        )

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
