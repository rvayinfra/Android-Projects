package com.example.restaurantapp.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.model.data.MenuItem


@Composable
fun MenuItemCard(
    menuItem: MenuItem,
    imageBitmap: Bitmap?,
    onClick: () -> Unit
) {
    val isAvailable = menuItem.isAvailable == true

    val textColor = if (isAvailable) {
        Color.Black
    } else {
        Color.Gray
    }

    val imageAlpha = if (isAvailable) 1f else 0.4f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .then(
                Modifier.clickable { onClick() }
            ),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAvailable) {
                Color.White
            } else {
                Color(0xFFF5F5F5)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Item Image
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap.asImageBitmap(),
                        contentDescription = "Menu Item Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(imageAlpha)
                    )
                } else {
                    Text(
                        text = "Img",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Item Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = menuItem.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor
                )

                Text(
                    text = menuItem.description ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isAvailable) {
                        Color.DarkGray
                    } else {
                        Color.LightGray
                    }
                )

                // Availability label
                if (!isAvailable) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Currently Unavailable",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD32F2F)
                    )
                }
            }

            // Price
            Text(
                text = "$${menuItem.price}",
                style = MaterialTheme.typography.bodyLarge,
                color = textColor
            )
        }
    }
}
/*
@Composable
fun MenuItemCard(
    menuItem: MenuItem,  // replace with your actual menu item data class
    imageBitmap: Bitmap?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap.asImageBitmap(),
                        contentDescription = "Menu Item Image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "Img",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = menuItem.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text(text = menuItem.description ?: "", style = MaterialTheme.typography.bodyMedium, color = Color.Black)
            }

            // Optionally, show price or rating or other info on right side
            Text(
                text = "$${menuItem.price}",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black
            )
        }
    }
}*/
