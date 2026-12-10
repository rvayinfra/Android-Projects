package com.example.adminapp.ui.screens.bottomTabs

import android.widget.Toast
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.adminapp.components.ConfirmDeleteDialog
import com.example.adminapp.components.ManagerItem
import com.example.adminapp.model.data.Manager
import com.example.adminapp.viewmodel.IManagerViewModel

@Composable
fun ManagerTabContent(
    navController: NavController,
    viewModel: IManagerViewModel,
    businessId: String
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var managerToDelete by remember { mutableStateOf<Manager?>(null) }

    val currentBackStackEntry = navController.currentBackStackEntryAsState().value
    val savedStateHandle = currentBackStackEntry?.savedStateHandle

    // This will trigger every time we come back from CreateAdminScreen if a new admin was added
    val shouldRefresh = savedStateHandle?.get<Boolean>("manager_created") == true

    LaunchedEffect(Unit) {
        viewModel.getManagerList(businessId)
    }

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            viewModel.getManagerList(businessId)
            savedStateHandle.set("manager_created", false) // reset the flag
        }
    }

    managerToDelete?.let { manager ->
        ConfirmDeleteDialog(
            title = "Delete manager?",
            message = "${manager.name.ifBlank { manager.email ?: "This manager" }} will be removed " +
                "and will no longer be able to sign in. This can't be undone.",
            onDismiss = { managerToDelete = null },
            onConfirm = {
                managerToDelete = null
                viewModel.deleteManager(
                    managerId = manager.id,
                    onSuccess = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                )
            }
        )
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

            state.managers.isEmpty() -> {
                Text(
                    text = "No Managers found.",
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            else -> {
                LazyColumn {
                    items(state.managers, key = { it.id }) { manager ->
                        ManagerItem(
                            manager = manager,
                            isDeleting = state.deletingManagerId == manager.id,
                            deleteEnabled = state.deletingManagerId == null,
                            onDeleteClick = { managerToDelete = manager }
                        )
                    }
                }
            }
        }
    }
}
