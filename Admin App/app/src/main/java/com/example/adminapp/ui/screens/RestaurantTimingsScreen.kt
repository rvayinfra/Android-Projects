package com.example.adminapp.ui.screens

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.adminapp.components.BottomActionBar
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandFormScreen
import com.example.adminapp.components.FormPickerField
import com.example.adminapp.components.FormTextField
import com.example.adminapp.components.MultiOptionSheet
import com.example.adminapp.components.OptionSheet
import com.example.adminapp.components.OutlinedPill
import com.example.adminapp.model.data.RestaurantSession
import com.example.adminapp.model.data.sessionLabel
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.RestaurantTimingsAction
import com.example.adminapp.ui.state.RestaurantTimingsUiState
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.DisabledFill
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.ui.theme.FieldLabel
import com.example.adminapp.ui.theme.FieldText
import com.example.adminapp.ui.theme.PickerCaption
import com.example.adminapp.utils.RestaurantTimings
import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.utils.enums.TimingsScreenMode
import com.example.adminapp.viewmodel.IRestaurantTimingsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val NEW_SESSION = "New Session"

/**
 * Menu sessions (Breakfast, Lunch, …) and weekly off days, in India time.
 * The restaurant is open only while a session that is on is running.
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
    var showAddSession by remember { mutableStateOf(false) }
    var showWeeklyOff by remember { mutableStateOf(false) }

    val sessionsOff = uiState.sessions.filter { !it.enabled }
    val canAddNew = uiState.sessions.size < RestaurantTimings.MAX_SESSIONS

    LaunchedEffect(businessId) {
        viewModel.loadCurrentTimings(businessId)
    }

    LaunchedEffect(uiState.saveCompleted) {
        if (uiState.saveCompleted) {
            viewModel.consumeSaveCompleted()
            uiState.successMessage?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            viewModel.clearMessages()
            if (mode == TimingsScreenMode.ADD_ITEMS) {
                navController.navigate(
                    Screen.MenuDetails.createRoute(businessId, MenuScreenMode.ADD)
                ) {
                    // Back from the item goes to the menu, not to the timings again.
                    popUpTo(Screen.RestaurantTimings.route) { inclusive = true }
                }
            } else {
                navController.popBackStack()
            }
        }
    }

    if (showAddSession) {
        // Sessions that are off can be turned on again; otherwise a new one is added.
        OptionSheet(
            title = "Add Session",
            options = sessionsOff.map { it.name } + if (canAddNew) listOf(NEW_SESSION) else emptyList(),
            selected = null,
            onSelected = { name ->
                val index = uiState.sessions.indexOfFirst { !it.enabled && it.name == name }
                if (index >= 0) {
                    viewModel.updateSession(index, uiState.sessions[index].copy(enabled = true))
                } else {
                    viewModel.addCustomSession()
                }
            },
            onDismiss = { showAddSession = false }
        )
    }

    if (showWeeklyOff) {
        MultiOptionSheet(
            title = "Weekly Off",
            options = RestaurantTimings.WEEK_DAYS,
            selected = uiState.weeklyOff,
            onToggle = viewModel::toggleWeeklyOff,
            onDismiss = { showWeeklyOff = false },
            optionLabel = ::sessionLabel
        )
    }

    BrandFormScreen(
        heading = "Menu Timings",
        subtitle = "Set the session times.",
        onBack = { navController.popBackStack() },
        action = {
            OutlinedPill(
                text = "Add Session",
                icon = Icons.Rounded.Add,
                enabled = uiState.timingsLoaded && !uiState.isBusy && (canAddNew || sessionsOff.isNotEmpty()),
                onClick = {
                    if (sessionsOff.isEmpty()) viewModel.addCustomSession() else showAddSession = true
                }
            )
        },
        bottomBar = {
            BottomActionBar(error = uiState.errorMessage) {
                BrandButton(
                    text = if (mode == TimingsScreenMode.ADD_ITEMS) "Save and Add Items" else "Save",
                    onClick = { viewModel.saveTimings(businessId) },
                    enabled = uiState.timingsLoaded,
                    loading = uiState.inProgress == RestaurantTimingsAction.SAVING_TIMINGS,
                    showArrow = false
                )
            }
        }
    ) {
        if (!uiState.timingsLoaded) {
            val loadError = uiState.loadError
            if (loadError != null) {
                Text(text = loadError, style = ErrorText)
                Spacer(Modifier.height(12.dp))
                OutlinedPill(text = "Retry", onClick = { viewModel.loadCurrentTimings(businessId) })
            } else {
                CircularProgressIndicator(
                    color = BrandAmber,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 80.dp)
                )
            }
            return@BrandFormScreen
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val canRemove = uiState.sessions.count { it.enabled } > 1
            uiState.sessions.forEachIndexed { index, session ->
                if (session.enabled) {
                    SessionEditor(
                        session = session,
                        onChange = { viewModel.updateSession(index, it) },
                        onRemove = if (canRemove) {
                            {
                                if (session.custom) viewModel.removeCustomSession(index)
                                else viewModel.updateSession(index, session.copy(enabled = false))
                            }
                        } else null
                    )
                }
            }
            FormPickerField(
                label = "Weekly Off",
                value = RestaurantTimings.WEEK_DAYS.filter { it in uiState.weeklyOff }
                    .joinToString(", ") { sessionLabel(it) }
                    .ifEmpty { "None" },
                onClick = { showWeeklyOff = true }
            )
        }
    }
}

/** Name and times. The restaurant's own sessions can be renamed. */
@Composable
private fun SessionEditor(
    session: RestaurantSession,
    onChange: (RestaurantSession) -> Unit,
    onRemove: (() -> Unit)?
) {
    Column {
        Row(
            modifier = Modifier.height(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (session.custom) "Session Name" else session.name,
                style = FieldLabel,
                modifier = Modifier.weight(1f)
            )
            if (onRemove != null) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove ${session.name}",
                    tint = Color.Black,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onRemove)
                        .padding(horizontal = 12.dp)
                        .size(20.dp)
                )
            }
        }
        if (session.custom) {
            FormTextField(
                label = "",
                value = session.name,
                onValueChange = { onChange(session.copy(name = it)) },
                placeholder = "Enter Session Name",
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                showLabel = false,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(SessionShape)
                .border(1.dp, Color.Black, SessionShape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimeField("From", session.open, Modifier.weight(1f)) { onChange(session.copy(open = it)) }
            Box(Modifier.width(1.dp).height(30.dp).background(DisabledFill))
            TimeField("To", session.close, Modifier.weight(1f)) { onChange(session.copy(close = it)) }
        }
    }
}

private val SessionShape = RoundedCornerShape(30.dp)

/** Opens the clock when tapped. */
@Composable
private fun TimeField(
    label: String,
    time: String,
    modifier: Modifier = Modifier,
    onTimePicked: (String) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(role = Role.Button) {
                val (h, m) = RestaurantTimings.parseHhMm(time)
                TimePickerDialog(
                    context,
                    { _, hour, minute -> onTimePicked(RestaurantTimings.toHhMm(hour, minute)) },
                    h, m, /* is24HourView = */ false
                ).show()
            }
            .padding(start = 25.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = label, style = PickerCaption)
        Text(text = RestaurantTimings.displayTime(time), style = FieldText, maxLines = 1)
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

@Preview(widthDp = 412, heightDp = 915)
@Composable
fun PreviewRestaurantTimingsScreen() {
    RestaurantTimingsScreen(
        navController = rememberNavController(),
        viewModel = PreviewIRestaurantTimingsViewModel(),
        businessId = "6b160f5a1745705fd68f68b7",
        mode = TimingsScreenMode.ADD_ITEMS
    )
}
