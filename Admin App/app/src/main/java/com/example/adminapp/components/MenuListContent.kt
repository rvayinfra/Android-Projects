package com.example.adminapp.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.MenuUiState
import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.viewmodel.IMenuHomeViewModel



@Composable
fun MenuListContent(
    navController: NavController,
    viewModel: IMenuHomeViewModel,
    state: MenuUiState,
    businessId: String
) {
    if (state.menuItems.isEmpty()) {
        Text("Start Adding Items", color = Color.Gray)
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(state.menuItems) { menuItem ->

            val imageId = menuItem.images.lastOrNull()?.id
            val imageBitmap = state.imageMap[menuItem.id]

            // ⭐ FIX #3 — Best stability
            LaunchedEffect(imageId) {
                viewModel.downloadAndCacheMenuImage(menuItem.id, imageId, businessId)
            }

            MenuItemCard(
                menuItem = menuItem,
                imageBitmap = imageBitmap
            ) {
                navController.navigate(
                    Screen.MenuDetails.createRoute(
                        businessId,
                        MenuScreenMode.VIEW_EDIT,
                        menuItem.id
                    )
                )
            }
        }
    }
}
