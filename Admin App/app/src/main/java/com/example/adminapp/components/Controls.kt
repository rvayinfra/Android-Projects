package com.example.adminapp.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.ButtonLabel
import com.example.adminapp.ui.theme.DisabledFill
import com.example.adminapp.ui.theme.ErrorRed
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.ui.theme.TextLink
import com.example.adminapp.ui.theme.VegGreen

/**
 * Bar at the bottom of a screen: a line, an optional error, then the buttons.
 * Set [aboveMenu] when a bottom menu follows, which keeps clear of the system bar itself.
 */
@Composable
fun BottomActionBar(
    error: String? = null,
    aboveMenu: Boolean = false,
    buttons: @Composable ColumnScope.() -> Unit
) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        HorizontalDivider(thickness = 1.dp, color = DisabledFill)
        Column(
            modifier = Modifier.padding(
                start = 20.dp,
                top = 14.dp,
                end = 20.dp,
                bottom = if (aboveMenu) 14.dp else maxOf(29.dp, navBarBottom + 12.dp)
            )
        ) {
            if (error != null) {
                Text(
                    text = error,
                    style = ErrorText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )
            }
            buttons()
        }
    }
}

/** White pill with a black border: 40 high, or 52 beside a [BrandButton]. */
@Composable
fun OutlinedPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    large: Boolean = false,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .height(if (large) 52.dp else 40.dp)
            .clip(CircleShape)
            .border(1.dp, Color.Black, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(if (large) 24.dp else 20.dp)
            )
            Spacer(Modifier.width(if (large) 10.dp else 8.dp))
        }
        Text(
            text = text,
            style = if (large) ButtonLabel else TextLink,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** 48 x 28 switch. Only draws: make the row around it toggleable. */
@Composable
fun BrandSwitch(checked: Boolean) {
    val thumbOffset by animateDpAsState(if (checked) 23.dp else 3.dp, label = "switch")
    Box(
        modifier = Modifier
            .size(48.dp, 28.dp)
            .background(if (checked) BrandAmber else DisabledFill, CircleShape),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .background(Color.White, CircleShape)
        )
    }
}

/** Tick box. Only draws: make the row around it toggleable. */
@Composable
fun TickBox(checked: Boolean, size: Dp = 24.dp) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (checked) Modifier.background(BrandAmber, shape)
                else Modifier.border(1.dp, Color.Black, shape)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(size * 0.8f)
            )
        }
    }
}

/** Green (veg) or red (non-veg) dot in a square, 16. */
@Composable
fun VegMark(isVeg: Boolean, modifier: Modifier = Modifier) {
    val color = if (isVeg) VegGreen else ErrorRed
    Box(
        modifier = modifier
            .size(16.dp)
            .border(1.dp, color, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
    }
}
