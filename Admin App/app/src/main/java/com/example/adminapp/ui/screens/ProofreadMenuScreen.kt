package com.example.adminapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.adminapp.components.BottomActionBar
import com.example.adminapp.components.BrandButton
import com.example.adminapp.components.BrandHeader
import com.example.adminapp.components.EmptyMessageBlock
import com.example.adminapp.components.MenuItemList
import com.example.adminapp.components.MenuItemMark
import com.example.adminapp.components.PageHeading
import com.example.adminapp.navigation.Screen
import com.example.adminapp.utils.enums.MenuScreenMode
import com.example.adminapp.viewmodel.IMenuHomeViewModel

/** The menu of a restaurant in review. It can be approved once every item is proofread. */
@Composable
fun ProofreadMenuScreen(
    navController: NavController,
    viewModel: IMenuHomeViewModel,
    businessId: String,
    restaurantName: String
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val reviews by viewModel.reviews.collectAsState()

    val proofread = reviews[businessId].orEmpty()
    val total = state.menuItems.size
    val done = state.menuItems.count { it.id in proofread }

    // Also runs when coming back from an item, to show its corrections.
    LaunchedEffect(businessId) {
        viewModel.fetchMenuList(businessId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        BrandHeader(onBack = { navController.popBackStack() })

        Box(modifier = Modifier.weight(1f)) {
            if (state.menuItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PageHeading(heading = "Proofread Menu", subtitle = restaurantName)
                    MenuLoadState(state) {
                        EmptyMessageBlock(
                            icon = Icons.Rounded.Restaurant,
                            heading = "No Menu Items",
                            message = "This restaurant has no menu items to proofread.",
                            modifier = Modifier.padding(top = 136.dp)
                        )
                    }
                }
            } else {
                MenuItemList(
                    heading = "Proofread Menu",
                    subtitle = "$done of $total items proofread.",
                    state = state,
                    onLoadImage = {
                        viewModel.downloadAndCacheMenuImage(
                            it.id, it.images.lastOrNull()?.id, businessId
                        )
                    },
                    markFor = {
                        if (it.id in proofread) MenuItemMark.PROOFREAD else MenuItemMark.TO_PROOFREAD
                    },
                    onItemClick = {
                        navController.navigate(
                            Screen.MenuDetails.createRoute(
                                businessId, MenuScreenMode.PROOFREAD, it.id
                            )
                        )
                    }
                )
            }
        }

        BottomActionBar(error = state.approveError) {
            BrandButton(
                text = "Approve",
                onClick = {
                    viewModel.approve(businessId) { message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    }
                },
                enabled = total > 0 && done == total,
                loading = state.isApproving,
                showArrow = false
            )
        }
    }
}
