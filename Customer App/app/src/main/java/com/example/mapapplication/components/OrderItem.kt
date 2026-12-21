package com.example.mapapplication.components
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.model.responses.OrdersListItem
import com.example.mapapplication.utility.toTitleCase

@Composable
fun OrderItem(order: OrdersListItem) {

    var expanded by remember { mutableStateOf(false) }

    val items = order.items?.filterNotNull() ?: emptyList()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(modifier = Modifier.padding(12.dp)) {

            //  Restaurant Name
            Text(
                text = order.businessName.toTitleCase(),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            //  Items
            val displayItems = if (expanded || items.size <= 2) {
                items
            } else {
                items.take(2)
            }

            Text(
                text = displayItems.joinToString("\n") {
                    "${it.quantity ?: 0} x ${it.name.toTitleCase()}"
                }
            )

            if (items.size > 2) {
                val remaining = items.size - 2

                Text(
                    text = if (expanded) "Show less" else "+$remaining more",
                    color = Color(0xFF2E7D32),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable { expanded = !expanded }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            //  Status + Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                val (statusText, bgColor) = when (order.orderStatus?.lowercase()) {
                    "completed" -> "COMPLETED" to Color(0xFFC8E6C9)
                    "cancelled" -> "CANCELLED" to Color(0xFFFFCDD2)
                    "accepted" -> "ACCEPTED" to Color(0xFFFFE0B2)
                    else -> (order.orderStatus ?: "") to Color.LightGray
                }

                Text(
                    text = statusText,
                    modifier = Modifier
                        .background(bgColor, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "₹${String.format("%.1f", order.finalPrice)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}