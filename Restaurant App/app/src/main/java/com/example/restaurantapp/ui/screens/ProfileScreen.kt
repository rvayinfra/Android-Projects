package com.example.restaurantapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.restaurantapp.components.BusinessOverviewContent
import com.example.restaurantapp.components.HomeTopBar
import com.example.restaurantapp.ui.theme.VeryLightGrey
import com.example.restaurantapp.viewmodel.IProfileViewModel

@Composable
fun ProfileScreen(
    navController: NavController,
    businessId: String?,
    viewModel: IProfileViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(businessId) {
        viewModel.fetchBusinessDetails(businessId)
    }
    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Profile",
                showMenuIcon = true,
                showProfileIcon = true,
                showBackButton = true,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VeryLightGrey)
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.business != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        uiState.business?.let { business ->
                            BusinessOverviewContent(business = business)
                        }
                    }
                }

                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage ?: "Unknown error",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Red
                    )
                }

                else -> {
                    Text(
                        text = "No business data available",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}