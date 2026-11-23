package com.example.restaurantapp.ui.screens.bottomTabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.components.OrderCard
import com.example.restaurantapp.ui.state.HomeUiState
import com.example.restaurantapp.ui.theme.VeryLightGrey

@Composable
fun HomeTabContent(
    uiState: HomeUiState,
    onExpandCollapse: (String) -> Unit
) {
   /* Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VeryLightGrey)
            .padding(16.dp)
    ) {
        when {
            uiState.ordersLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

            uiState.ordersError != null -> Text(
                text = uiState.ordersError,
                color = Color.Red,
                modifier = Modifier.align(Alignment.Center)
            )

            uiState.orders.isEmpty() -> Text(
                text = "No new orders available",
                color = Color.Gray,
                modifier = Modifier.align(Alignment.Center)
            )

            else -> LazyColumn(
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(uiState.orders) { order ->
                    val isExpanded = uiState.expandedOrderId == order.orderId
                    OrderCard(
                        order = order,
                        isExpanded = isExpanded,
                        onExpandClick = { onExpandCollapse(order.orderId ?: "") },
                        onAccept = { *//* TODO *//* },
                        onReject = { *//* TODO *//* }
                    )
                }
            }
        }
    }*/
}