package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.adminapp.components.PrimaryButton
import com.example.adminapp.components.TimeRangeRow
import com.example.adminapp.model.data.RestaurantSession
import com.example.adminapp.model.data.sessionLabel
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.RestaurantTimingsAction
import com.example.adminapp.ui.state.RestaurantTimingsUiState
import com.example.adminapp.ui.theme.VeryLightGrey
import com.example.adminapp.ui.theme.appThemeColor
import com.example.adminapp.utils.RestaurantTimings
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.IRestaurantTimingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Menu Timings: the restaurant's sessions (on/off, times, custom ones) and weekly off days.
 * The restaurant is open only while a session that is on is running.
 * ONBOARDING: step after Facilities & Amenities; Save & Continue / Skip go to Overview.
 * EDIT: opened from the restaurant's Profile tab; goes back after saving.
 */
@OptIn(ExperimentalLayoutApi::class)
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

    LaunchedEffect(businessId) {
        viewModel.loadCurrentTimings(businessId)
    }

    LaunchedEffect(uiState.saveCompleted) {
        if (uiState.saveCompleted) {
            viewModel.consumeSaveCompleted()
            uiState.successMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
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
                title = "Menu Timings",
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
                    enabled = !uiState.isBusy && uiState.timingsLoaded,
                    onClick = { viewModel.saveTimings(businessId) },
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
            if (!uiState.timingsLoaded) {
                val loadError = uiState.loadError
                if (loadError != null) {
                    Text(loadError, color = Color.Red)
                    TextButton(onClick = { viewModel.loadCurrentTimings(businessId) }) {
                        Text("Retry", color = Color.Black)
                    }
                } else {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = appThemeColor)
                    }
                }
                return@Column
            }

            SectionCard(
                title = "Menu Sessions",
                subtitle = "The restaurant is open only while a session that is on is running (India time). " +
                    "Sessions that are on must not overlap."
            ) {
                uiState.sessions.forEachIndexed { index, session ->
                    if (index > 0) HorizontalDivider()
                    SessionEditor(
                        session = session,
                        enabled = !uiState.isBusy,
                        onChange = { viewModel.updateSession(index, it) },
                        onRemove = { viewModel.removeCustomSession(index) }
                    )
                }
                if (uiState.sessions.size < RestaurantTimings.MAX_SESSIONS) {
                    TextButton(onClick = viewModel::addCustomSession, enabled = !uiState.isBusy) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Add custom session", color = Color.Black)
                    }
                }
            }

            SectionCard(
                title = "Weekly Off",
                subtitle = "Days the restaurant is closed every week."
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RestaurantTimings.WEEK_DAYS.forEach { day ->
                        FilterChip(
                            selected = day in uiState.weeklyOff,
                            onClick = { viewModel.toggleWeeklyOff(day) },
                            label = { Text(sessionLabel(day)) },
                            enabled = !uiState.isBusy,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = appThemeColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

/** Name, on/off switch and times. Custom sessions can also be renamed and removed. */
@Composable
private fun SessionEditor(
    session: RestaurantSession,
    enabled: Boolean,
    onChange: (RestaurantSession) -> Unit,
    onRemove: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (session.custom) {
                OutlinedTextField(
                    value = session.name,
                    onValueChange = { onChange(session.copy(name = it)) },
                    label = { Text("Session name") },
                    singleLine = true,
                    enabled = enabled,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemove, enabled = enabled) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove ${session.name}")
                }
            } else {
                Text(
                    session.name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
            }
            Switch(
                checked = session.enabled,
                onCheckedChange = { onChange(session.copy(enabled = it)) },
                enabled = enabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = appThemeColor
                )
            )
        }
        TimeRangeRow(
            open = session.open,
            close = session.close,
            enabled = enabled,
            onChange = { open, close -> onChange(session.copy(open = open, close = close)) }
        )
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
            sessions = listOf(
                RestaurantSession("BREAKFAST", "Breakfast", "06:00", "11:00", enabled = true, custom = false),
                RestaurantSession("DINNER", "Dinner", "19:00", "00:00", enabled = true, custom = false),
                RestaurantSession("HIGHWAY_BREAKFAST", "Highway Breakfast", "04:30", "06:00", enabled = false, custom = true)
            ),
            weeklyOff = setOf("SUNDAY"),
            timingsLoaded = true
        )
    )
    override fun loadCurrentTimings(businessId: String) {}
    override fun syncAvailability(temporarilyClosed: Boolean?, reopenAt: String?) {}
    override fun updateSession(index: Int, session: RestaurantSession) {}
    override fun addCustomSession() {}
    override fun removeCustomSession(index: Int) {}
    override fun toggleWeeklyOff(day: String) {}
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
        businessId = "6b160f5a1745705fd68f68b7",
        mode = TimingsScreenMode.EDIT
    )
}
