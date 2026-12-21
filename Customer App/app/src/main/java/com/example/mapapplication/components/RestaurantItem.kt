package com.example.mapapplication.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.R
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTextStyles
import com.example.mapapplication.utility.toDistanceText
import com.example.mapapplication.utility.toTitleCase

/** Shape and border of the white list cards (restaurants here, dishes on the menu screen). */
internal val ListCardShape = RoundedCornerShape(16.dp)
internal val ListCardBorder = Color(0xFFEDEDED)
private val CardShape = ListCardShape
private val ImageShape = RoundedCornerShape(12.dp)
private val CardBorder = ListCardBorder
private val HighlightBackground = Color(0xFFFFF6E0)
private val ImagePlaceholder = Color(0xFFF2F2F2)
private val ImageSize = 84.dp

/**
 * Card title with Poppins' extra space above the letters trimmed, so the name's
 * top sits level with the photo's top edge instead of a few dp below it.
 */
private val NameStyle = AppTextStyles.RestaurantName.copy(
    lineHeight = 22.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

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
                // Row height = tallest child's natural height (the photo, or the text
                // column with a large font), so the text column can fill it
                .height(IntrinsicSize.Min)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            RestaurantImage(item)

            Spacer(Modifier.width(14.dp))

            // Same height as the photo: name lines up with the photo's top edge,
            // ETA with its bottom edge. The name and ETA each get an equal-height
            // slot, so the rating/distance row sits exactly in the middle even
            // though the name line is taller than the ETA line.
            Column(
                modifier = Modifier
                    .weight(1f)
                    // Fills the Row, which is as tall as the photo or, with a large
                    // system font, as tall as the text needs (never cut off)
                    .fillMaxHeight()
                    .padding(bottom = 2.dp)
            ) {

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.TopStart
                ) {
                    Text(
                        text = item.name.toTitleCase(),
                        style = NameStyle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // TODO: no rating in the business API yet; same placeholder as before
                    MetaText(Icons.Filled.Star, "4.2")
                    Text(
                        text = "  ·  ",
                        style = AppTextStyles.RestaurantMeta
                    )
                    MetaText(Icons.Outlined.LocationOn, item.distanceInMeters.toDistanceText())
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.BottomStart
                ) {
                    MetaText(Icons.Outlined.Schedule, item.etaLabel())
                }
            }

            Spacer(Modifier.width(8.dp))

            // "❯" from the Home design. The drawable's stroke only spans 14 of its 24
            // viewport units, so 36dp gives a glyph about 21dp tall, as in the design.
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = "Open ${item.name.orEmpty()}",
                tint = AppColors.Black,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

@Composable
private fun RestaurantImage(item: RecyclerData) {
    val imageModifier = Modifier
        .size(ImageSize)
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
