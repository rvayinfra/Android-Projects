package com.example.restaurantapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.di.NoInternetException
import com.example.restaurantapp.model.request.LogInRequest
import com.example.restaurantapp.model.request.Request
import com.example.restaurantapp.model.response.LogInResponse
import com.example.restaurantapp.repository.AuthRepository
import com.example.restaurantapp.ui.state.LoginUIState
import com.example.restaurantapp.utils.Constants
import com.example.restaurantapp.utils.CredentialStore
import com.example.restaurantapp.utils.SharedPrefManager
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val apiRepository: AuthRepository
) : ViewModel(), ILoginViewModel {

    private val _loginUiState = MutableStateFlow(
        LoginUIState(
            username = "vikasmanager@gmail.com", // default username
            password = "Password@01" // default password
        )
    )

    //override val loginUiState = MutableStateFlow(LoginUIState())
    override val loginUiState: MutableStateFlow<LoginUIState> = _loginUiState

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
                        loginRequest.loginRequest?.let(CredentialStore::save)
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
            } catch (e: NoInternetException) {
                updateLoginState {
                    it.copy(isLoading = false, errorMessage = e.message)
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