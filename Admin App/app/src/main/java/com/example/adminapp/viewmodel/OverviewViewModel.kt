package com.example.adminapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adminapp.repository.SecureRepository
import com.example.adminapp.ui.state.OverviewUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OverviewViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IOverviewViewModel {

    override val uiState = MutableStateFlow(OverviewUiState())

    override fun fetchOverviewDetails(businessId: String) {
        viewModelScope.launch {
            uiState.update { it.copy(isLoading = true) }

            try {
                val response = repository.getBusinessDetails(businessId)
                if (response.isSuccessful) {
                    val business = response.body()?.businessResponse?.business
                    uiState.update { it.copy(business = business, isLoading = false) }
                } else {
                    uiState.update { it.copy(errorMessage = "Failed to fetch", isLoading = false) }
                }
            } catch (e: Exception) {
                uiState.update { it.copy(errorMessage = e.localizedMessage, isLoading = false) }
            }
        }
    }

    override fun acceptBusiness(businessId: String) {
        viewModelScope.launch {
            try {
                val response = repository.firstLevelApprovalRequest(businessId)
                if (response.isSuccessful) {
                    val responseBody = response.body()?.onBoardBusinessResponse
                    val code = responseBody?.code
                    val message = responseBody?.message ?: "No message"

                    if (code.equals("14")) {
                        uiState.update {
                            it.copy(
                                isAcceptSuccess = true,
                                responseMessage = message,
                                isAcceptError = false
                            )
                        }
                    } else if (code.equals("26")) {
                        uiState.update {
                            it.copy(
                                isAcceptSuccess = false,
                                responseMessage = message,
                                isAcceptError = true
                            )
                        }
                    } else {
                        uiState.update { it.copy(errorMessage = "Unexpected response code") }
                    }
                } else {
                    uiState.update { it.copy(errorMessage = "Accept Failed") }
                }
            } catch (e: Exception) {
                uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }

    override fun declineBusiness(businessId: String) {
        viewModelScope.launch {
            try {
                val response = repository.firstLevelRejectResponse(businessId)
                if (response.isSuccessful) {
                    uiState.update { it.copy(isDeclineSuccess = true) }
                } else {
                    uiState.update { it.copy(errorMessage = "Decline Failed") }
                }
            } catch (e: Exception) {
                uiState.update { it.copy(errorMessage = e.localizedMessage) }
            }
        }
    }
    override fun resetAcceptFlags() {
        uiState.update {
            it.copy(
                isAcceptSuccess = false,
                isAcceptError = false,
                responseMessage = null
            )
        }
    }
}

interface IOverviewViewModel {
    val uiState: StateFlow<OverviewUiState>
    fun fetchOverviewDetails(businessId: String)
    fun acceptBusiness(businessId: String)
    fun declineBusiness(businessId: String)
    fun resetAcceptFlags()
}