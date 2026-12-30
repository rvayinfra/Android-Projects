package com.example.adminapp.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.adminapp.R
import com.example.adminapp.model.data.BottomNavItem
import com.example.adminapp.ui.theme.BrandAmber
import com.example.adminapp.ui.theme.DisabledFill
import com.example.adminapp.ui.theme.FieldText
import com.example.adminapp.ui.theme.NavLabel
import com.example.adminapp.ui.theme.SecondaryTextGrey
import com.example.adminapp.ui.theme.SelectedOptionText
import com.example.adminapp.ui.theme.TabLabel
import com.example.adminapp.utils.enums.HomeTab

val HomeTab.icon: ImageVector
    get() = when (this) {
        HomeTab.PENDING -> Icons.Rounded.Schedule
        HomeTab.APPROVED -> Icons.Rounded.Check
        HomeTab.REVIEW -> Icons.Outlined.Task
        HomeTab.ONBOARDED -> Icons.Outlined.Storefront
    }

/** Amber band, 192 high from the top of the screen: logo, state selector and the tabs. */
@Composable
fun HomeHeader(
    regions: List<String>,
    selectedRegion: String,
    onRegionSelected: (String) -> Unit,
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit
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
        StateSelector(
            regions = regions,
            selectedRegion = selectedRegion,
            onRegionSelected = onRegionSelected,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 55.dp, end = 12.dp)
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(78.dp)
                .padding(horizontal = 12.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HomeTab.entries.forEach { tab ->
                TabItem(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun TabItem(
    tab: HomeTab,
    selected: Boolean,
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
                // "Onboarded" may use the gap beside its tab on narrow phones.
                modifier = Modifier.wrapContentWidth(unbounded = true)
            )
        }
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.Black, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
            )
        }
    }
}

@Composable
private fun StateSelector(
    regions: List<String>,
    selectedRegion: String,
    onRegionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(42.dp)
                .widthIn(max = 200.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(role = Role.DropdownList) { expanded = true }
                .padding(start = 18.dp, end = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedRegion.ifBlank { "Select State" },
                style = TabLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Spacer(Modifier.width(9.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(20.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.heightIn(max = 320.dp)
        ) {
            regions.forEach { region ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = region,
                            style = if (region == selectedRegion) SelectedOptionText else FieldText
                        )
                    },
                    onClick = {
                        expanded = false
                        onRegionSelected(region)
                    }
                )
            }
        }
    }
}

/** Bottom menu, 88 high; taller when the phone has navigation buttons. */
@Composable
fun HomeBottomBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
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
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val color = if (selected) Color.Black else SecondaryTextGrey
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onItemSelected(index) }
                        )
                        .padding(top = 8.dp, bottom = maxOf(25.dp, navBarBottom + 4.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp, 32.dp)
                            .background(
                                if (selected) BrandAmber else Color.Transparent,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(text = item.label, style = NavLabel, color = color, maxLines = 1)
                }
            }
        }
    }
}

/** Floating "+ Restaurant" button: 160 x 52, ending 12 from the screen edge. */
@Composable
fun AddPill(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            // Scaffold leaves 16 at the side; the design has 12.
            .offset(x = 4.dp)
            .shadow(6.dp, CircleShape)
            .background(BrandAmber)
            .clickable(role = Role.Button, onClick = onClick)
            .height(52.dp)
            .widthIn(min = 160.dp)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = "Add",
            tint = Color.Black,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(7.dp))
        Text(text = text, style = SelectedOptionText, maxLines = 1)
    }
}
