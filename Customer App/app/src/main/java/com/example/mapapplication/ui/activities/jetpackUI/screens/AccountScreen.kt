package com.example.mapapplication.ui.activities.jetpackUI.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.mapapplication.BuildConfig
import com.example.mapapplication.R
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.Theme.AppTextStyles

/**
 * Sizes from the Account spec v12, in dp on the 412 x 915 reference screen.
 * Vertical positions are measured from the top of the screen (status bar included).
 */
private object AccountSpec {
    val HeaderHeight = 192.dp
    val HeaderCornerRadius = 40.dp

    val ScreenPadding = 20.dp

    val BackPillTop = 98.dp
    val BackPillWidth = 96.dp
    val BackPillHeight = 42.dp
    val BackChevronSize = 18.dp

    val LogoTop = 96.dp
    val LogoEnd = 24.dp
    val LogoWidth = 120.dp
    /** ic_logo_rvay is 1012 x 390. */
    val LogoHeight = 46.dp

    /** Title top (222) minus header height (192). */
    val TitleTop = 30.dp
    /** Rows start at 270; the title ends at 222 + 34 line height = 256. */
    val TitleToRows = 14.dp

    val RowHeight = 73.dp
    val TileSize = 44.dp
    val TileRadius = 14.dp
    val TileIconSize = 24.dp
    val TileToText = 14.dp
    val ChevronSize = 20.dp
    val DividerThickness = 1.5.dp
    val DashOn = 4.dp
    val DashOff = 3.dp

    val LogOutHeight = 52.dp
    val LogOutRadius = 14.dp
    val LogOutIconSize = 24.dp
    /** Log Out ends at 857, version starts at 866. */
    val LogOutToVersion = 9.dp
    /** Space between the version line and the gesture bar. */
    val VersionBottom = 8.dp
}

private data class AccountMenuItem(
    val icon: ImageVector,
    val name: String,
    val subtitle: String,
    val onClick: () -> Unit
)

/**
 * Account screen opened from the map's profile button: My Details, My Orders,
 * Restaurants Visited, Help & Support, Rate Us, About rVay, and Log Out.
 */
@Composable
fun AccountScreen(
    onBack: () -> Unit,
    onMyDetails: () -> Unit = {},
    onMyOrders: () -> Unit,
    onRestaurantsVisited: () -> Unit = {},
    onHelpSupport: () -> Unit = {},
    onRateUs: () -> Unit = {},
    onAbout: () -> Unit = {},
    onLogOut: () -> Unit
) {
    var showLogOutDialog by rememberSaveable { mutableStateOf(false) }

    val items = listOf(
        AccountMenuItem(Icons.Outlined.Person, "My Details", "Name, Mobile, Email", onMyDetails),
        AccountMenuItem(Icons.AutoMirrored.Outlined.ReceiptLong, "My Orders", "Active and Past Orders", onMyOrders),
        AccountMenuItem(Icons.Outlined.Restaurant, "Restaurants Visited", "Places You Have Ordered From", onRestaurantsVisited),
        AccountMenuItem(Icons.AutoMirrored.Outlined.HelpOutline, "Help & Support", "Orders, OTP, Payments", onHelpSupport),
        AccountMenuItem(Icons.Outlined.StarOutline, "Rate Us", "Tell Us How We Are Doing", onRateUs),
        AccountMenuItem(Icons.Outlined.Info, "About rVay", "Terms, Privacy, Version", onAbout),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.White)
    ) {
        AccountHeader(onBack = onBack)

        // Title and menu rows scroll on screens shorter than the reference
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AccountSpec.ScreenPadding)
        ) {
            Text(
                text = "Account",
                style = AppTextStyles.AccountTitle,
                modifier = Modifier.padding(top = AccountSpec.TitleTop)
            )
            Spacer(Modifier.height(AccountSpec.TitleToRows))

            items.forEachIndexed { index, item ->
                AccountMenuRow(item = item, showDivider = index != items.lastIndex)
            }
        }

        LogOutButton(
            onClick = { showLogOutDialog = true },
            modifier = Modifier.padding(horizontal = AccountSpec.ScreenPadding)
        )

        Text(
            text = "rVay version ${BuildConfig.VERSION_NAME}",
            style = AppTextStyles.AccountVersion,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(top = AccountSpec.LogOutToVersion, bottom = AccountSpec.VersionBottom)
        )
    }

    if (showLogOutDialog) {
        LogOutDialog(
            onConfirm = {
                showLogOutDialog = false
                onLogOut()
            },
            onDismiss = { showLogOutDialog = false }
        )
    }
}

/** Amber band with rounded bottom corners, the "Home" pill and the white logo. */
@Composable
private fun AccountHeader(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(AccountSpec.HeaderHeight)
            .background(
                color = AppColors.Brand,
                shape = RoundedCornerShape(
                    bottomStart = AccountSpec.HeaderCornerRadius,
                    bottomEnd = AccountSpec.HeaderCornerRadius
                )
            )
    ) {
        Surface(
            onClick = onBack,
            shape = RoundedCornerShape(AccountSpec.BackPillHeight / 2),
            color = AppColors.White,
            modifier = Modifier
                .padding(start = AccountSpec.ScreenPadding, top = AccountSpec.BackPillTop)
                .size(AccountSpec.BackPillWidth, AccountSpec.BackPillHeight)
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = AppColors.Black,
                    modifier = Modifier.size(AccountSpec.BackChevronSize)
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "Home", style = AppTextStyles.AccountBackLabel)
            }
        }

        Image(
            painter = painterResource(R.drawable.ic_logo_rvay),
            contentDescription = "rVay",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = AccountSpec.LogoTop, end = AccountSpec.LogoEnd)
                .size(AccountSpec.LogoWidth, AccountSpec.LogoHeight)
        )
    }
}

/** One 73 dp menu row: amber icon tile, name and subtitle, chevron, dashed divider below. */
@Composable
private fun AccountMenuRow(item: AccountMenuItem, showDivider: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(AccountSpec.RowHeight)
            .clickable(onClick = item.onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(AccountSpec.TileSize)
                    .background(AppColors.Brand, RoundedCornerShape(AccountSpec.TileRadius)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = AppColors.Black,
                    modifier = Modifier.size(AccountSpec.TileIconSize)
                )
            }

            Spacer(Modifier.width(AccountSpec.TileToText))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = AppTextStyles.AccountRowName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = AppTextStyles.AccountRowSubtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = AppColors.Black,
                modifier = Modifier.size(AccountSpec.ChevronSize)
            )
        }

        if (showDivider) {
            DashedDivider(modifier = Modifier.align(Alignment.BottomCenter))
        }
    }
}

/** 1.5 dp dashed #D9D9D9 line across the row. */
@Composable
private fun DashedDivider(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(AccountSpec.DividerThickness)
    ) {
        val y = size.height / 2
        drawLine(
            color = AppColors.DashedDivider,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(AccountSpec.DashOn.toPx(), AccountSpec.DashOff.toPx())
            )
        )
    }
}

@Composable
private fun LogOutButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(AccountSpec.LogOutRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = AppColors.Brand,
            contentColor = AppColors.Black
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(AccountSpec.LogOutHeight)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.Logout,
            contentDescription = null,
            modifier = Modifier.size(AccountSpec.LogOutIconSize)
        )
        Spacer(Modifier.width(10.dp))
        Text(text = "Log Out", style = AppTextStyles.ButtonLabel)
    }
}

@Composable
private fun LogOutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.White,
        title = { Text(text = "Log Out", style = AppTextStyles.AccountRowName) },
        text = {
            Text(
                text = "Are you sure you want to log out?",
                style = AppTextStyles.AccountRowSubtitle.copy(color = AppColors.SecondaryGrey)
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Log Out", style = AppTextStyles.AccountBackLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = AppTextStyles.AccountBackLabel.copy(color = AppColors.PlaceholderGrey)
                )
            }
        }
    )
}
