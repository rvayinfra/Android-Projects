package com.example.adminapp.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.adminapp.model.data.Manager

/**
 * A manager row. [onDeleteClick] null hides the delete button; [isDeleting] swaps it for a
 * spinner while the delete call runs.
 */
@Composable
fun ManagerItem(
    manager: Manager,
    isDeleting: Boolean = false,
    deleteEnabled: Boolean = true,
    onDeleteClick: (() -> Unit)? = null
) {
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
                .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Name and Email
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .padding(end = 8.dp)
            ) {
                LabeledText(text = manager.name, style = MaterialTheme.typography.bodyMedium)
                manager.email?.let {
                    LabeledText(text = it, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Middle: Role
            Box(
                modifier = Modifier.weight(0.4f),
                contentAlignment = Alignment.Center
            ) {
                manager.role?.let {
                    LabeledText(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Right: Delete
            if (onDeleteClick != null) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = DeleteRed
                        )
                    } else {
                        IconButton(onClick = onDeleteClick, enabled = deleteEnabled) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete ${manager.name}",
                                tint = if (deleteEnabled) DeleteRed else Color.LightGray
                            )
                        }
                    }
                }
            }
        }
    }
}
