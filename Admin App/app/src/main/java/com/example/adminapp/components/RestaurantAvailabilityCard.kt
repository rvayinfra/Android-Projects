package com.example.adminapp.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.state.RestaurantTimingsAction
import com.example.adminapp.ui.theme.appThemeColor
import com.example.adminapp.utils.RestaurantTimings
import com.example.adminapp.viewmodel.IRestaurantTimingsViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Profile-tab card for a created restaurant: edit timings, close temporarily, reopen now.
 * Temporary close is deliberately not part of the create-restaurant flow.
 */
@Composable
fun RestaurantAvailabilityCard(
    businessId: String,
    viewModel: IRestaurantTimingsViewModel,
    onEditTimings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val isWorking = uiState.inProgress == RestaurantTimingsAction.TEMPORARY_CLOSE

    var showCloseDialog by remember { mutableStateOf(false) }
    var showReopenDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        val message = uiState.errorMessage ?: uiState.successMessage
        if (message != null) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessages()
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Timings & Availability",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = when (uiState.isTemporarilyClosed) {
                    true -> uiState.reopenAt
                        ?.let { "Temporarily closed. Reopens automatically on ${RestaurantTimings.displayReopenAt(it)}." }
                        ?: "Temporarily closed until you reopen it."
                    false -> "Open. Customers can order during operating hours."
                    null -> "Close the restaurant for a while (holiday, maintenance) or reopen it."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (uiState.isTemporarilyClosed == true) Color.Red else Color.DarkGray
            )

            OutlinedButton(
                onClick = onEditTimings,
                enabled = !uiState.isBusy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(8.dp))
                Text("Edit operating hours & meal sessions", color = Color.Black)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(
                    text = "Close temporarily",
                    onClick = { showCloseDialog = true },
                    enabled = !uiState.isBusy,
                    containerColor = Color.Red,
                    contentColor = Color.White,
                    textPadding = PaddingValues(0.dp),
                    modifier = Modifier.weight(1f)
                )
                PrimaryButton(
                    text = "Reopen now",
                    onClick = { showReopenDialog = true },
                    enabled = !uiState.isBusy,
                    textPadding = PaddingValues(0.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            if (isWorking) {
                Text("Updating…", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
            }
        }
    }

    if (showCloseDialog) {
        TemporaryCloseDialog(
            onDismiss = { showCloseDialog = false },
            onConfirm = { reopenAtMillis ->
                showCloseDialog = false
                viewModel.closeTemporarily(businessId, reopenAtMillis)
            }
        )
    }

    if (showReopenDialog) {
        AlertDialog(
            onDismissRequest = { showReopenDialog = false },
            title = { Text("Reopen restaurant now?") },
            text = { Text("Customers will be able to order again during operating hours.") },
            confirmButton = {
                TextButton(onClick = {
                    showReopenDialog = false
                    viewModel.reopenNow(businessId)
                }) { Text("Reopen") }
            },
            dismissButton = {
                TextButton(onClick = { showReopenDialog = false }) { Text("Cancel") }
            }
        )
    }
}

/** Asks whether to reopen manually or automatically at a chosen date/time (India time). */
@Composable
private fun TemporaryCloseDialog(
    onDismiss: () -> Unit,
    onConfirm: (reopenAtMillis: Long?) -> Unit
) {
    val context = LocalContext.current
    var autoReopen by remember { mutableStateOf(false) }
    var reopenAtMillis by remember { mutableStateOf<Long?>(null) }

    val display = remember(reopenAtMillis) {
        reopenAtMillis?.let {
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
                .apply { timeZone = RestaurantTimings.INDIA_TIME_ZONE }
                .format(it)
        }
    }

    fun pickDateTime() {
        val cal = Calendar.getInstance(RestaurantTimings.INDIA_TIME_ZONE)
        reopenAtMillis?.let { cal.timeInMillis = it }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val picked = Calendar.getInstance(RestaurantTimings.INDIA_TIME_ZONE).apply {
                            set(year, month, day, hour, minute, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        reopenAtMillis = picked.timeInMillis
                    },
                    cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true
                ).show()
            },
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        ).apply { datePicker.minDate = System.currentTimeMillis() - 1000 }.show()
    }

    val canConfirm = !autoReopen || (reopenAtMillis ?: 0L) > System.currentTimeMillis()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Close restaurant temporarily") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Customers can't order while the restaurant is closed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )
                ReopenOption(
                    text = "Until I reopen it",
                    selected = !autoReopen,
                    onSelect = { autoReopen = false }
                )
                ReopenOption(
                    text = "Reopen automatically at a set time",
                    selected = autoReopen,
                    onSelect = {
                        autoReopen = true
                        if (reopenAtMillis == null) pickDateTime()
                    }
                )
                if (autoReopen) {
                    TextButton(onClick = { pickDateTime() }) {
                        Text(display ?: "Pick date & time", color = Color.Black)
                    }
                    if (reopenAtMillis != null && !canConfirm) {
                        Text("Pick a time in the future.", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(if (autoReopen) reopenAtMillis else null) },
                enabled = canConfirm
            ) { Text("Close restaurant", color = if (canConfirm) Color.Red else Color.Gray) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun ReopenOption(text: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect)
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(selectedColor = appThemeColor)
        )
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
