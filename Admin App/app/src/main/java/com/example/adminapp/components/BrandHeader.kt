package com.example.adminapp.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.adminapp.R
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.FormSubtitle
import com.example.adminapp.ui.theme.ScreenHeading
import com.example.adminapp.ui.theme.SmallButtonLabel

/**
 * Amber band, 192 high from the top of the screen, with "Back" and the rVay logo.
 * With a [title], that row moves up and the title sits below it.
 */
@Composable
fun BrandHeader(onBack: () -> Unit, title: String? = null) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .background(BrandAmber)
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (title == null) 91.dp else 54.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(96.dp, 42.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(role = Role.Button, onClick = onBack),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(text = "Back", style = SmallButtonLabel, maxLines = 1, softWrap = false)
            }
            Image(
                painter = painterResource(R.drawable.ic_logo_rvay),
                contentDescription = "rVay",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(120.dp, 47.dp)
            )
        }
        if (title != null) {
            Text(
                text = title,
                style = ScreenHeading,
                modifier = Modifier.padding(top = 126.dp)
            )
        }
    }
}

/** Page heading and the line below it, with an optional button on the right. */
@Composable
fun PageHeading(
    heading: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Row(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = heading, style = ScreenHeading)
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, style = FormSubtitle)
        }
        if (action != null) {
            Box(modifier = Modifier.padding(start = 8.dp, top = 4.dp)) { action() }
        }
    }
}

/**
 * A form page: fixed [BrandHeader], then the heading and [content], which scroll.
 * [bottomBar] stays in place below them.
 */
@Composable
fun BrandFormScreen(
    heading: String,
    subtitle: String,
    onBack: () -> Unit,
    action: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .imePadding()
    ) {
        BrandHeader(onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    top = 20.dp,
                    end = 20.dp,
                    bottom = if (bottomBar != null) 20.dp else maxOf(32.dp, navBarBottom + 12.dp)
                )
        ) {
            PageHeading(heading = heading, subtitle = subtitle, action = action)
            Spacer(Modifier.height(16.dp))
            content()
        }
        bottomBar?.invoke()
    }
}
