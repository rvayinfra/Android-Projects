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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.adminapp.model.data.Restaurant
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.CardAddress
import com.example.adminapp.ui.theme.CardStatus
import com.example.adminapp.ui.theme.CardTitle
import com.example.adminapp.ui.theme.PlaceholderGrey

private val CardShape = RoundedCornerShape(28.dp)
private val PhotoShape =
    RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 12.dp, bottomEnd = 12.dp)

/** Soft shadow of the white cards in the design. */
fun Modifier.cardShadow(shape: Shape): Modifier {
    val color = Color.Black.copy(alpha = 0.5f)
    return shadow(6.dp, shape, ambientColor = color, spotColor = color)
}

/** Restaurant card on Home. [status] is the last line, which depends on the tab. */
@Composable
fun RestaurantCard(
    restaurant: Restaurant,
    imageBitmap: Bitmap?,
    isDeleting: Boolean,
    deleteEnabled: Boolean,
    onDeleteClick: (() -> Unit)?,
    onClick: () -> Unit,
    status: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isDeleting) 0.5f else 1f)
            .cardShadow(CardShape)
            .background(Color.White)
            .clickable(enabled = !isDeleting, onClick = onClick)
            .heightIn(min = 108.dp)
            .padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RestaurantPhoto(bitmap = imageBitmap, size = 93.dp, shape = PhotoShape)
        Spacer(Modifier.width(13.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp, bottom = 12.dp)
        ) {
            Text(
                text = restaurant.name,
                style = CardTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = restaurant.location,
                style = CardAddress,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            status()
        }
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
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
fun CardStatusText(text: String, muted: Boolean = false) {
    Text(
        text = text,
        style = CardStatus,
        color = if (muted) PlaceholderGrey else Color.Black,
        maxLines = 1
    )
}

/** Star and rating, then "Open Now" or "Closed" when the server said which. */
@Composable
fun RatingAndOpenStatus(restaurant: Restaurant) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = "Rating",
            tint = BrandAmber,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(5.dp))
        CardStatusText(restaurant.rating.toString())

        val isOpen = if (restaurant.temporarilyClosed) false else restaurant.isOpenNow
        if (isOpen != null) {
            Box(
                Modifier
                    .padding(horizontal = 8.dp)
                    .size(4.dp)
                    .background(PlaceholderGrey, CircleShape)
            )
            CardStatusText(
                text = when {
                    isOpen -> "Open Now"
                    restaurant.temporarilyClosed -> "Temporarily Closed"
                    else -> "Closed"
                },
                muted = !isOpen
            )
        }
    }
}

/** The photo cropped to a square, or an amber tile with a fork and knife. */
@Composable
fun RestaurantPhoto(bitmap: Bitmap?, size: Dp, shape: Shape) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(BrandAmber),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = remember(bitmap) { bitmap.asImageBitmap() },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Restaurant,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}
