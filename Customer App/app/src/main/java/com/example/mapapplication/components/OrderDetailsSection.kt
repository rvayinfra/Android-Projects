package com.example.mapapplication.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.viewmodel.HomeViewModel1

@Composable
fun OrderDetailsSection(
    state: HomeViewModel1.HomeUiState
) {

    val order = state.orderDetails ?: return
    val orderStatus = state.orderStatus

    var showItemsDialog by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        // =========================================================
        // TOP ETA + DISTANCE
        // =========================================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {

            // Distance
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Text(
                        "Distance",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )

                    Text(
                        state.distanceText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Blue
                    )
                }
            }

            // ETA
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {

                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    Text(
                        "You'll reach in",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )

                    Text(
                        state.etaText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                }
            }
        }

        Divider()

        // =========================================================
        // SCROLLABLE CONTENT
        // =========================================================

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // =====================================================
            // ORDER STATUS CARD
            // =====================================================

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3E0)
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "ORDER STATUS",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = orderStatus ?: "--",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (orderStatus?.lowercase()) {

                            "completed" -> Color(0xFF4CAF50)

                            "preparing" -> Color(0xFFFF9800)

                            "accepted" -> Color(0xFF2196F3)

                            "ready" -> Color(0xFF9C27B0)

                            else -> Color.Black
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // =====================================================
            // TITLE
            // =====================================================

            Text(
                text = "Order Summary",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // =====================================================
            // RESTAURANT ROW
            // =====================================================

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            Color.LightGray,
                            RoundedCornerShape(8.dp)
                        )
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        order.restaurantName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Text(
                        order.address ?: "",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "View items (${order.totalItemCount})",
                    color = Color.Blue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        showItemsDialog = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider()

            Spacer(modifier = Modifier.height(12.dp))

            // =====================================================
            // TOTAL AMOUNT
            // =====================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Total Amount",
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp
                )

                Text(
                    "₹ ${order.totalAmount}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // =====================================================
            // OTP CARD
            // =====================================================

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {

                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            "OTP",
                            fontSize = 12.sp,
                            color = Color.Blue
                        )

                        Text(
                            state.otp ?: "--",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = Color.Blue
                        )
                    }

                    Text(
                        "Show this to restaurant",
                        fontSize = 11.sp,
                        color = Color.Blue
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // =============================================================
    // ORDERED ITEMS DIALOG
    // =============================================================

    if (showItemsDialog) {

        AlertDialog(
            onDismissRequest = {
                showItemsDialog = false
            },

            title = {
                Text(
                    "Ordered Items",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                LazyColumn {

                    items(order.orderedItems ?: emptyList()) { item ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = item.itemName ?: "",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = "${item.plateType} × ${item.quantity}",
                                        color = Color.Gray,
                                        fontSize = 12.sp
                                    )
                                }

                                Text(
                                    text = "₹${item.rowTotal}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Divider()
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showItemsDialog = false
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }
}


/*
@Composable
fun OrderDetailsSection(
    state: HomeViewModel1.HomeUiState
) {
    val order = state.orderDetails ?: return

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {

        //  Distance + ETA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {

            // Distance
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Distance", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        state.distanceText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Blue
                    )
                }
            }

            // ETA
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("You'll reach in", fontSize = 10.sp, color = Color.Gray)
                    Text(
                        state.etaText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                }
            }
        }

        Divider()

        //  Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // Title
            Text(
                text = "Order Summary",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            //  Restaurant Row
            Row(verticalAlignment = Alignment.CenterVertically) {

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.LightGray)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        order.restaurantName ?: "",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Text(
                        "Restaurant location",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "View items (${order.totalItemCount})",
                    color = Color.Blue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        // 👉 You can expose callback later if needed
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(12.dp))

            //  Total Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Total Amount",
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp
                )

                Text(
                    "₹ ${order.totalAmount}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            //  OTP CARD
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "OTP",
                            fontSize = 12.sp,
                            color = Color.Blue
                        )

                        Text(
                            state.otp?: "--", // ⚠️ replace with OTP when you connect it
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = Color.Blue
                        )
                    }

                    Text(
                        "Show this to restaurant",
                        fontSize = 11.sp,
                        color = Color.Blue
                    )
                }
            }
        }
    }
}*/
