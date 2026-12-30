package com.example.adminapp.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.adminapp.model.data.MenuItem
import com.example.adminapp.model.data.RestaurantSession
import com.example.adminapp.ui.state.MenuUiState
import com.example.adminapp.ui.theme.BadgeLabel
import com.example.adminapp.ui.theme.CardAddress
import com.example.adminapp.ui.theme.CardTitle
import com.example.adminapp.ui.theme.ErrorRed
import com.example.adminapp.ui.theme.SmallButtonLabel
import com.example.adminapp.ui.theme.TextLink
import com.example.adminapp.utils.extensions.formatPrice
import com.example.adminapp.utils.extensions.servedTimes

private val CardShape = RoundedCornerShape(28.dp)
private val PhotoShape =
    RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 12.dp, bottomEnd = 12.dp)

/** What the top right corner of an item card shows. */
enum class MenuItemMark { EDIT, TO_PROOFREAD, PROOFREAD }

/** Heading and the item cards, scrolling together. */
@Composable
fun MenuItemList(
    heading: String,
    subtitle: String,
    state: MenuUiState,
    onLoadImage: (MenuItem) -> Unit,
    markFor: (MenuItem) -> MenuItemMark,
    onItemClick: (MenuItem) -> Unit,
    headingAction: (@Composable () -> Unit)? = null
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, top = 20.dp, end = 12.dp, bottom = 20.dp)
    ) {
        item {
            PageHeading(
                heading = heading,
                subtitle = subtitle,
                action = headingAction,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 16.dp)
            )
        }
        items(state.menuItems, key = { it.id }) { item ->
            val imageId = item.images.lastOrNull()?.id
            LaunchedEffect(item.id, imageId) { onLoadImage(item) }
            MenuCard(
                item = item,
                sessions = state.sessions,
                image = state.imageMap[item.id],
                mark = markFor(item),
                onClick = { onItemClick(item) },
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }
    }
}

@Composable
private fun MenuCard(
    item: MenuItem,
    sessions: List<RestaurantSession>,
    image: Bitmap?,
    mark: MenuItemMark,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardShadow(CardShape)
            .background(Color.White)
            .clickable(onClick = onClick)
            .heightIn(min = 124.dp)
            .padding(start = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RestaurantPhoto(bitmap = image, size = 109.dp, shape = PhotoShape)
        Spacer(Modifier.width(13.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VegMark(isVeg = item.menutype.equals("VEG", ignoreCase = true))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = item.name,
                    style = CardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Mark(mark)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = item.description.orEmpty(),
                style = CardAddress,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Prices(item)
            Spacer(Modifier.height(9.dp))
            if (item.isAvailable == false) {
                Text(text = "Currently Unavailable", style = CardAddress, color = ErrorRed)
            } else {
                Text(
                    text = item.servedTimes(sessions),
                    style = CardAddress,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun Prices(item: MenuItem) {
    val full = "₹" + formatPrice(item.price).ifEmpty { "0" }
    val half = formatPrice(item.halfPlatePrice)
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (item.isHalfPlateEnabled == true && half.isNotEmpty()) {
            Text(text = "Full", style = CardAddress)
            Spacer(Modifier.width(5.dp))
            Text(text = full, style = SmallButtonLabel)
            Spacer(Modifier.width(16.dp))
            Text(text = "Half", style = CardAddress)
            Spacer(Modifier.width(5.dp))
            Text(text = "₹$half", style = SmallButtonLabel)
        } else {
            Text(text = full, style = SmallButtonLabel)
        }
    }
}

@Composable
private fun Mark(mark: MenuItemMark) {
    when (mark) {
        MenuItemMark.EDIT -> Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(text = "Edit", style = TextLink)
        }

        MenuItemMark.TO_PROOFREAD -> Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = "Not proofread",
            tint = Color.Black,
            modifier = Modifier.size(24.dp)
        )

        MenuItemMark.PROOFREAD -> Row(verticalAlignment = Alignment.CenterVertically) {
            TickBox(checked = true, size = 19.dp)
            Spacer(Modifier.width(5.dp))
            Text(text = "Proofread", style = BadgeLabel)
        }
    }
}
