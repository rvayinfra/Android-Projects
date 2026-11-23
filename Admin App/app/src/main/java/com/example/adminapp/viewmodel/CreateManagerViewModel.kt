package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.model.request.ManagersCreateRequest
import com.example.adminapp.model.request.UserSignUpRequest
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.CreateManagerUiState
import com.example.adminapp.utils.enums.ManagerField
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateManagerViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), ICreateManagerViewModel {

    private val _uiState = MutableStateFlow(CreateManagerUiState())
    override val uiState: StateFlow<CreateManagerUiState> = _uiState.asStateFlow()
    override fun updateField(
        field: ManagerField,
        value: String
    ) {
        _uiState.update {
            when (field) {
                ManagerField.UserName -> it.copy(userName = value)
                ManagerField.Password -> it.copy(password = value)
                ManagerField.FirstName -> it.copy(firstName = value)
                ManagerField.LastName -> it.copy(lastName = value)
                ManagerField.MobileNumber -> it.copy(mobileNumber = value)
                ManagerField.Gender -> it.copy(gender = value)
                ManagerField.DateOfBirth -> it.copy(dateOfBirth = value)
                ManagerField.BusinessType -> it.copy(businessType = value)
                ManagerField.Region -> it.copy(region = value)
                ManagerField.BusinessID -> it.copy(businessId = value)
                ManagerField.Role -> it.copy(roles = listOf(value))
            }
        }
    }


    override fun createManager() {

        val state = _uiState.value

        val request = ManagersCreateRequest(
            userSignUpRequest = UserSignUpRequest(
                userName = state.userName,
                password = state.password,
                firstName = state.firstName,
                lastName = state.lastName,
                mobileNumber = state.mobileNumber,
                gender = state.gender,
                dateOfBirth = state.dateOfBirth,
                roles = state.roles,
                businessType = state.businessType,
                region = state.region,
                businessId = state.businessId
            )
        )
        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true, error = null, success = false) }

            try {
                val response = repository.createManager(request)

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

interface ICreateManagerViewModel {
    val uiState: StateFlow<CreateManagerUiState>
    fun updateField(field: ManagerField, value: String)
    fun createManager()
}