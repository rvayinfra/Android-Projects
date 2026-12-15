package com.example.mapapplication.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForwardIos
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTextStyles
import com.example.mapapplication.utility.toDistanceText

private val CardShape = RoundedCornerShape(16.dp)
private val ImageShape = RoundedCornerShape(12.dp)
private val CardBorder = Color(0xFFEDEDED)
private val HighlightBackground = Color(0xFFFFF6E0)
private val ImagePlaceholder = Color(0xFFF2F2F2)

/** Restaurant card: photo · name · rating & distance · ETA · chevron. */
@Composable
fun RestaurantItem(
    item: RecyclerData,
    isHighlighted: Boolean,
    onClick: (RecyclerData) -> Unit
) {

    Card(
        onClick = { onClick(item) },
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) HighlightBackground else AppColors.Background
        ),
        // Marker tapped on the map → orange outline on the matching card
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.dp,
            color = if (isHighlighted) AppColors.Brand else CardBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isHighlighted) 6.dp else 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            RestaurantImage(item)

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = item.name.orEmpty(),
                    style = AppTextStyles.RestaurantName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // TODO: no rating in the business API yet; same placeholder as before
                    MetaText(Icons.Filled.Star, "4.2")
                    Text(
                        text = "  ·  ",
                        style = AppTextStyles.RestaurantMeta
                    )
                    MetaText(Icons.Outlined.LocationOn, item.distanceInMeters.toDistanceText())
                }

                Spacer(Modifier.height(6.dp))

                MetaText(Icons.Outlined.Schedule, item.etaLabel())
            }

            Spacer(Modifier.width(8.dp))

            // Tall, narrow "❯" (about 22dp high) as in the Home design
            Icon(
                imageVector = Icons.Rounded.ArrowForwardIos,
                contentDescription = "Open ${item.name.orEmpty()}",
                tint = AppColors.Black,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun RestaurantImage(item: RecyclerData) {
    val imageModifier = Modifier
        .size(84.dp)
        .clip(ImageShape)

    if (item.image != null) {
        Image(
            bitmap = item.image.asImageBitmap(),
            contentDescription = null,
            modifier = imageModifier,
            contentScale = ContentScale.Crop
        )
    } else {
        // Image still downloading
        Box(
            modifier = imageModifier.background(ImagePlaceholder),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Restaurant,
                contentDescription = null,
                tint = AppColors.TextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun MetaText(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AppColors.TextPrimary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = text,
            style = AppTextStyles.RestaurantMeta,
            maxLines = 1
        )
    }
}

/** "15 min" → "ETA 15 min"; the "ETA" placeholder (not calculated yet) → "ETA …". */
private fun RecyclerData.etaLabel(): String {
    val eta = estimatedTime.trim()
    return if (eta.isEmpty() || eta.equals("ETA", ignoreCase = true)) "ETA …" else "ETA $eta"
}
