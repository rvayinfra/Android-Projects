package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.ManagerUiState
import com.example.adminapp.utils.extensions.failureMessage
import com.example.adminapp.utils.extensions.toManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ManagerViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IManagerViewModel {

    private val _uiState = MutableStateFlow(ManagerUiState(isLoading = true))
    override val uiState: StateFlow<ManagerUiState> = _uiState.asStateFlow()

    override fun getManagerList(businessId : String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = repository.getManagersList()
                if (response.isSuccessful) {
                    val managers = response.body()
                        ?.businessUserListResponse
                        ?.businessList
                        .orEmpty()
                        .filterNotNull()
                        .filter { it.businessId == businessId }
                        .mapNotNull { it.toManager() }

                    _uiState.update {
                        it.copy(managers = managers, isLoading = false)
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

    override fun deleteManager(
        managerId: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (_uiState.value.deletingManagerId != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(deletingManagerId = managerId) }
            try {
                val response = repository.deleteManager(managerId)
                if (response.isSuccessful) {
                    _uiState.update { state ->
                        state.copy(
                            managers = state.managers.filterNot { it.id == managerId },
                            deletingManagerId = null
                        )
                    }
                    onSuccess(
                        response.body()?.userSignUpResponse?.message ?: "Manager deleted successfully."
                    )
                } else {
                    _uiState.update { it.copy(deletingManagerId = null) }
                    onError(response.failureMessage("Failed to delete manager"))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(deletingManagerId = null) }
                onError(e.message ?: "Failed to delete manager")
            }
        }
    }
}

interface IManagerViewModel {
    val uiState: StateFlow<ManagerUiState>
    fun getManagerList(businessId : String)
    fun deleteManager(managerId: String, onSuccess: (String) -> Unit, onError: (String) -> Unit)
}