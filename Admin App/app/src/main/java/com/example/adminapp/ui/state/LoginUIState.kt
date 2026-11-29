package com.example.adminapp.ui.state

data class LoginUIState(
    val username: String = "rvay@vaylabs.com",
    val password: String = "NEWrvay@123",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val isPasswordVisible: Boolean = false

)