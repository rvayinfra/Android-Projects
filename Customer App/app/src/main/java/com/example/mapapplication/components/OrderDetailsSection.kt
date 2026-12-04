package com.example.mapapplication.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.viewmodel.HomeViewModel1
import java.util.Locale

private val DividerColor = Color(0xFFE6E6E6)

/**
 * Bottom 40% while an order is active: distance / ETA, order status + OTP,
 * order summary and total. Same layout for every status; only the status text changes.
 */
@Composable
fun OrderDetailsSection(
    state: HomeViewModel1.HomeUiState
) {

    val order = state.orderDetails ?: return

    var showItemsDialog by remember {
        mutableStateOf(false)
    }

    Column(modifier = Modifier.fillMaxSize()) {

    // Everything except the total scrolls (the 40% panel is short on many phones)…
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 16.dp)
    ) {

        // ---------------- Distance | You'll reach in ----------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            StatColumn(
                label = "Distance",
                value = state.distanceText,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(DividerColor)
            )
            StatColumn(
                label = "You'll reach in",
                value = state.etaText,
                modifier = Modifier.weight(1f)
            )
        }

        SectionDivider()

        // ---------------- Order status + OTP ----------------
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Order Status",
                color = AppColors.TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Share this OTP with the waiter",
                color = AppColors.TextSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = orderStatusLabel(state.orderStatus),
                color = AppColors.TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = state.otp?.takeIf { it.isNotBlank() && it != "null" } ?: "----",
                color = AppColors.TextPrimary,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 8.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = "You may choose to come back after some time to check the status and arrival time.",
            color = AppColors.TextSecondary,
            fontSize = 14.sp,
            lineHeight = 20.sp
        )

        SectionDivider()

        // ---------------- Order summary ----------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Order Summary",
                color = AppColors.TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "View items (${order.totalItemCount})",
                color = AppColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .clickable { showItemsDialog = true }
                    .padding(vertical = 4.dp)
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            text = order.restaurantName,
            color = AppColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        if (!order.address.isNullOrBlank()) {
            Text(
                text = order.address,
                color = AppColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }

        Spacer(Modifier.height(12.dp))
    }

    // …and the total is pinned to the bottom, always visible above the navigation bar
    HorizontalDivider(
        color = DividerColor,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total Amount",
                color = AppColors.TextPrimary,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = order.totalAmount.toRupees(),
                color = AppColors.TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // ---------------- Ordered items dialog ----------------
    if (showItemsDialog) {
        AlertDialog(
            onDismissRequest = { showItemsDialog = false },
            containerColor = AppColors.Background,
            title = {
                Text(
                    text = "Ordered Items",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(order.orderedItems) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.itemName,
                                    color = AppColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "${item.plateType.label()} × ${item.quantity}",
                                    color = AppColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                text = item.rowTotal.toRupees(),
                                color = AppColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        HorizontalDivider(color = DividerColor)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showItemsDialog = false }) {
                    Text("Close", color = AppColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun StatColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = AppColors.TextSecondary,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            color = AppColors.TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(
        color = DividerColor,
        modifier = Modifier.padding(vertical = 14.dp)
    )
}

/**
 * Backend status → label from the designs.
 * CREATED → Order Placed, ACCEPTED → Order Accepted, PREPARED → Ready to Serve,
 * COMPLETED → Completed (the order-completed dialog takes over right after).
 * No status yet (just ordered) shows "Order Placed".
 */
private fun orderStatusLabel(rawStatus: String?): String {
    return when (rawStatus?.trim()?.uppercase(Locale.ROOT)) {
        null, "", "CREATED" -> "Order Placed"
        "ACCEPTED" -> "Order Accepted"
        "PREPARED" -> "Ready to Serve"
        "COMPLETED" -> "Completed"
        else -> rawStatus.trim().lowercase(Locale.ROOT)
            .replaceFirstChar { it.titlecase(Locale.ROOT) }
    }
}

/** 771.75 → "₹771.75" */
private fun Double.toRupees(): String = "₹" + String.format(Locale.ENGLISH, "%.2f", this)

/** HALF → "Half plate" */
private fun Enum<*>.label(): String =
    name.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) } + " plate"
