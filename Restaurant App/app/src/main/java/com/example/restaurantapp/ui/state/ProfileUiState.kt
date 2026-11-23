package com.example.restaurantapp.ui.state

import com.example.restaurantapp.model.response.Business

data class ProfileUiState(
    val isLoading: Boolean = false,
    val business: Business? = null,
    val errorMessage: String? = null
)
