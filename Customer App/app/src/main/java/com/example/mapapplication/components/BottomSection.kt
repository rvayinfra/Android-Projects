package com.example.mapapplication.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mapapplication.model.childitems.RecyclerData
import com.example.mapapplication.ui.activities.jetpackUI.skeleton.RestaurantShimmer
import com.example.mapapplication.viewmodel.HomeViewModel1
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow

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


    LaunchedEffect(Unit) {

        markerClickEvents.collect { id ->

            highlightedId = id

            val index =
                latestState.restaurants.indexOfFirst {
                    it.id == id
                }

            if (index != -1) {

                val visibleItems = listState.layoutInfo.visibleItemsInfo

                val isVisible =
                    visibleItems.any { it.index == index }

                if (!isVisible) {
                    listState.animateScrollToItem(index)
                }

                delay(3000)

                highlightedId = null
            }
        }
    }

    /*LaunchedEffect(state.highlightedRestaurantId) {

        val id = state.highlightedRestaurantId ?: return@LaunchedEffect

        highlightedId = id

        val index =
            state.restaurants.indexOfFirst {
                it.id == id
            }

        if (index != -1) {

            *//*This always scrolls, even when the item is already visible.*//*
           // listState.animateScrollToItem(index)

            *//*Scroll only if it is not visible*//*
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            val isVisible = visibleItems.any { it.index == index }
            if (!isVisible) {
                listState.animateScrollToItem(index)
            }

            delay(2500)

            highlightedId = null
        }
    }*/

    Box(
        modifier = modifier
            .background(Color.White)
            .padding(5.dp)
    ) {

        when {
            // 1. Active order → show order details
            state.isOrderActive -> {
                OrderDetailsSection(state)
            }


            // 2. Loading restaurants
            state.isRestaurantLoading -> {
                RestaurantShimmer()
            }

            // 2. Restaurants available → show list
            state.restaurants.isNotEmpty() -> {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(state.restaurants) { item ->
                        RestaurantItem(
                            item = item,
                            isHighlighted = highlightedId == item.id,
                            onClick = onRestaurantClick
                        )
                    }
                }
            }

            // 3. Everything else → placeholder
            else -> {
                LazyVerticalGrid(columns = GridCells.Fixed(2)) {

                    items(state.placeholderItems) { item ->

                        Card(
                            modifier = Modifier
                                .padding(4.dp)
                                .fillMaxWidth()
                                .height(120.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Image(
                                painter = painterResource(id = item.image),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            }
        }

    }
}


