package com.example.adminapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.adminapp.components.AdminItem
import com.example.adminapp.components.FloatingAddButton
import com.example.adminapp.components.HomeTopBar
import com.example.adminapp.navigation.Screen
import com.example.adminapp.viewmodel.IAdminViewModel
import androidx.compose.runtime.getValue

@Composable
fun AdminScreen(
    navController: NavController,
    viewModel: IAdminViewModel
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getAdminList()
    }

    Scaffold(
        topBar = {
            HomeTopBar(
                title = "Admins",
                showBackButton = true,
                onBackClick = { navController.popBackStack() }
            )
        },
        floatingActionButton = {

            FloatingAddButton(
                text = "+ Admin",
                onClick = {
                    navController.navigate(Screen.AdminCreate.route)
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(Color.LightGray)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                state.error != null -> {
                    Text(
                        text = "Error: ${state.error}",
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.admins.isEmpty() -> {
                    Text(
                        text = "No admins found.",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn {
                        items(state.admins) { admin ->
                            AdminItem(admin)
                        }
                    }
                }
            }
        }
    }
}