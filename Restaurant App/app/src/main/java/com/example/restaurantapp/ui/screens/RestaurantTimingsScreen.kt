package com.example.restaurantapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.restaurantapp.components.HomeTopBar
import com.example.restaurantapp.components.OperatingHoursEditor
import com.example.restaurantapp.components.PrimaryButton
import com.example.restaurantapp.components.TimeRangeRow
import com.example.restaurantapp.model.request.TimeSlot
import com.example.restaurantapp.ui.state.RestaurantTimingsAction
import com.example.restaurantapp.ui.state.RestaurantTimingsUiState
import com.example.restaurantapp.ui.theme.VeryLightGrey
import com.example.restaurantapp.ui.theme.appThemeColor
import com.example.restaurantapp.utils.enums.MenuSession
import com.example.restaurantapp.viewmodel.IRestaurantTimingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Opened from the Profile screen. Operating hours + meal session timings;
 * saves only the sections that changed, then goes back.
 */
@Composable
fun RestaurantTimingsScreen(
    navController: NavController,
    viewModel: IRestaurantTimingsViewModel,
    businessId: String
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val isLoading = uiState.inProgress == RestaurantTimingsAction.LOADING

    LaunchedEffect(businessId) {
        viewModel.loadCurrentTimings(businessId)
    }

    LaunchedEffect(uiState.saveCompleted) {
        if (uiState.saveCompleted) {
            viewModel.consumeSaveCompleted()
            Toast.makeText(context, uiState.successMessage ?: "Timings saved.", Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
            navController.popBackStack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Edit Timings",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.errorMessage?.let {
                    Text(text = it, color = Color.Red, modifier = Modifier.fillMaxWidth())
                }
                PrimaryButton(
                    text = "Save",
                    isLoading = uiState.inProgress == RestaurantTimingsAction.SAVING_TIMINGS,
                    enabled = !uiState.isBusy,
                    onClick = { viewModel.saveTimings(businessId) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(VeryLightGrey)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionCard(
                title = "Operating Hours",
                subtitle = "Daily opening slots (India time). A slot can run past midnight, " +
                    "e.g. 18:00 – 02:00. Slots must not overlap."
            ) {
                if (isLoading) {
                    LoadingRow()
                } else {
                    OperatingHoursEditor(
                        slots = uiState.operatingHours,
                        enabled = !uiState.isBusy,
                        onSlotChange = viewModel::updateOperatingSlot,
                        onAddSlot = viewModel::addOperatingSlot,
                        onRemoveSlot = viewModel::removeOperatingSlot
                    )
                }
            }

            SectionCard(
                title = "Meal Session Timings",
                subtitle = "When breakfast, lunch and dinner items are served. " +
                    "Defaults: Breakfast 06:00–11:00, Lunch 11:30–16:00, Dinner 18:30–23:30."
            ) {
                if (isLoading) {
                    LoadingRow()
                } else {
                    uiState.sessionTimings.forEach { t ->
                        val session = MenuSession.entries.firstOrNull { it.name == t.session } ?: return@forEach
                        TimeRangeRow(
                            label = session.label,
                            open = t.open,
                            close = t.close,
                            enabled = !uiState.isBusy,
                            onChange = { open, close -> viewModel.updateSessionTiming(session, open, close) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingRow() {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = appThemeColor)
    }
}

@Composable
private fun SectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
            content()
        }
    }
}

class PreviewIRestaurantTimingsViewModel : IRestaurantTimingsViewModel {
    override val uiState: StateFlow<RestaurantTimingsUiState> = MutableStateFlow(
        RestaurantTimingsUiState(
            operatingHours = listOf(TimeSlot("08:00", "15:00"), TimeSlot("18:00", "02:00"))
        )
    )
    override fun loadCurrentTimings(businessId: String) {}
    override fun syncAvailability(temporarilyClosed: Boolean?, reopenAt: String?) {}
    override fun addOperatingSlot() {}
    override fun removeOperatingSlot(index: Int) {}
    override fun updateOperatingSlot(index: Int, slot: TimeSlot) {}
    override fun updateSessionTiming(session: MenuSession, open: String, close: String) {}
    override fun saveTimings(businessId: String) {}
    override fun consumeSaveCompleted() {}
    override fun closeTemporarily(businessId: String, reopenAtMillis: Long?) {}
    override fun reopenNow(businessId: String) {}
    override fun clearMessages() {}
}

@Preview
@Composable
fun PreviewRestaurantTimingsScreen() {
    RestaurantTimingsScreen(
        navController = rememberNavController(),
        viewModel = PreviewIRestaurantTimingsViewModel(),
        businessId = "6b160f5a1745705fd68f68b7"
    )
}
