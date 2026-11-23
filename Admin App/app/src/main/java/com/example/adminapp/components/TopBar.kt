package com.example.adminapp.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.appThemeColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    title: String = "",
    showBackButton: Boolean = true,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = appThemeColor,
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    titleColor: Color = Color.Black,
    dropdownContent: (@Composable () -> Unit)? = null // Optional content slot
) {
    TopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = containerColor),
        title = {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (title.isNotEmpty()) {
                    Text(
                        text = title,
                        color = titleColor,
                        style = titleStyle,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                dropdownContent?.let {
                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                        it()
                    }
                }
            }
        },
        navigationIcon = {
            if (showBackButton && onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }
            }
        },
        actions = {}
    )
}

@Preview
@Composable
fun PreviewHomeTopBar(){
    HomeTopBar(
        title = "Select",
        showBackButton = true,
        onBackClick = {},
    )
}

