package com.example.restaurantapp.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowCustomDateRangePicker(
    onDismiss: () -> Unit,
    onSelected: (LocalDate, LocalDate) -> Unit
) {
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Date Range") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                ClickableDateField(
                    label = "Start Date",
                    value = startDate?.format(formatter) ?: "",
                    onClick = { showStartPicker = true }
                )
                ClickableDateField(
                    label = "End Date",
                    value = endDate?.format(formatter) ?: "",
                    onClick = { showEndPicker = true }
                )
               /* Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStartPicker = true }
                ) {
                    OutlinedTextField(
                        value = startDate?.format(formatter) ?: "",
                        onValueChange = {},
                        label = { Text("Start Date") },
                        readOnly = true,
                        enabled = false,          // 👈 IMPORTANT
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEndPicker = true }
                ) {
                    OutlinedTextField(
                        value = endDate?.format(formatter) ?: "",
                        onValueChange = {},
                        label = { Text("End Date") },
                        readOnly = true,
                        enabled = false,          // 👈 IMPORTANT
                        modifier = Modifier.fillMaxWidth()
                    )
                }*/
            }
        },
        confirmButton = {
            TextButton(
                enabled = startDate != null && endDate != null,
                onClick = {
                    onSelected(startDate!!, endDate!!)
                    onDismiss()
                }
            ) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showStartPicker) {
        SingleDatePicker(
            onDismiss = { showStartPicker = false },
            onDateSelected = {
                startDate = it
                showStartPicker = false
            }
        )
    }

    if (showEndPicker) {
        SingleDatePicker(
            onDismiss = { showEndPicker = false },
            onDateSelected = {
                endDate = it
                showEndPicker = false
            }
        )
    }
}


/*
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDateRangePicker(
    onDismiss: () -> Unit,
    onSelected: (LocalDate, LocalDate) -> Unit
) {
    val pickerState = rememberDateRangePickerState()

    DatePickerDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {

            TextButton(
                onClick = {
                    val startMillis = pickerState.selectedStartDateMillis
                    val endMillis = pickerState.selectedEndDateMillis

                    // Ensure both dates selected
                    if (startMillis != null && endMillis != null) {

                        val start = Instant.ofEpochMilli(startMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()

                        val end = Instant.ofEpochMilli(endMillis)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()

                        onSelected(start, end)
                    }

                    onDismiss()
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Cancel")
            }
        }
    ) {
        DateRangePicker(state = pickerState)
    }
}*/
