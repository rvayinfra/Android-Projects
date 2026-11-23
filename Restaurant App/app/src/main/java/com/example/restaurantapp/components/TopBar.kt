package com.example.restaurantapp.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.example.restaurantapp.ui.theme.appThemeColor

/*@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    title: String = "",
    showBackButton: Boolean = true,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = appThemeColor,
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    titleColor: Color = Color.Black,
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = containerColor
        ),
        title = {
            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    color = titleColor,
                    style = titleStyle,
                )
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
    )
}*/


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(
    title: String = "",
    showMenuIcon: Boolean = false,
    showProfileIcon: Boolean = false,
    showBackButton: Boolean = false,
    onMenuClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = appThemeColor,
    titleStyle: TextStyle = MaterialTheme.typography.titleLarge,
    titleColor: Color = Color.Black,
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = containerColor
        ),
        title = {
            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    color = titleColor,
                    style = titleStyle
                )
            }
        },
        navigationIcon = {
            when {
                showMenuIcon && onMenuClick != null -> {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color.Black
                        )
                    }
                }
                showBackButton && onBackClick != null -> {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                }
            }
        },
        actions = {
            if (showProfileIcon && onProfileClick != null) {
                IconButton(onClick = onProfileClick) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.Black
                    )
                }
            }
        }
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
