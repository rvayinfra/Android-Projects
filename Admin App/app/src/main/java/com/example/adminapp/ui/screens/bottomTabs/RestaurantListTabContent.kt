package com.example.adminapp.ui.screens.bottomTabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.adminapp.components.RestaurantItem
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.HomeUiState
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.utils.enums.RestaurantStatus
import com.example.adminapp.viewmodel.IHomeViewModel
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.adminapp.components.LabeledEditTextField

@Composable
fun RestaurantListTabContent(
    state: HomeUiState,
    imageMap: Map<String, Bitmap?>,
    viewModel: IHomeViewModel,
    navController: NavController
) {

    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()
        .background(Color.LightGray)) {

        LabeledEditTextField(
            value = state.searchQuery,
            onValueChange = { viewModel.onSearchQueryChanged(it) },
            label = "",
            placeholder = "Search Restaurants",
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                    }
                } else {
                    Icon(Icons.Default.Search, contentDescription = "Search icon")
                }
            },
            modifier = Modifier
                .padding(horizontal = 8.dp)
        )

        if (state.error != null && state.currentTabRestaurants.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Error: ${state.error}", color = Color.Red)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.LightGray)
            ) {
                items(state.currentTabRestaurants) { restaurant ->
                    val imageId = restaurant.imageId
                    val imageBitmap = imageMap[imageId]

                    LaunchedEffect(restaurant.id) {
                        if (imageBitmap == null) {
                            viewModel.downloadAndCacheBusinessImage(
                                restaurant.id ?: return@LaunchedEffect,
                                imageId, context
                            )
                        }
                    }

                    RestaurantItem(restaurant, imageBitmap) {
                        when (restaurant.status) {
                            RestaurantStatus.PENDING -> {
                                navController.navigate(
                                    Screen.Overview.createRoute(
                                        businessId = restaurant.id ?: "",
                                        source = OverviewSource.HOME_SCREEN
                                    )
                                )
                            }

                            RestaurantStatus.APPROVED -> {
                                navController.navigate(
                                    Screen.MenuHome.createRoute(
                                        restaurant.id ?: "",
                                        readonly = false
                                    )
                                )
                            }

                            RestaurantStatus.ONBOARDED -> {
                                navController.navigate(
                                    Screen.MenuHome.createRoute(
                                        restaurant.id ?: "",
                                        readonly = true
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}