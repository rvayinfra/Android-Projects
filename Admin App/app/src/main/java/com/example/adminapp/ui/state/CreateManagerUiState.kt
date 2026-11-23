package com.example.adminapp.ui.state

data class CreateManagerUiState(
    val userName: String = "",
    val password: String = "",
    val firstName: String = "",
    val lastName: String? = null,
    val mobileNumber: String = "",
    val gender: String = "",
    val dateOfBirth: String = "",
    val roles: List<String> = listOf("RESTAURANT_MANAGER"),
    val businessType: String = "",
    val region : String = "",
    val businessId : String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)
