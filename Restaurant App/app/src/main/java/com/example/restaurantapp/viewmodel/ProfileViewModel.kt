package com.example.restaurantapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.repository.SecureRepository
import com.example.restaurantapp.ui.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: SecureRepository
) : ViewModel(), IProfileViewModel {

    override val uiState = MutableStateFlow(ProfileUiState())

    override fun fetchBusinessDetails(businessId: String?) {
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
}

interface IProfileViewModel {
    val uiState: StateFlow<ProfileUiState>
    fun fetchBusinessDetails(businessId: String?)
}