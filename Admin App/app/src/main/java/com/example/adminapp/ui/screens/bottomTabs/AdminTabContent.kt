package com.example.adminapp.ui.screens.bottomTabs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.adminapp.components.AdminItem
import com.example.adminapp.viewmodel.IAdminViewModel
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun AdminTabContent(
    navController: NavController,
    viewModel: IAdminViewModel
) {
    val state by viewModel.uiState.collectAsState()

    val currentBackStackEntry = navController.currentBackStackEntryAsState().value
    val savedStateHandle = currentBackStackEntry?.savedStateHandle

    // This will trigger every time we come back from CreateAdminScreen if a new admin was added
    val shouldRefresh = savedStateHandle?.get<Boolean>("admin_created") == true

    LaunchedEffect(Unit) {
        viewModel.getAdminList()
    }

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            viewModel.getAdminList()
            savedStateHandle.set("admin_created", false) // reset the flag
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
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