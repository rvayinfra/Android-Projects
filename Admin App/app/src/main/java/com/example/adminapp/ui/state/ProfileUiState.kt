package com.example.adminapp.ui.state

import com.example.adminapp.model.response.Business

data class ProfileUiState(
    val isLoading: Boolean = false,
    val business: Business? = null,
    val errorMessage: String? = null
)
