package com.example.restaurantapp.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.R
import com.example.restaurantapp.ui.theme.BadgeLabel
import com.example.restaurantapp.ui.theme.BrandAmber
import com.example.restaurantapp.ui.theme.DisabledFill
import com.example.restaurantapp.ui.theme.HeaderName
import com.example.restaurantapp.ui.theme.NavLabel
import com.example.restaurantapp.ui.theme.SecondaryTextGrey
import com.example.restaurantapp.ui.theme.TabLabel

/** Order tabs; [route] is the value of `HomeUiState.selectedStatusRoute`. */
enum class OrderTab(
    val route: String,
    val title: String,
    val icon: ImageVector,
    /** Order status counted in the black badge, or null for no badge. */
    val badgeStatus: String?,
    val emptyHeading: String,
    val emptyMessage: String
) {
    NEW(
        "order_list", "New", Icons.Outlined.Notifications, "CREATED",
        "No New Orders", "New orders will appear here."
    ),
    PREPARING(
        "in_process", "Preparing", Icons.Rounded.Schedule, "ACCEPTED",
        "No Orders in Preparation", "Accepted orders will appear here."
    ),
    READY(
        "ready", "Ready", Icons.Outlined.ShoppingBag, "PREPARED",
        "No Ready Orders", "Orders marked as ready will appear here."
    ),
    COMPLETED(
        "completed", "Completed", Icons.Rounded.Check, null,
        "No Completed Orders", "Completed orders will appear here."
    )
}

/** Amber band, 192 high from the top of the screen: logo, restaurant name and the order tabs. */
@Composable
fun OrdersHeader(
    restaurantName: String,
    selectedTab: OrderTab,
    badgeCount: (OrderTab) -> Int,
    onTabSelected: (OrderTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .background(BrandAmber)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_rvay),
            contentDescription = "rVay",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .offset(x = 16.dp, y = 52.dp)
                .size(120.dp, 47.dp)
        )
        Text(
            text = restaurantName,
            style = HeaderName,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(start = 152.dp, top = 63.dp, end = 20.dp)
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(78.dp)
                .selectableGroup()
        ) {
            OrderTab.entries.forEach { tab ->
                TabItem(
                    tab = tab,
                    selected = tab == selectedTab,
                    badge = badgeCount(tab),
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: OrderTab,
    selected: Boolean,
    badge: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (selected) Color.Black else SecondaryTextGrey
    Box(
        modifier = modifier
            .fillMaxHeight()
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = tab.title,
                style = TabLabel,
                color = color,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.wrapContentWidth(unbounded = true)
            )
        }
        if (badge > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = 18.dp, y = 2.dp)
                    .sizeIn(minWidth = 20.dp, minHeight = 20.dp)
                    .background(Color.Black, CircleShape)
                    .padding(horizontal = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (badge > 99) "99+" else "$badge", style = BadgeLabel, maxLines = 1)
            }
        }
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.Black, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            )
        }
    }
}

enum class MainTab(val label: String, val icon: ImageVector) {
    ORDERS("Orders", Icons.Outlined.ShoppingBag),
    MENU("Menu", Icons.Rounded.Restaurant),
    BILLING("Billing", Icons.Outlined.Receipt),
    PROFILE("Profile", Icons.Outlined.Person)
}

/** Bottom menu, 88 high; taller when the phone has navigation buttons. */
@Composable
fun MainBottomBar(selectedTab: MainTab, onTabSelected: (MainTab) -> Unit) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        HorizontalDivider(thickness = 1.dp, color = DisabledFill)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val color = if (selected) Color.Black else SecondaryTextGrey
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onTabSelected(tab) }
                        )
                        .padding(top = 8.dp, bottom = maxOf(25.dp, navBarBottom + 4.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp, 32.dp)
                            .background(if (selected) BrandAmber else Color.Transparent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(text = tab.label, style = NavLabel, color = color, maxLines = 1)
                }
            }
        }
    }
}
