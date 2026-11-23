package com.example.restaurantapp.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.restaurantapp.utils.enums.BillingFilter
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun BillingFilterDropdown(
    selected: BillingFilter,
    startDate: LocalDate?,
    endDate: LocalDate?,
    selectedDate: LocalDate?,
    onSelected: (BillingFilter) -> Unit,
    onDateRangeSelected: (LocalDate, LocalDate) -> Unit,
    onSingleDateSelected: (LocalDate) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showDateRangePicker by remember { mutableStateOf(false) }
    var showSingleDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

    var pendingFilter by remember { mutableStateOf<BillingFilter?>(null) }

    Box {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }   // 👈 entire row clickable
        ) {
            OutlinedTextField(
                value = when (selected) {

                    BillingFilter.SelectDate -> {
                        selectedDate?.format(dateFormatter) ?: "Select Date"
                    }

                    BillingFilter.DateRange -> {
                        if (startDate != null && endDate != null)
                            "${startDate.format(dateFormatter)} to ${endDate.format(dateFormatter)}"
                        else
                            "Select Date Range"
                    }

                    else -> selected.label
                },
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                readOnly = true,
                trailingIcon = {
                    Icon(
                        Icons.Default.ArrowDropDown,
                        contentDescription = null
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            BillingFilter.entries.forEach { filter ->
                DropdownMenuItem(
                    text = { Text(filter.label) },
                    onClick = {
                        expanded = false

                        when (filter) {
                            BillingFilter.SelectDate -> {
                                pendingFilter = BillingFilter.SelectDate
                                showSingleDatePicker = true
                            }

                            BillingFilter.DateRange -> {
                                pendingFilter = BillingFilter.DateRange
                                showDateRangePicker = true
                            }

                            else -> {
                                // Non-date filters can update immediately
                                onSelected(filter)
                            }
                        }
                    }
                )
            }
        }
    }

    if (showDateRangePicker) {
        ShowCustomDateRangePicker(
            onDismiss = {
                showDateRangePicker = false
                pendingFilter = null
            },
            onSelected = { start, end ->
                showDateRangePicker = false
                pendingFilter = null

                onSelected(BillingFilter.DateRange)
                onDateRangeSelected(start, end)
            }
        )
    }

    if (showSingleDatePicker) {
        SingleDatePicker(
            onDismiss = {
                showSingleDatePicker = false
                pendingFilter = null
            },
            onDateSelected = { date ->
                showSingleDatePicker = false
                pendingFilter = null

                onSelected(BillingFilter.SelectDate)
                onSingleDateSelected(date)
            }
        )
    }
}
