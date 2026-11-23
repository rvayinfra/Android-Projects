package com.example.adminapp.ui.state

data class OnBoardingUIState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val successHandled: Boolean = false,
    val errorMessage: String? = null,
    val businessId: String? = null
)