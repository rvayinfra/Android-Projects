package com.example.adminapp.ui.state

import com.example.adminapp.model.data.Manager

data class ManagerUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val managers: List<Manager> = emptyList(),
    /** Id of the manager whose delete call is in flight, if any. */
    val deletingManagerId: String? = null
)
