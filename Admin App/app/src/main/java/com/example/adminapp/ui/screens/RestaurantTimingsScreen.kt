package com.example.adminapp.ui.screens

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
import androidx.compose.material3.TextButton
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
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.components.OperatingHoursEditor
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.components.TimeRangeRow
import com.example.adminapp.model.request.SessionTimingSlot
import com.example.adminapp.model.request.TimeSlot
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.RestaurantTimingsAction
import com.example.adminapp.ui.state.RestaurantTimingsUiState
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.ui.theme.appThemeColor
import com.example.adminapp.utils.enums.MenuSession
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.IRestaurantTimingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * ONBOARDING: step after Facilities & Amenities. Meal session timings only (operating hours
 * were already sent with onBoardBusiness). Save & Continue / Skip go to Overview.
 * EDIT: opened from the restaurant's Profile tab. Operating hours + meal sessions; saves only
 * changed sections, then goes back.
 */
@Composable
fun RestaurantTimingsScreen(
    navController: NavController,
    viewModel: IRestaurantTimingsViewModel,
    businessId: String,
    mode: TimingsScreenMode
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val isOnboarding = mode == TimingsScreenMode.ONBOARDING

    val goToOverview = {
        navController.navigate(Screen.Overview.createRoute(businessId, OverviewSource.FACILITIES_SCREEN)) {
            launchSingleTop = true
        }
    }

    LaunchedEffect(businessId, mode) {
        if (mode == TimingsScreenMode.EDIT) viewModel.loadCurrentTimings(businessId)
    }

    LaunchedEffect(uiState.saveCompleted) {
        if (uiState.saveCompleted) {
            viewModel.consumeSaveCompleted()
            Toast.makeText(context, uiState.successMessage ?: "Timings saved.", Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
            if (isOnboarding) goToOverview() else navController.popBackStack()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = if (isOnboarding) "Meal Session Timings" else "Edit Timings",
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
                    text = if (isOnboarding) "Save & Continue" else "Save",
                    isLoading = uiState.inProgress == RestaurantTimingsAction.SAVING_TIMINGS,
                    enabled = !uiState.isBusy,
                    onClick = {
                        viewModel.saveTimings(
                            businessId = businessId,
                            onlyChanged = !isOnboarding,
                            includeOperatingHours = !isOnboarding
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (isOnboarding) {
                    TextButton(
                        onClick = { goToOverview() },
                        enabled = !uiState.isBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Skip (use default timings)", color = Color.DarkGray)
                    }
                }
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
            if (!isOnboarding) {
                SectionCard(
                    title = "Operating Hours",
                    subtitle = "Daily opening slots (India time). A slot can run past midnight, " +
                        "e.g. 18:00 – 02:00. Slots must not overlap."
                ) {
                    if (uiState.inProgress == RestaurantTimingsAction.LOADING) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = appThemeColor)
                        }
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
            }

            SectionCard(
                title = "Meal Session Timings",
                subtitle = "When breakfast, lunch and dinner items are served. " +
                    "Defaults: Breakfast 06:00–11:00, Lunch 11:30–16:00, Dinner 18:30–23:30."
            ) {
                if (uiState.inProgress == RestaurantTimingsAction.LOADING) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = appThemeColor)
                    }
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
fun SectionCard(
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
    override fun saveTimings(businessId: String, onlyChanged: Boolean, includeOperatingHours: Boolean) {}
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
        businessId = "6b160f5a1745705fd68f68b7",
        mode = TimingsScreenMode.EDIT
    )
}
