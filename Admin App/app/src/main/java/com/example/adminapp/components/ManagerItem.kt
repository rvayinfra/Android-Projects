package com.example.adminapp.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Divider
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.adminapp.model.data.Manager

@Composable
fun ManagerItem(manager: Manager) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Name and Email
            Column(
                modifier = Modifier
                    .weight(0.6f) // 70% of width
                    .padding(end = 8.dp)
            ) {
                LabeledText(text = manager.name, style = MaterialTheme.typography.bodyMedium)
                manager.email?.let {
                    LabeledText(text = it, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Right: Role
            Box(
                modifier = Modifier
                    .weight(0.4f) // 30% of width
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                manager.role?.let {
                    LabeledText(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}