package com.example.adminapp.ui.screens.bottomTabs

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.adminapp.components.CardStatusText
import com.example.adminapp.components.ConfirmDeleteDialog
import com.example.adminapp.components.EmptyMessageBlock
import com.example.adminapp.components.RatingAndOpenStatus
import com.example.adminapp.components.RestaurantCard
import com.example.adminapp.components.icon
import com.example.adminapp.model.data.Restaurant
import com.example.adminapp.navigation.Screen
import com.example.adminapp.ui.state.HomeUiState
import com.example.adminapp.ui.theme.ErrorText
import com.example.adminapp.ui.theme.FieldText
import com.example.adminapp.ui.theme.PlaceholderGrey
import com.example.adminapp.utils.enums.HomeTab
import com.example.adminapp.utils.enums.OverviewSource
import com.example.adminapp.viewmodel.IHomeViewModel

@Composable
fun RestaurantListTabContent(
    state: HomeUiState,
    imageMap: Map<String, Bitmap?>,
    viewModel: IHomeViewModel,
    navController: NavController
) {

    val context = LocalContext.current
    var restaurantToDelete by remember { mutableStateOf<Restaurant?>(null) }

    restaurantToDelete?.let { restaurant ->
        ConfirmDeleteDialog(
            title = "Delete restaurant?",
            message = "\"${restaurant.name}\" and all of its users will be permanently deleted. " +
                "This can't be undone.",
            onDismiss = { restaurantToDelete = null },
            onConfirm = {
                restaurantToDelete = null
                restaurant.id?.let { id ->
                    viewModel.deleteRestaurant(
                        businessId = id,
                        onSuccess = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                        onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                    )
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SearchField(
            value = state.searchQuery,
            onValueChange = viewModel::onSearchQueryChanged,
            modifier = Modifier.padding(start = 12.dp, top = 16.dp, end = 12.dp)
        )

        if (state.currentTabRestaurants.isEmpty()) {
            EmptyContent(state)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // The bottom space lets the last card scroll clear of "+ Restaurant".
                contentPadding = PaddingValues(start = 12.dp, top = 16.dp, end = 12.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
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

                    val isDeleting = restaurant.id != null && state.deletingRestaurantId == restaurant.id
                    val deleteEnabled = state.deletingRestaurantId == null
                    val onDeleteClick: (() -> Unit)? =
                        restaurant.id?.let { { restaurantToDelete = restaurant } }

                    val id = restaurant.id.orEmpty()
                    val tab = state.selectedTab

                    if (tab == HomeTab.APPROVED || tab == HomeTab.REVIEW) {
                        LaunchedEffect(id) { viewModel.loadMenuItemIds(id) }
                    }

                    RestaurantCard(
                        restaurant = restaurant,
                        imageBitmap = imageBitmap,
                        isDeleting = isDeleting,
                        deleteEnabled = deleteEnabled,
                        onDeleteClick = onDeleteClick,
                        onClick = {
                            navController.navigate(
                                when (tab) {
                                    HomeTab.PENDING ->
                                        Screen.Overview.createRoute(id, OverviewSource.HOME_SCREEN)
                                    HomeTab.APPROVED -> Screen.MenuHome.createRoute(id, onboarded = false)
                                    HomeTab.REVIEW -> Screen.ProofreadMenu.createRoute(id)
                                    HomeTab.ONBOARDED -> Screen.MenuHome.createRoute(id, onboarded = true)
                                }
                            )
                        }
                    ) {
                        when (tab) {
                            HomeTab.PENDING -> CardStatusText("Waiting for Approval")
                            HomeTab.APPROVED -> MenuCount(state.menuItemIds[id])
                            HomeTab.REVIEW -> ReviewProgress(
                                itemIds = state.menuItemIds[id],
                                proofread = state.reviews[id].orEmpty()
                            )
                            HomeTab.ONBOARDED -> RatingAndOpenStatus(restaurant)
                        }
                    }
                }
            }
        }
    }
}

/** Shown when the open tab has nothing to list. Scrolls so that pulling down still refreshes. */
@Composable
private fun EmptyContent(state: HomeUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, top = 120.dp, end = 20.dp, bottom = 84.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            state.isLoading -> Unit

            state.error != null -> Text(
                text = state.error,
                style = ErrorText,
                textAlign = TextAlign.Center
            )

            state.isSearching -> EmptyMessageBlock(
                icon = Icons.Rounded.Search,
                heading = "No Matches Found",
                message = "Try another name or place."
            )

            state.selectedTab == HomeTab.REVIEW -> EmptyMessageBlock(
                icon = state.selectedTab.icon,
                heading = "No Restaurants in Review",
                message = "There are no menus to proofread in ${state.selectedRegion} right now."
            )

            else -> EmptyMessageBlock(
                icon = state.selectedTab.icon,
                heading = "No ${state.selectedTab.title} Restaurants",
                message = "There are no ${state.selectedTab.title.lowercase()} restaurants " +
                    "in ${state.selectedRegion} " +
                    if (state.selectedTab == HomeTab.PENDING) "right now." else "yet."
            )
        }
    }
}

/** [itemIds] is null until the menu is loaded. */
@Composable
private fun MenuCount(itemIds: List<String>?) {
    CardStatusText(
        when (itemIds?.size) {
            null -> ""
            0 -> "Menu Not Added"
            1 -> "1 Item Added"
            else -> "${itemIds.size} Items Added"
        }
    )
}

@Composable
private fun ReviewProgress(itemIds: List<String>?, proofread: Set<String>) {
    val done = itemIds.orEmpty().count { it in proofread }
    when {
        itemIds == null -> CardStatusText("")
        done == 0 -> CardStatusText("Not Started", muted = true)
        else -> CardStatusText("$done of ${itemIds.size} Items Proofread")
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = FieldText,
        cursorBrush = SolidColor(Color.Black),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(1.dp, Color.Black, RoundedCornerShape(28.dp))
                    .padding(start = 24.dp, end = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = "Search Restaurants",
                            style = FieldText,
                            color = PlaceholderGrey,
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
                if (value.isEmpty()) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    )
}
