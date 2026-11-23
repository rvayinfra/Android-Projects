package com.example.adminapp.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.adminapp.ui.theme.appThemeColor


/*@Composable
fun FloatingAddButton(
    containerColor: Color = appThemeColor,
    textColor: Color = Color.Black,
    text: String = "Restaurant",
    fontSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = containerColor,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(contentPadding)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.run { size(18.dp) } // Adjust size as needed
                )
                Spacer(modifier = Modifier.width(6.dp)) // Space between icon and text
            }
            Text(
                text = text,
                fontSize = fontSize,
                color = textColor
            )
        }
    }
}*/

/*@Composable
fun FloatingAddButton(
    containerColor: Color = appThemeColor,
    textColor: Color = Color.Black,
    text: String = "Restaurant",
    fontSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
    icon: ImageVector? = null,
    onClick: () -> Unit,
    isEnabled: Boolean = true
) {
    // Use a Box to absorb clicks when disabled
    Box(
        modifier = modifier
            .alpha(if (isEnabled) 1f else 0.5f) // visual feedback
            .clickable(enabled = isEnabled, indication = null, interactionSource = remember { MutableInteractionSource() }) { }
    ) {
        FloatingActionButton(
            onClick = {
                if (isEnabled) onClick()
            },
            containerColor = containerColor,
            modifier = Modifier,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(contentPadding)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    fontSize = fontSize,
                    color = textColor
                )
            }
        }
    }
}*/


@Composable
fun FloatingAddButton(
    containerColor: Color = appThemeColor,
    textColor: Color = Color.Black,
    text: String = "Restaurant",
    fontSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
    icon: ImageVector? = null,
    onClick: () -> Unit,
    isEnabled: Boolean = true
) {
    val elevation = if (isEnabled) {
        FloatingActionButtonDefaults.elevation()
    } else {
        FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        )
    }

    // Disable interaction when not enabled
    val interactionSource = remember { MutableInteractionSource() }

    FloatingActionButton(
        onClick = { if (isEnabled) onClick() },
        containerColor = containerColor,
        modifier = modifier,
        elevation = elevation,
        interactionSource = interactionSource
    ) {
        CompositionLocalProvider(LocalContentAlpha provides if (isEnabled) 1f else 0.5f) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(contentPadding)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    fontSize = fontSize,
                    color = textColor
                )
            }
        }
    }
}

@Preview
@Composable
fun PreviewFloatingAddButton(){
    FloatingAddButton(
        onClick = {},
        icon = Icons.Default.ArrowOutward
    )
}
/*
@Composable
fun FloatingAddButton(
    containerColor: Color = appThemeColor,
    textColor: Color = Color.Black,
    text: String = "+Restaurant",
    fontSize: TextUnit = 14.sp,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp),
    onClick: () -> Unit
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = containerColor,
        modifier = modifier
    ) {
        Text(
            text = text,
            fontSize = fontSize,
            color = textColor,
            modifier = Modifier.padding(contentPadding)
        )
    }
}

@Preview
@Composable
fun PreviewFloatingAddButton(){
    FloatingAddButton(
        onClick = {}
    )
}*/
