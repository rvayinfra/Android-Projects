package com.example.adminapp.ui.state

import com.example.adminapp.utils.Validation

data class LoginUIState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggedIn: Boolean = false,
    val isPasswordVisible: Boolean = false
) {
    /** Submit is enabled only with a valid Email ID and a password. */
    val canSubmit: Boolean
        get() = password.isNotBlank() && Validation.isEmail(username)
}
