package com.example.adminapp.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.adminapp.ui.theme.appThemeColor

@Composable
fun RestaurantTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    tabs: List<String>,
    icons: List<ImageVector>
) {
    TabRow(selectedTabIndex = selectedTab, containerColor = appThemeColor) {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            val contentColor = if (isSelected) Color.Black else Color.White

            Tab(
                selected = isSelected,
                onClick = { onTabSelected(index) },
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = icons[index],
                        contentDescription = title,
                        tint = contentColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = title, color = contentColor)
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewRestaurantTabs(){
    RestaurantTabs(
        tabs = listOf("APPROVED", "PENDING", "ONBOARDED"),
        icons = listOf(Icons.Default.Check, Icons.Default.Pending, Icons.Default.Home),
        selectedTab = 1,
        onTabSelected = {},
    )
}