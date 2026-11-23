package com.example.adminapp.components

import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.adminapp.model.data.BottomNavItem
import com.example.adminapp.ui.theme.appThemeColor

@Composable
fun BottomNavBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    BottomNavigation(backgroundColor = Color.White) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val iconTint = if (isSelected) appThemeColor else Color.Black
            val labelColor = if (isSelected) appThemeColor else Color.Black

            BottomNavigationItem(
                selected = isSelected,
                onClick = { onItemSelected(index) },
                icon = {
                    Icon(item.icon, contentDescription = item.label, tint = iconTint)
                },
                label = {
                    Text(item.label, color = labelColor)
                }
            )
        }
    }
}

fun skeletonBottomNavItem() : BottomNavItem{
   return BottomNavItem("Restaurants", Icons.Default.Home, "home")
}
@Preview
@Composable
fun PreviewBottomNavBar(){
    BottomNavBar(
        items = listOf(
            skeletonBottomNavItem(),
            skeletonBottomNavItem(),
            skeletonBottomNavItem()
        ),
        selectedIndex = 1,
        onItemSelected = {}
    )
}