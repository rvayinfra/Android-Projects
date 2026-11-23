package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.ManagerUiState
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
}

interface IManagerViewModel {
    val uiState: StateFlow<ManagerUiState>
    fun getManagerList(businessId : String)
}