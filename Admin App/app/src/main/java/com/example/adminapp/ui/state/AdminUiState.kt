package com.example.adminapp.ui.state

import com.example.adminapp.model.data.Admin

data class AdminUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val admins: List<Admin> = emptyList()
)