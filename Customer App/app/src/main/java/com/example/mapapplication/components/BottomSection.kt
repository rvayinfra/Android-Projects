package com.example.mapapplication.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapapplication.R
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.ui.Theme.AppColors
import com.example.mapapplication.ui.activities.jetpackUI.skeleton.RestaurantShimmer
import com.example.mapapplication.viewmodel.HomeViewModel1
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * Bottom 40% of the landing screen, under the map.
 * States: active order → order details, loading → shimmer,
 * restaurants → list, otherwise → welcome card.
 */
@Composable
fun BottomSection(
    state: HomeViewModel1.HomeUiState,
    markerClickEvents: SharedFlow<String>,
    onRestaurantClick: (RecyclerData) -> Unit,
    modifier: Modifier = Modifier
) {

    val listState = rememberLazyListState()
    val latestState by rememberUpdatedState(state)
    var highlightedId by remember {
        mutableStateOf<String?>(null)
    }

    // Map marker tapped → highlight that card and scroll to it if it's off screen
    LaunchedEffect(Unit) {

        markerClickEvents.collect { id ->

            highlightedId = id

            val index =
                latestState.restaurants.indexOfFirst {
                    it.id == id
                }

            if (index != -1) {

                val isVisible = listState.layoutInfo.visibleItemsInfo
                    .any { it.index == index }

                if (!isVisible) {
                    listState.animateScrollToItem(index)
                }

                delay(3000)

                highlightedId = null
            }
        }
    }

    Surface(
        modifier = modifier,
        shape = SheetShape,
        color = AppColors.Background,
        shadowElevation = 12.dp
    ) {

        // Edge-to-edge: keep content above the system navigation bar (gesture pill or
        // 3-button bar); the white sheet itself still extends behind it.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {

            when {
                // 1. Active order → distance/ETA, status + OTP, summary
                state.isOrderActive -> OrderDetailsSection(state)

                // 2. Loading restaurants
                state.isRestaurantLoading -> {
                    Column {
                        SheetTitle("Finding restaurants on your route…")
                        RestaurantShimmer()
                    }
                }

                // 3. Restaurants available → list
                state.restaurants.isNotEmpty() -> {
                    Column {
                        SheetTitle("Tap on the restaurant of your choice")
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 16.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.restaurants, key = { it.id ?: "${it.name}_${it.locationPoint}" }) { item ->
                                RestaurantItem(
                                    item = item,
                                    isHighlighted = highlightedId == item.id,
                                    onClick = onRestaurantClick
                                )
                            }
                        }
                    }
                }

                // 4. No destination / no restaurants yet → welcome
                else -> WelcomeContent()
            }
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(
        text = text,
        color = AppColors.TextPrimary,
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
    )
}

@Composable
private fun WelcomeContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // small screens: 40% may be short
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        Text(
            text = "Welcome to rVay!",
            color = AppColors.TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Enter your destination to discover the best restaurants along your route.",
            color = AppColors.TextSecondary,
            fontSize = 16.sp,
            lineHeight = 22.sp
        )

        Spacer(Modifier.height(28.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FeatureBadge(R.drawable.ic_feature_no_uturn, "No U-Turns")
            FeatureBadge(R.drawable.ic_feature_no_sudden_stop, "No Sudden\nStops")
            FeatureBadge(R.drawable.ic_feature_easy_access, "Easy\nAccess")
        }
    }
}

@Composable
private fun FeatureBadge(@DrawableRes iconRes: Int, label: String) {
    Column(
        modifier = Modifier.width(96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(AppColors.Brand, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = AppColors.OnBrand,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = label,
            color = AppColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}
