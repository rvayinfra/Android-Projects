package com.example.restaurantapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.restaurantapp.model.data.BottomNavItem
import com.example.restaurantapp.ui.theme.appThemeColor

/*@Composable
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
}*/


/*@Composable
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
                    // Show only if icon is provided
                    item.icon?.let {
                        Icon(it, contentDescription = item.label, tint = iconTint)
                    }
                },
                label = {
                    Text(item.label, color = labelColor)
                }
            )
        }
    }
}*/

/*@Composable
fun BottomNavBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    val lightYellow = Color(0xFFFFF176) // unselected background
    val darkYellow = Color(0xFFFFD600)  // selected background
    val borderYellow = Color(0xFFFFEB3B) // border color

    BottomNavigation(
        backgroundColor = Color.White,
        contentColor = Color.Black,
        elevation = 8.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)) // ✅ Rounded top bar
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex

            BottomNavigationItem(
                selected = isSelected,
                onClick = { onItemSelected(index) },
                icon = { *//* optional icon *//* },
                label = {
                    // ✅ Fixed-size yellow box with full rounded corners
                    Box(
                        modifier = Modifier
                            .width(90.dp) // fixed width
                            .height(40.dp) // fixed height
                            .border(
                                width = 1.dp,
                                color = borderYellow,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .background(
                                color = if (isSelected) darkYellow else lightYellow,
                                shape = RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.label,
                            color = Color.Black,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                },
                alwaysShowLabel = true
            )
        }
    }
}*/


@Composable
fun BottomNavBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    val lightYellow = Color(0xFFFFF176)
    val darkYellow = Color(0xFFFFD600)
    val borderYellow = Color(0xFFFFEB3B)

    // Build your own row instead of BottomNavigationItem slots
    BottomNavigation(
        backgroundColor = Color.White,
        contentColor = Color.Black,
        elevation = 8.dp,
        modifier = Modifier
            .height(70.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 8.dp, start = 8.dp, top = 8.dp),

            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            items.forEachIndexed { index, item ->

                val isSelected = index == selectedIndex

                Box(
                    modifier = Modifier
                        .weight(1f) // ✅ responsive width
                        .height(50.dp)
                        .border(
                            width = 1.dp,
                            color = borderYellow,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(
                            color = if (isSelected) darkYellow else lightYellow,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            onItemSelected(index)
                        },

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = item.label,
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected)
                            FontWeight.Bold
                        else
                            FontWeight.Normal,

                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
   /* BottomNavigation(
        backgroundColor = Color.White,
        contentColor = Color.Black,
        elevation = 8.dp,
        modifier = Modifier
            .height(75.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp), // pushes boxes closer to bottom edge
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex

                Box(
                    modifier = Modifier
                        .width(90.dp)
                        .height(50.dp)
                        .border(
                            width = 1.dp,
                            color = borderYellow,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(
                            color = if (isSelected) darkYellow else lightYellow,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onItemSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.label,
                        color = Color.Black,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }*/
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