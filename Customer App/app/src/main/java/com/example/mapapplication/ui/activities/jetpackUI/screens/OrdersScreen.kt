package com.example.mapapplication.ui.activities.jetpackUI.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mapapplication.components.OrderItem
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.utility.Constants
import com.example.mapapplication.utility.SharedPrefManager
import com.example.mapapplication.viewmodel.OrdersViewModel1

@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel1,
    onBack: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchOrders(
            SharedPrefManager.getStringPreference(Constants.USER_ID)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Brand)
            .systemBarsPadding()
    ) {

        // 🔹 Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "My Orders",
                style = MaterialTheme.typography.titleMedium
            )
        }

        // 🔹 Orders List
        LazyColumn(
            modifier = Modifier.padding(12.dp)
        ) {
            items(orders) { order ->
                OrderItem(order)
            }
        }
    }
}