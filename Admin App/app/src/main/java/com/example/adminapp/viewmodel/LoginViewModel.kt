package com.example.adminapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.request.LogInRequest
import com.example.adminapp.model.request.Request
import com.example.adminapp.model.response.LogInResponse
import com.example.adminapp.repository.AuthRepository
import com.example.adminapp.ui.state.LoginUIState
import com.example.adminapp.utils.Constants
import com.example.adminapp.utils.SharedPrefManager
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class LoginViewModel @Inject constructor(
    private val apiRepository: AuthRepository
) : ViewModel(), ILoginViewModel {

    override val loginUiState = MutableStateFlow(LoginUIState())

    override fun updateLoginState(update: (LoginUIState) -> LoginUIState) {
        loginUiState.update(update)
    }

    override fun onUsernameChange(username: String) {
        updateLoginState { it.copy(username = username) }
    }

    override fun onPasswordChange(password: String) {
        updateLoginState { it.copy(password = password) }
    }

    override fun togglePasswordVisibility() {
        updateLoginState { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    override fun login() {
        val state = loginUiState.value

        if (state.username.isBlank() || state.password.isBlank()) {
            updateLoginState { it.copy(errorMessage = "Username and password cannot be empty") }
            return
        }

        viewModelScope.launch {
            updateLoginState { it.copy(isLoading = true, errorMessage = null) }

            try {
                val loginRequest = LogInRequest().apply {
                    loginRequest = Request(state.username, state.password)
                }

                val response = apiRepository.login(loginRequest)

                if (response.isSuccessful) {
                    val loginResponse = response.body()?.loginResponse
                    if (!loginResponse?.token.isNullOrEmpty()) {
                        SharedPrefManager.setStringPreference(Constants.ACCESS_TOKEN, loginResponse!!.token)
                        updateLoginState { it.copy(isLoading = false, isLoggedIn = true) }
                    } else {
                        updateLoginState {
                            it.copy(
                                isLoading = false,
                                errorMessage = loginResponse?.message ?: "Login failed"
                            )
                        }
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val gson = Gson()
                    val errorResponse = gson.fromJson(errorBody, LogInResponse::class.java)
                    val errorMessage = errorResponse?.loginResponse?.message ?: "Unknown error occurred"
                    updateLoginState {
                        it.copy(isLoading = false, errorMessage = errorMessage)
                    }
                }
            } catch (e: Exception) {
                updateLoginState {
                    it.copy(isLoading = false, errorMessage = "Error: ${e.message}")
                }
            }
        }
    }
}

interface ILoginViewModel {
    val loginUiState: MutableStateFlow<LoginUIState>
    fun updateLoginState(update: (LoginUIState) -> LoginUIState)
    fun onUsernameChange(username: String)
    fun onPasswordChange(password: String)
    fun togglePasswordVisibility()
    fun login()
}
/*
@HiltViewModel // if using Hilt
class LoginViewModel @Inject constructor(
    private val apiRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(LoginUIState())
        private set

    fun onUsernameChange(newUsername: String) {
        uiState = uiState.copy(username = newUsername)
    }

    fun onPasswordChange(newPassword: String) {
        uiState = uiState.copy(password = newPassword)
    }

    fun togglePasswordVisibility() {
        uiState = uiState.copy(isPasswordVisible = !uiState.isPasswordVisible)
    }

    fun login() {
        if (uiState.username.isBlank() || uiState.password.isBlank()) {
            uiState = uiState.copy(errorMessage = "Username and password cannot be empty")
            return
        }

        viewModelScope.launch {
            try {
                uiState = uiState.copy(isLoading = true, errorMessage = null)
                val loginRequest = LogInRequest()
                loginRequest.loginRequest = Request(uiState.username,uiState.password)
                val response = apiRepository.login(loginRequest)

                if (response.isSuccessful) {
                    val loginResponse = response.body()?.loginResponse
                    if (loginResponse?.token != null) {
                        // Successful login
                        uiState = uiState.copy(
                            isLoggedIn = true,
                            errorMessage = null
                        )
                        SharedPrefManager.setStringPreference(Constants.ACCESS_TOKEN,response.body()?.loginResponse?.token)
                        Log.d("Response","response "+response.body()?.loginResponse?.token)
                    } else {
                        // Login failed (API returned 200 but no token, meaning error message inside)
                        uiState = uiState.copy(
                            isLoggedIn = false,
                            errorMessage = loginResponse?.message ?: "Login failed"
                        )
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val gson = Gson()
                    val errorResponse = gson.fromJson(errorBody, LogInResponse::class.java)
                    val errorMessage = errorResponse?.loginResponse?.message ?: "Unknown error occurred"

                    uiState = uiState.copy(
                        isLoggedIn = false,
                        errorMessage = errorMessage
                    )
                }

            } catch (e: Exception) {
                uiState = uiState.copy(errorMessage = "Error: ${e.message}")
            } finally {
                uiState = uiState.copy(isLoading = false)
            }
        }
    }
}*/
