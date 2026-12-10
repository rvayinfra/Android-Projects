package com.example.adminapp.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.adminapp.model.data.Restaurant
import com.example.adminapp.utils.enums.RestaurantStatus
import com.example.adminapp.utils.RestaurantTimings


/**
 * A restaurant card. [onDeleteClick] non-null adds a ⋮ menu with "Delete restaurant";
 * [isDeleting] dims the card and shows a spinner in place of the menu while the call runs.
 */
@Composable
fun RestaurantItem(
    restaurant: Restaurant,
    imageBitmap: Bitmap?,
    isDeleting: Boolean = false,
    deleteEnabled: Boolean = true,
    onDeleteClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .alpha(if (isDeleting) 0.5f else 1f)
            .clickable(enabled = !isDeleting) { onClick() },
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = if (onDeleteClick != null) 0.dp else 16.dp)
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
                        contentDescription = "Restaurant Image",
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
                Text(text = restaurant.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text(text = restaurant.location, style = MaterialTheme.typography.bodyMedium, color = Color.Black)
                AvailabilityBadge(restaurant)
            }

            Box(
                modifier = Modifier
                    .background(Color.Green, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("${restaurant.rating} ★", color = Color.White)
            }

            if (onDeleteClick != null) {
                RestaurantOverflowMenu(
                    isDeleting = isDeleting,
                    enabled = deleteEnabled,
                    onDeleteClick = onDeleteClick
                )
            }
        }
    }
}

@Composable
private fun RestaurantOverflowMenu(
    isDeleting: Boolean,
    enabled: Boolean,
    onDeleteClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.size(40.dp), contentAlignment = Alignment.Center) {
        if (isDeleting) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = DeleteRed
            )
        } else {
            IconButton(onClick = { expanded = true }, enabled = enabled) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More options",
                    tint = if (enabled) Color.DarkGray else Color.LightGray
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                DropdownMenuItem(
                    text = { Text("Delete restaurant", color = DeleteRed) },
                    leadingIcon = {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = DeleteRed)
                    },
                    onClick = {
                        expanded = false
                        onDeleteClick()
                    }
                )
            }
        }
    }
}

/**
 * "Temporarily closed" (with auto-reopen time if set), otherwise "Open now" / "Closed now" for
 * approved restaurants. Pending restaurants aren't live, so they get no badge.
 */
@Composable
private fun AvailabilityBadge(restaurant: Restaurant) {
    val (text, color) = when {
        restaurant.temporarilyClosed -> {
            val until = restaurant.reopenAt?.let { " · reopens ${RestaurantTimings.displayReopenAt(it)}" }.orEmpty()
            "Temporarily closed$until" to Color(0xFFD32F2F)
        }
        restaurant.status == RestaurantStatus.PENDING -> return
        restaurant.isOpenNow == true -> "Open now" to Color(0xFF2E7D32)
        restaurant.isOpenNow == false -> "Closed now" to Color.DarkGray
        else -> return
    }
    Box(
        modifier = Modifier
            .padding(top = 6.dp)
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

fun skeletonRestaurant() : Restaurant {
    return Restaurant(
        id = "1234",
        name = "Empire",
        location = "Bangalore",
        rating = 4.5f,
        status = RestaurantStatus.APPROVED,
    )
}
@Preview
@Composable
fun PreviewRestaurantItem(){
    RestaurantItem(
        restaurant = skeletonRestaurant(),
        onClick = {},
        imageBitmap = null
    )
}
/*
@Composable
fun RestaurantItem(restaurant: Restaurant) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(64.dp)
                    .background(Color.LightGray, RoundedCornerShape(8.dp))
            ) {
                Text("Img", modifier = Modifier.align(Alignment.Center), color = Color.DarkGray)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = restaurant.name, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                Text(text = restaurant.location, style = MaterialTheme.typography.bodyMedium, color = Color.Black)
            }

            Box(
                modifier = Modifier.background(Color.Green, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("${restaurant.rating} ★", color = Color.White)
            }
        }
    }
}*/
