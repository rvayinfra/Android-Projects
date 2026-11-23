package com.example.restaurantapp.components

import android.R.attr.start
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.restaurantapp.model.response.OrdersListItem
import kotlin.random.Random

@Composable
fun OrderCard(
    order: OrdersListItem,
    isExpanded: Boolean,
    onExpandClick: () -> Unit,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onReady: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    eta: Double?,
) {
    // --- Outer Background (thick grey) ---
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFFE0E0E0), RoundedCornerShape(16.dp)) // Thick grey background
            .padding(4.dp) // Space between outer grey and inner white card
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .clickable { onExpandClick() },
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {

                // --- Order Header ---
                LabeledText(
                    text = "Order No : ${order.orderId ?: "--"}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textColor = Color.Black
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LabeledText(
                        text = "No of Items: ${order.items?.size ?: 0}",
                        textColor = Color.Gray,
                        fontSize = 14.sp
                    )

                    LabeledText(
                        text = "Max Prep Time: 32 mins",
                        textColor = Color.Gray,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))


                if (!isExpanded) {
                    order.items?.take(2)?.forEach { item ->
                        if (item != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LabeledText(
                                    text = item.name ?: "",
                                    fontSize = 10.sp,
                                    textColor = Color.Black
                                )
                            }
                        }
                    }

                    // If there are more than 2 items, show an ellipsis (...)
                    if ((order.items?.size ?: 0) > 2) {
                        LabeledText(
                            text = "...",
                            textColor = Color.Gray,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // --- Expand/Collapse Icon (thick style) ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LabeledText(
                       // text = "ETA ${Random.nextInt(10, 60)} Minutes",
                        text = "ETA ${eta ?: "--"} Minutes",
                        fontWeight = FontWeight.Bold,
                        textColor = Color.Black
                    )

                    IconButton(
                        onClick = onExpandClick,
                        modifier = Modifier
                            .background(Color(0xFFE0E0E0), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded)
                                Icons.Filled.KeyboardArrowUp
                            else
                                Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // --- Expanded Section ---
                AnimatedVisibility(visible = isExpanded) {
                    Column(modifier = Modifier.padding(top = 8.dp)) {

                        Divider(color = Color.LightGray, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(8.dp))



                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            // LEFT – ITEMS LIST
                            Column(modifier = Modifier.weight(1f)) {
                                order.items?.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.Start,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LabeledText(
                                            text = item?.name ?: "",
                                            fontSize = 12.sp,
                                            textColor = Color.Black
                                        )
                                        LabeledText(
                                            text = "-",
                                            fontSize = 12.sp,
                                            textColor = Color.Black
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))  // only small gap

                                        LabeledText(
                                            text = "${item?.quantity ?: 0} Nos",
                                            fontSize = 12.sp,
                                            textColor = Color.DarkGray
                                        )
                                    }
                                }
                            }

                            // RIGHT – ACCEPT / REJECT (VERTICAL)

                            when (order.orderStatus?.uppercase()) {
                                "CREATED" -> {
                                    Column(
                                        modifier = Modifier
                                            .padding(start = 12.dp)
                                            .width(90.dp),    // fixed width like screenshot
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        PrimaryButton(
                                            onClick = onAccept,
                                            text = "Accept",
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        PrimaryButton(
                                            onClick = onReject,
                                            text = "Reject",
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                "ACCEPTED" -> {
                                    PrimaryButton(
                                        onClick = onReady,    // now becomes "Ready"
                                        text = "Ready",
                                        modifier = Modifier
                                            .padding(start = 12.dp)
                                            .width(90.dp)
                                            .fillMaxWidth()
                                    )
                                }
                                "PREPARED" -> {
                                    PrimaryButton(
                                        onClick = onComplete,    // now becomes "Ready"
                                        text = "Complete",
                                        modifier = Modifier
                                            .padding(start = 12.dp)
                                            .width(100.dp)
                                            .fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}