package com.example.adminapp.components

import android.app.TimePickerDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.adminapp.model.request.TimeSlot
import com.example.adminapp.utils.RestaurantTimings

/**
 * List of daily open–close slots with add/remove. Used on Restaurant Details (create flow)
 * and on the Edit Timings screen.
 */
@Composable
fun OperatingHoursEditor(
    slots: List<TimeSlot>,
    enabled: Boolean,
    onSlotChange: (Int, TimeSlot) -> Unit,
    onAddSlot: () -> Unit,
    onRemoveSlot: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        slots.forEachIndexed { index, slot ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                TimeRangeRow(
                    label = "Slot ${index + 1}",
                    open = slot.open,
                    close = slot.close,
                    enabled = enabled,
                    onChange = { open, close -> onSlotChange(index, TimeSlot(open, close)) },
                    modifier = Modifier.weight(1f)
                )
                if (slots.size > 1) {
                    IconButton(onClick = { onRemoveSlot(index) }, enabled = enabled) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove slot ${index + 1}")
                    }
                }
            }
        }
        TextButton(onClick = onAddSlot, enabled = enabled) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Add slot")
        }
    }
}

/** "Label   [08:00] – [22:00] (next day)"; each time opens a 24-hour picker. */
@Composable
fun TimeRangeRow(
    label: String,
    open: String,
    close: String,
    enabled: Boolean,
    onChange: (open: String, close: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            TimeField(time = open, enabled = enabled, onTimePicked = { onChange(it, close) })
            Text("  –  ", style = MaterialTheme.typography.bodyMedium)
            TimeField(time = close, enabled = enabled, onTimePicked = { onChange(open, it) })
            if (RestaurantTimings.endsNextDay(open, close)) {
                Spacer(Modifier.width(8.dp))
                Text("(next day)", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
            }
        }
    }
}

@Composable
private fun TimeField(time: String, enabled: Boolean, onTimePicked: (String) -> Unit) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .border(1.dp, if (enabled) Color.Gray else Color.LightGray, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled) {
                val (h, m) = RestaurantTimings.parseHhMm(time)
                TimePickerDialog(
                    context,
                    { _, hour, minute -> onTimePicked(RestaurantTimings.toHhMm(hour, minute)) },
                    h, m, /* is24HourView = */ true
                ).show()
            }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(time, style = MaterialTheme.typography.bodyLarge, color = if (enabled) Color.Black else Color.Gray)
    }
}
