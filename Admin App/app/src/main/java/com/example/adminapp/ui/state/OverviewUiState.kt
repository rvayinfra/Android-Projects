package com.example.adminapp.ui.state

import android.graphics.Bitmap
import com.example.adminapp.model.response.Business


data class OverviewUiState(
    val isLoading: Boolean = false,
    val business: Business? = null,
    val photo: Bitmap? = null,
    val errorMessage: String? = null,
    /** An approve or reject call is running. */
    val isSubmitting: Boolean = false,
    val isAcceptSuccess: Boolean = false,
    val isDeclineSuccess: Boolean = false,
    val responseMessage: String? = null
)
