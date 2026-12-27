package com.example.restaurantapp.components

import android.app.TimePickerDialog
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.utils.RestaurantTimings

/** "[08:00] – [22:00] (next day)"; each time opens a 24-hour picker. */
@Composable
fun TimeRangeRow(
    open: String,
    close: String,
    enabled: Boolean,
    onChange: (open: String, close: String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        TimeField(time = open, enabled = enabled, onTimePicked = { onChange(it, close) })
        Text("  –  ", style = MaterialTheme.typography.bodyMedium)
        TimeField(time = close, enabled = enabled, onTimePicked = { onChange(open, it) })
        if (RestaurantTimings.endsNextDay(open, close)) {
            Spacer(Modifier.width(8.dp))
            Text("(next day)", style = MaterialTheme.typography.bodySmall, color = Color.DarkGray)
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
