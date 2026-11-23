package com.example.adminapp.ui.state

import com.example.adminapp.model.response.Business


data class OverviewUiState(
    val isLoading: Boolean = false,
    val business: Business? = null,
    val errorMessage: String? = null,
    val isAcceptSuccess: Boolean = false,
    val isDeclineSuccess: Boolean = false,
    val responseMessage: String? = null,
    val isAcceptError: Boolean = false // <-- new
)
/*
data class OverviewUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val business: Business? = null,
    val isAcceptSuccess: Boolean = false,
    val isDeclineSuccess: Boolean = false
)*/
