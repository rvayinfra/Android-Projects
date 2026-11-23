package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.AdminUiState
import com.example.adminapp.utils.extensions.toAdmin
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IAdminViewModel {

    private val _uiState = MutableStateFlow(AdminUiState(isLoading = true))
    override val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    override fun getAdminList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = repository.getAdminList()
                if (response.isSuccessful) {
                    val adminList = response.body()
                        ?.businessUserListResponse
                        ?.businessList
                        .orEmpty()
                        .filterNotNull()
                        .mapNotNull { it.toAdmin() }

                    _uiState.update {
                        it.copy(admins = adminList, isLoading = false)
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, error = "Error: ${response.code()}")
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.message ?: "Unexpected error")
                }
            }
        }
    }
}

interface IAdminViewModel {
    val uiState: StateFlow<AdminUiState>
    fun getAdminList()
}