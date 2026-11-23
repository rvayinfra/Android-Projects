package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.request.AdminCreateRequest
import com.example.adminapp.model.request.UserSignUpRequest
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.CreateAdminUiState
import com.example.adminapp.utils.enums.AdminField
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateAdminViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), ICreateAdminViewModel {

    private val _uiState = MutableStateFlow(CreateAdminUiState())
    override val uiState: StateFlow<CreateAdminUiState> = _uiState.asStateFlow()

    override fun updateField(field: AdminField, value: String) {
        _uiState.update {
            when (field) {
                AdminField.UserName -> it.copy(userName = value)
                AdminField.Password -> it.copy(password = value)
                AdminField.FirstName -> it.copy(firstName = value)
                AdminField.LastName -> it.copy(lastName = value)
                AdminField.MobileNumber -> it.copy(mobileNumber = value)
                AdminField.Gender -> it.copy(gender = value)
                AdminField.DateOfBirth -> it.copy(dateOfBirth = value)
            }
        }
    }

    override fun createAdmin() {

        val state = _uiState.value

        val request = AdminCreateRequest(
            userSignUpRequest = UserSignUpRequest(
                userName = state.userName,
                password = state.password,
                firstName = state.firstName,
                lastName = state.lastName,
                mobileNumber = state.mobileNumber,
                gender = state.gender,
                dateOfBirth = state.dateOfBirth,
                roles = state.roles
            )
        )
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null, success = false) }

            try {
                val response = repository.createAdmin(request)

                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, success = true) }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "Error: ${response.code()}") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Unexpected error") }
            }
        }
    }
}

interface ICreateAdminViewModel {
    val uiState: StateFlow<CreateAdminUiState>
    fun updateField(field: AdminField, value: String)
    fun createAdmin()
}